package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.mob.end.EndMobs;
import hu.kriwdi.herobrine.entity.mob.end.NullEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Null mérője az Endben. Null velejéig rossz: a minimum 20, és már ott is támad;
 * a mérő kétszer olyan gyorsan nő, mint Herobrine-é, és könnyű felhúzni (ládák, a lényei, az ércei).
 * Fokozatok: 20–39 Figyel, 40–59 Hibázik, 60–79 Ellenséges, 80–100 Törlés (ekkor maga Null is rád támad).
 * Az End elhagyása után lassan visszacsúszik a minimumra. Ha Nullt legyőzik, az újraidézésig csend van.
 */
public final class NullMeter {
	public static final float MIN = 20F;
	private static final Map<UUID, Map<String, Long>> COOLDOWNS = new HashMap<>();

	/** Ébren van-e és nincs-e száműzve (csak ilyenkor tevékenykedik). */
	public static boolean active(HauntData data) {
		return data.nullAwakened && !data.nullBanished;
	}

	public static int tier(float level) {
		return level >= 80 ? 4 : level >= 60 ? 3 : level >= 40 ? 2 : 1;
	}

	public static void add(ServerPlayer player, float amount) {
		HauntData data = HauntData.get(player.level().getServer());
		if (!active(data)) return;
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.nullLevel = Math.max(MIN, Math.min(PlayerHaunt.MAX, haunt.nullLevel + amount));
		data.setDirty();
	}

	/** Valaki kifosztott egy ládát az Endben. */
	public static void onLooted(ServerPlayer player, String path) {
		HauntData data = HauntData.get(player.level().getServer());
		if (!active(data)) return;
		add(player, path.contains("void") || path.contains("null") ? 10F : 6F);
		WorldUtil.playBehind(player, ModSounds.STATIC, 2.0, 0.8F, 0.6F);
		Compat.actionBar(player, Component.translatable("null.herobrine.loot").withStyle(ChatFormatting.DARK_PURPLE));
	}

