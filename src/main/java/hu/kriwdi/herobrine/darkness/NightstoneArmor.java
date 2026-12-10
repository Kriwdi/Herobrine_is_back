package hu.kriwdi.herobrine.darkness;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Az éjkő-páncél képességei a Sötétségben:
 * teljes szett: lassabban telik a Sötétség-mérő, és halvány saját fény veszi körül a viselőjét;
 * sisak: halvány éjjellátás (a kliens tompítja; a 9-es erősség csak jelölő).
 */
public final class NightstoneArmor {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(NightstoneArmor::reset);
	}

	public static void reset() {
		LIGHTS.clear();
	}

	/** A halvány éjjellátás jelölője (a kliens ezt ismeri fel). */
	public static final int DIM_VISION = 9;
	private static final Map<UUID, BlockPos> LIGHTS = new HashMap<>();

	public static boolean helmet(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(DarkGear.NIGHTSTONE_HELMET);
	}

	public static boolean fullSet(ServerPlayer player) {
		return helmet(player) && player.getItemBySlot(EquipmentSlot.CHEST).is(DarkGear.NIGHTSTONE_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(DarkGear.NIGHTSTONE_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(DarkGear.NIGHTSTONE_BOOTS);
	}

	/** Minden második tickben: a viselő körüli fény követi a mozgását. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			boolean inside = Darkness.isIn(player.level()) && player.isAlive() && !player.isSpectator();
			if (inside && helmet(player)) {
				MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
				if (current == null || current.getAmplifier() == DIM_VISION && current.getDuration() < 220) {
					player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, DIM_VISION, true, false, false));
				}
			} else {
				MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
				if (current != null && current.getAmplifier() == DIM_VISION) player.removeEffect(MobEffects.NIGHT_VISION);
			}
			BlockPos old = LIGHTS.get(player.getUUID());
			BlockPos want = inside && fullSet(player) ? BlockPos.containing(player.getEyePosition()) : null;
			if (old != null && !old.equals(want)) {
				clear((ServerLevel) player.level(), old);
				LIGHTS.remove(player.getUUID());
			}
			if (want != null && !want.equals(old) && player.level().getBlockState(want).isAir()) {
				player.level().setBlock(want, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 3), 3);
				LIGHTS.put(player.getUUID(), want);
			}
		}
	}

	private static void clear(ServerLevel level, BlockPos pos) {
		if (level.getBlockState(pos).is(Blocks.LIGHT)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
	}

	/** Kilépéskor/leálláskor ne maradjon fény a világban. */
	public static void forget(ServerPlayer player) {
		BlockPos old = LIGHTS.remove(player.getUUID());
		if (old != null) {
			for (ServerLevel level : player.level().getServer().getAllLevels()) {
				if (Darkness.isIn(level)) clear(level, old);
			}
		}
	}

	private NightstoneArmor() {
	}
}
