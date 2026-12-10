package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Az éjkő eszközök és a páncél képességei – mindenhol, nem csak a Sötétségben:
 * - Csákány: kibányászott érc után 8 blokkon belül megmutatja az ugyanolyan érceket.
 * - Kard: sötétben (alacsony fénynél) erősebben sebez.
 * - Balta: guggolva jobb klikk: árnylépés előre (8 mp-enként).
 * - Ásó: sötétben halvány fénynyomot hagy maga után.
 * - Kapa: 3×3-as területet szánt fel egyszerre.
 * - Teljes szett: néha kitér a közelharci ütés elől (árnyképpel), és naponta egyszer megmenti az életed.
 */
public final class NightstonePowers {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(NightstonePowers::reset);
	}

	private static final Map<UUID, Long> STEP = new HashMap<>();

	private static boolean full(Player p) {
		return p instanceof ServerPlayer sp && NightstoneArmor.fullSet(sp);
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || !player.isAlive()) continue;
			ServerLevel level = (ServerLevel) player.level();
			int light = level.getMaxLocalRawBrightness(player.blockPosition());
			// Kard: sötétben +4 sebzés
			AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
			boolean edge = player.getMainHandItem().is(DarkGear.NIGHTSTONE_SWORD) && light < 7;
			if (damage != null) {
				var id = HerobrineMod.id("nightstone_dark_edge");
				if (edge && !damage.hasModifier(id)) damage.addTransientModifier(new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE));
				else if (!edge && damage.hasModifier(id)) damage.removeModifier(id);
			}
			// Ásó: halvány fénynyom
			if (player.getMainHandItem().is(DarkGear.NIGHTSTONE_SHOVEL) && light < 6) {
				BlockPos feet = player.blockPosition();
				if (level.getBlockState(feet).isAir()) {
					level.setBlock(feet, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 7), 3);
					Scheduler.later(20 * 15, () -> {
						if (level.getBlockState(feet).is(Blocks.LIGHT)) level.setBlock(feet, Blocks.AIR.defaultBlockState(), 3);
					});
				}
			}
		}
	}

	/** Blokktörés után: a csákány megmutatja a közeli, ugyanolyan érceket. */
	public static void afterBreak(Level world, Player player, BlockPos pos, BlockState state) {
		if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer sp) || !player.getMainHandItem().is(DarkGear.NIGHTSTONE_PICKAXE)) return;
		if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("ore")) return;
		Block block = state.getBlock();
		List<BlockPos> found = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -8, -8), pos.offset(8, 8, 8))) {
			if (level.getBlockState(p).is(block)) {
				found.add(p.immutable());
				if (found.size() >= 32) break;
			}
		}
		if (found.isEmpty()) return;
		for (int k = 0; k < 6; k++) {
			Scheduler.later(k * 20, () -> {
				for (BlockPos p : found) {
					if (!level.getBlockState(p).is(block)) continue;
					Compat.particlesTo(level, sp, ParticleTypes.GLOW, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
				}
			});
		}
	}

	/** Balta: árnylépés (guggolva, jobb klikk a levegőbe). Igaz, ha megtörtént. */
	public static boolean useItem(Player player, InteractionHand hand) {
		if (!(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()
				|| !player.getMainHandItem().is(DarkGear.NIGHTSTONE_AXE)) return false;
		ServerLevel level = (ServerLevel) player.level();
		long now = level.getGameTime();
		if (now < STEP.getOrDefault(player.getUUID(), 0L)) return false;
		Vec3 dir = player.getLookAngle().multiply(1, 0, 1).normalize();
		for (int d = 8; d >= 2; d--) {
			BlockPos to = BlockPos.containing(player.position().add(dir.scale(d)));
			if (level.getBlockState(to).isAir() && level.getBlockState(to.above()).isAir() && !level.getBlockState(to.below()).isAir()) {
				level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1, player.getZ(), 20, 0.3, 0.8, 0.3, 0.02);
				Compat.teleport(sp, level, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, player.getYRot(), player.getXRot());
				level.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.6F);
				STEP.put(player.getUUID(), now + 20 * 8);
				return true;
			}
		}
		return false;
	}

	/** Kapa: 3×3-as szántás. Igaz, ha szántott. */
	public static boolean till(Player player, Level world, BlockPos pos) {
		if (!player.getMainHandItem().is(DarkGear.NIGHTSTONE_HOE) || !(world instanceof ServerLevel level)) return false;
		if (!tillable(level.getBlockState(pos))) return false;
		int done = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos p = pos.offset(dx, 0, dz);
				if (tillable(level.getBlockState(p)) && level.getBlockState(p.above()).isAir()) {
					level.setBlock(p, Blocks.FARMLAND.defaultBlockState(), 3);
					done++;
				}
			}
		}
		if (done > 0) level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
		return done > 0;
	}

	private static boolean tillable(BlockState s) {
		return s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT_PATH) || s.is(Blocks.COARSE_DIRT);
	}

	/** Teljes szett: 20% eséllyel kitér a közelharci ütés elől. Igaz = nincs sebzés. */
	public static boolean dodge(ServerPlayer player, DamageSource source) {
		if (!full(player) || !(source.getDirectEntity() instanceof LivingEntity attacker) || source.getEntity() != attacker) return false;
		if (player.getRandom().nextFloat() >= 0.2F) return false;
		ServerLevel level = (ServerLevel) player.level();
		Vec3 side = player.position().subtract(attacker.position()).normalize().cross(new Vec3(0, 1, 0)).scale(player.getRandom().nextBoolean() ? 2 : -2);
		BlockPos to = BlockPos.containing(player.position().add(side));
		level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1, player.getZ(), 16, 0.3, 0.8, 0.3, 0.02);
		if (level.getBlockState(to).isAir() && level.getBlockState(to.above()).isAir()) {
			Compat.teleport(player, level, to.getX() + 0.5, player.getY(), to.getZ() + 0.5, player.getYRot(), player.getXRot());
		}
		level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, 1.4F);
		return true;
	}

	/** Teljes szett: naponta (játéknap) egyszer megment a haláltól. Igaz = nem hal meg. */
	public static boolean secondLife(ServerPlayer player) {
		if (!full(player)) return false;
		ServerLevel level = (ServerLevel) player.level();
		PlayerHaunt haunt = HauntData.get(level.getServer()).player(player.getUUID());
		long now = level.getServer().overworld().getGameTime();
		if (now < haunt.nightstoneRevive) return false;
		haunt.nightstoneRevive = now + 24000L;
		HauntData.get(level.getServer()).setDirty();
		player.setHealth(8.0F);
		player.addEffect(new MobEffectInstance(Compat.RESISTANCE, 20 * 5, 2));
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 4, 0));
		level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1, player.getZ(), 60, 0.5, 1, 0.5, 0.05);
		level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8F, 0.5F);
		Compat.actionBar(player, Component.translatable("darkness.herobrine.second_life").withStyle(ChatFormatting.DARK_PURPLE));
		return true;
	}

	/** Szerver leállásakor: a visszaszámlálás világidőhöz kötött, másik világban nem érvényes. */
	public static void reset() {
		STEP.clear();
	}

	private NightstonePowers() {
	}
}
