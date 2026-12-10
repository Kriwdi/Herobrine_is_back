package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Void-halászat: az End szélén a semmibe vetett úszó nem zuhan le, hanem lebeg. Egy idő után "kapás" jön
 * (szikrák, recsegés), és ha ekkor behúzod, Null-relikviát foghatsz. De a semmi néha visszahúz.
 */
public final class VoidFishing {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(VoidFishing::reset);
	}

	private static final Map<UUID, Cast> CASTS = new HashMap<>();

	private static final class Cast {
		final UUID owner;
		final double anchorY;
		long biteAt;
		long biteUntil;
		Vec3 lastPos;

		Cast(UUID owner, double anchorY, long biteAt) {
			this.owner = owner;
			this.anchorY = anchorY;
			this.biteAt = biteAt;
		}
	}

	private VoidFishing() {
	}

	public static void reset() {
		CASTS.clear();
	}

	/** Minden második tickben (a lebegés miatt). */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 2 != 0) return;
		ServerLevel end = server.getLevel(Level.END);
		if (end == null) return;
		long now = server.getTickCount();
		RandomSource random = end.getRandom();
		if (!end.players().isEmpty()) {
			for (FishingHook hook : end.getEntities(EntityTypeTest.forClass(FishingHook.class), h -> h.isAlive())) {
				Player owner = hook.getPlayerOwner();
				if (owner == null) continue;
				Cast cast = CASTS.get(hook.getUUID());
				if (cast == null) {
					// Csak akkor fog, ha már a perem alá zuhant és alatta végig üresség van.
					if (hook.getY() > owner.getY() - 2 || hook.getDeltaMovement().y > -0.05 || !overVoid(end, hook.blockPosition())) continue;
					cast = new Cast(owner.getUUID(), hook.getY(), now + 20L * (6 + random.nextInt(12)));
					CASTS.put(hook.getUUID(), cast);
				}
				hook.setNoGravity(true);
				double bob = cast.biteUntil > now ? -0.35 : Math.sin(now * 0.15) * 0.08;
				hook.setPos(hook.getX(), cast.anchorY + bob, hook.getZ());
				hook.setDeltaMovement(Vec3.ZERO);
				cast.lastPos = hook.position();
				if (now % 10 == 0) end.sendParticles(ParticleTypes.REVERSE_PORTAL, hook.getX(), hook.getY(), hook.getZ(), 2, 0.1, 0.1, 0.1, 0.01);
				if (cast.biteUntil == 0 && now >= cast.biteAt) {
					cast.biteUntil = now + 30;
					end.sendParticles(ParticleTypes.ELECTRIC_SPARK, hook.getX(), hook.getY(), hook.getZ(), 15, 0.2, 0.2, 0.2, 0.05);
					end.playSound(null, hook.getX(), hook.getY(), hook.getZ(), ModSounds.STATIC, SoundSource.NEUTRAL, 0.8F, 1.4F);
				} else if (cast.biteUntil != 0 && now > cast.biteUntil) {
					// Elszalasztott kapás: új vár.
					cast.biteUntil = 0;
					cast.biteAt = now + 20L * (6 + random.nextInt(12));
				}
			}
		}
		// Behúzott (eltűnt) úszók: ha kapás közben húzta be, fogott valamit.
		Iterator<Map.Entry<UUID, Cast>> it = CASTS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Cast> entry = it.next();
			Entity hook = end.getEntity(entry.getKey());
			if (hook != null && hook.isAlive()) continue;
			it.remove();
			Cast cast = entry.getValue();
			if (cast.biteUntil == 0 || now > cast.biteUntil + 2 || cast.lastPos == null) continue;
			ServerPlayer player = server.getPlayerList().getPlayer(cast.owner);
			if (player == null || player.level() != end || !player.getMainHandItem().is(Items.FISHING_ROD) && !player.getOffhandItem().is(Items.FISHING_ROD)) continue;
			catchSomething(end, player, cast.lastPos, random);
		}
	}

	private static boolean overVoid(ServerLevel level, BlockPos from) {
		BlockPos.MutableBlockPos pos = from.mutable();
		for (int y = from.getY(); y >= level.getMinY(); y--) {
			pos.setY(y);
			if (!level.getBlockState(pos).isAir()) return false;
		}
		return true;
	}

	private static void catchSomething(ServerLevel level, ServerPlayer player, Vec3 from, RandomSource random) {
		ItemStack loot = loot(random);
		if (!player.getInventory().add(loot)) Compat.drop(player, loot);
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y, from.z, 30, 0.3, 0.3, 0.3, 0.1);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1.0F, 0.5F);
		Achievements.award(player, "void_fishing");
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.nullLevel = Math.min(100F, haunt.nullLevel + 1.5F);
		data.setDirty();
		// A semmi visszahúz.
		float danger = random.nextFloat();
		if (danger < 0.12F) {
			Vec3 pull = from.subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.1).add(0, 0.25, 0);
			player.setDeltaMovement(pull);
			player.connection.send(new ClientboundSetEntityMotionPacket(player));
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
			Compat.actionBar(player, Component.translatable("voidfishing.herobrine.pull").withStyle(ChatFormatting.DARK_PURPLE));
		} else if (danger < 0.22F) {
			Entity deleted = ModEntities.DELETED.create(level, EntitySpawnReason.EVENT);
			BlockPos spot = WorldUtil.findStandPos(level, player, 3, 6, false, false);
			if (deleted != null && spot != null) {
				Compat.snap(deleted, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0F, 0F);
				level.addFreshEntity(deleted);
				Compat.actionBar(player, Component.translatable("voidfishing.herobrine.followed").withStyle(ChatFormatting.DARK_PURPLE));
			}
		}
	}

	private static ItemStack loot(RandomSource random) {
		int roll = random.nextInt(100);
		if (roll < 35) return new ItemStack(ModItems.NULL_SHARD, 1 + random.nextInt(2));
		if (roll < 55) return new ItemStack(Items.ENDER_PEARL, 1 + random.nextInt(2));
		if (roll < 65) return new ItemStack(Items.CHORUS_FRUIT, 2 + random.nextInt(3));
		if (roll < 75) return new ItemStack(ModItems.LOST_PAGE);
		if (roll < 83) return new ItemStack(Items.ECHO_SHARD);
		if (roll < 91) return new ItemStack(ModItems.RAW_NULLITE);
		if (roll < 96) return new ItemStack(Items.SHULKER_SHELL);
		return new ItemStack(ModItems.NULLITE_UPGRADE_SMITHING_TEMPLATE);
	}
}