	/** Száműzéskor: mindenki vissza a minimumra. */
	public static void calmAll(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) data.player(p.getUUID()).nullLevel = MIN;
		data.setDirty();
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		HerobrineConfig config = HerobrineConfig.get();
		float perSecond = config.dailyGrowth * config.presetGrowth() / 1200F;
		boolean active = active(data);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			if (haunt.nullLevel < MIN) haunt.nullLevel = MIN;
			if (player.isSpectator()) continue;
			boolean inEnd = player.level().dimension() == Level.END;
			if (!inEnd || !active) {
				// Az Enden kívül lassan visszacsúszik (de soha nem a minimum alá).
				if (haunt.nullLevel > MIN) haunt.nullLevel = Math.max(MIN, haunt.nullLevel - perSecond * 0.75F);
				continue;
			}
			if (player.isCreative() || haunt.optOut || NullFight.active()) continue;
			haunt.nullLevel = Math.min(PlayerHaunt.MAX, haunt.nullLevel + perSecond * 2F);
			act((ServerLevel) player.level(), player, haunt);
		}
		data.setDirty();
	}

	private static boolean ready(ServerPlayer player, String key, long ticks) {
		long now = player.level().getServer().getTickCount();
		Map<String, Long> map = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
		if (now - map.getOrDefault(key, -10_000_000L) < ticks) return false;
		map.put(key, now);
		return true;
	}

	/** Mit tesz Null a fokozattól függően (másodpercenként, véletlenszerűen). */
	private static void act(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		RandomSource random = player.getRandom();
		int tier = tier(haunt.nullLevel);
		float speed = 1F + (tier - 1) * 0.6F;
		// 1. Figyel – de már itt is támad: hibalények, suttogás, hibafoltok, a figyelő Null.
		if (random.nextFloat() < speed / 200F && ready(player, "minions", 20L * 60 * 3 / tier)) {
			int pick = random.nextInt(tier >= 2 ? 5 : 4);
			summon(level, player, pick == 4 ? ModEntities.DELETED : pick < 2 ? ModEntities.GLITCH : ModEntities.VOID_WALKER, tier >= 3 ? 3 : tier >= 2 ? 2 : 1);
		}
		if (random.nextFloat() < speed / 150F && ready(player, "patch", 20L * 60)) NullPresence.corruptPatch(level, player, random);
		if (random.nextFloat() < speed / 220F && ready(player, "whisper", 20L * 90)) {
			player.sendSystemMessage(Component.literal(random.nextInt(4) == 0 ? "n̷u̸l̵l̶" : "null").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
			WorldUtil.playTo(player, ModSounds.WHISPER, 0.8F, 0.4F);
		}
		if (random.nextFloat() < 1F / 150F && ready(player, "watch", 20L * 60 * 2)) NullPresence.summonWatcher(player);
		// 2. Hibázik: a valóság megakad (teleport-rántás), a talaj "törlődik".
		if (tier >= 2) {
			if (random.nextFloat() < 1F / 120F && player.onGround() && ready(player, "stutter", 20L * 60)) {
				EndMobs.blink(level, player, EndMobs.safeSpot(level, player.position(), 6, 1.5));
				WorldUtil.playTo(player, ModSounds.STATIC, 0.9F, 1.6F);
			}
			if (random.nextFloat() < 1F / 140F && ready(player, "delete", 20L * 75)) deleteGround(level, player);
		}
		// 3. Ellenséges: töredékek és őrszemek, valóság-szakadás, ami magához ránt.
		if (tier >= 3) {
			if (random.nextFloat() < 1F / 160F && ready(player, "elite", 20L * 120)) {
				summon(level, player, random.nextBoolean() ? ModEntities.FRAGMENT : ModEntities.NULL_SENTINEL, 1);
			}
			if (random.nextFloat() < 1F / 120F && ready(player, "tear", 20L * 60)) tear(level, player);
		}
		// 4. Törlés: maga Null támad. Mögötted jelenik meg, lecsap, és eltűnik.
		if (tier >= 4 && random.nextFloat() < 1F / 35F && ready(player, "strike", 20L * 30)) strike(level, player);
	}

	private static void summon(ServerLevel level, ServerPlayer player, EntityType<? extends Mob> type, int count) {
		if (level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32), m -> m instanceof hu.kriwdi.herobrine.entity.HeroMob).size() >= 6) return;
		for (int i = 0; i < count; i++) {
			double a = player.getRandom().nextDouble() * Math.PI * 2;
			double d = 10 + player.getRandom().nextDouble() * 10;
			BlockPos spot = EndMobs.safeSpot(level, player.position().add(Math.cos(a) * d, 0, Math.sin(a) * d), 4, 2.0);
			if (spot == null) continue;
			Mob mob = Compat.create(type, level);
			if (mob == null) continue;
			Compat.snap(mob, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getRandom().nextFloat() * 360F, 0F);
			mob.setTarget(player);
			level.addFreshEntity(mob);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1, mob.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
		}
	}

	/** A talaj egy darabja "törlődik": előbb magenta-fekete jelzés, aztán eltűnik, és pár másodperc múlva visszajön. */
	private static void deleteGround(ServerLevel level, ServerPlayer player) {
		BlockPos center = player.blockPosition().below();
		Map<BlockPos, BlockState> original = new HashMap<>();
		BlockState magenta = hu.kriwdi.herobrine.world.Build.id("magenta_concrete");
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos p = center.offset(dx, 0, dz);
				// Csak ahol alatta is van talaj: nem a semmibe ejt, csak megbotlaszt.
				if (level.getBlockState(p).is(Blocks.END_STONE) && !level.getBlockState(p.below()).isAir()) original.put(p, level.getBlockState(p));
			}
		}
		if (original.isEmpty()) return;
		original.keySet().forEach(p -> level.setBlock(p, magenta, 3));
		WorldUtil.playTo(player, ModSounds.STATIC, 0.8F, 0.8F);
		Scheduler.later(20, () -> original.keySet().forEach(p -> {
			if (level.getBlockState(p).is(magenta.getBlock())) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
		}));
		Scheduler.later(20 * 7, () -> original.forEach((p, s) -> {
			if (level.getBlockState(p).isAir()) level.setBlock(p, s, 3);
		}));
	}

	/** Valóság-szakadás: egy pont, ami magához ránt, aztán szétlök. */
	private static void tear(ServerLevel level, ServerPlayer player) {
		Vec3 at = player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(-6)).add(0, 1.5, 0);
		for (int i = 0; i < 6; i++) {
			int step = i;
			Scheduler.later(i * 5, () -> {
				if (player.isRemoved() || player.level() != level) return;
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 40, 0.4, 0.8, 0.4, 0.2);
				level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 10, 0.3, 0.6, 0.3, 0.01);
				Vec3 pull = at.subtract(player.position());
				if (pull.length() < 14) {
					Vec3 v = step < 5 ? pull.normalize().scale(0.35) : pull.normalize().scale(-1.4).add(0, 0.5, 0);
					player.push(v.x, v.y, v.z);
					Compat.needsSync(player);
				}
			});
		}
		WorldUtil.playTo(player, ModSounds.STATIC, 1.0F, 0.5F);
	}

	/** Null maga: a hátad mögött tűnik fel, lecsap, és szétesik. */
	private static void strike(ServerLevel level, ServerPlayer player) {
		Vec3 behind = player.position().subtract(player.getLookAngle().multiply(1, 0, 1).normalize().scale(2.2));
		NullEntity n = Compat.create(ModEntities.NULL, level);
		if (n == null) return;
		n.setDecoy();
		n.setLife(30);
		Compat.snap(n, behind.x, player.getY(), behind.z, player.getYRot(), 0F);
		level.addFreshEntity(n);
		WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.5F);
		Scheduler.later(12, () -> {
			if (player.isRemoved() || !player.isAlive() || player.level() != level) return;
			Compat.hurt(player, level.damageSources().magic(), 6.0F);
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
			player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 0));
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 60, 0.5, 1, 0.5, 0.2);
			if (!n.isRemoved()) n.vanish(level);
		});
	}

	public static void reset() {
		COOLDOWNS.clear();
	}

	private NullMeter() {
	}
}
