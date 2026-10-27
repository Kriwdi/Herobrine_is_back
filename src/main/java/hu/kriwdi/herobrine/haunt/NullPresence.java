package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.mob.end.EndMobs;
import hu.kriwdi.herobrine.entity.mob.end.NullEntity;
import hu.kriwdi.herobrine.world.Build;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Null jelenléte az Endben. Herobrine első halálával felébred; onnantól az End szigetein figyel,
 * a világ néhol "elromlik" (magenta-fekete hibafoltok az end kövön), suttogja a nevét, és néha megakad a valóság.
 */
public final class NullPresence {
	private static final Map<UUID, Long> WATCH = new HashMap<>();
	private static final Map<UUID, Long> CORRUPT = new HashMap<>();
	private static final Map<UUID, Long> WHISPER = new HashMap<>();
	private static final Map<UUID, Long> STUTTER = new HashMap<>();
	private static final Map<UUID, Long> OMEN = new HashMap<>();

	/** Herobrine első halálakor. */
	public static void awaken(ServerLevel level, HauntData data) {
		if (data.nullAwakened) return;
		data.nullAwakened = true;
		data.setDirty();
		for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
			Scheduler.later(20 * 12, () -> {
				player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("null").withStyle(ChatFormatting.DARK_PURPLE)));
				player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("null.herobrine_visszateres.awakened").withStyle(ChatFormatting.GRAY)));
				WorldUtil.playTo(player, ModSounds.STATIC, 1.0F, 0.5F);
			});
		}
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		long now = server.getTickCount();
		// Az overworldben Null nem tevékenykedik: csak nagyon ritkán hagy jelet (null-tábla, fordított kereszt), még az ébredése előtt is.
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level().dimension() != Level.OVERWORLD || player.isCreative() || player.isSpectator()) continue;
			if (player.getRandom().nextInt(5400) == 0 && cooled(OMEN, player, now, 20L * 60 * 60)) omen((ServerLevel) player.level(), player);
		}
		if (!data.nullAwakened || data.nullBanished || NullFight.active()) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level().dimension() != Level.END || player.isCreative() || player.isSpectator()) continue;
			ServerLevel level = (ServerLevel) player.level();
			RandomSource random = player.getRandom();
			if (random.nextInt(120) == 0 && cooled(WATCH, player, now, 20L * 60 * 3)) summonWatcher(player);
			if (random.nextInt(150) == 0 && cooled(CORRUPT, player, now, 20L * 60 * 2)) corruptPatch(level, player, random);
			if (random.nextInt(240) == 0 && cooled(WHISPER, player, now, 20L * 60 * 4)) {
				player.sendSystemMessage(Component.literal("null").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
				WorldUtil.playTo(player, ModSounds.WHISPER, 0.8F, 0.4F);
			}
			if (random.nextInt(300) == 0 && cooled(STUTTER, player, now, 20L * 60 * 5) && player.onGround()) {
				EndMobs.blink(level, player, EndMobs.safeSpot(level, player.position(), 6, 1.5));
			}
		}
	}

	private static boolean cooled(Map<UUID, Long> map, ServerPlayer player, long now, long cooldown) {
		if (now - map.getOrDefault(player.getUUID(), -10_000_000L) < cooldown) return false;
		map.put(player.getUUID(), now);
		return true;
	}

	/** A figyelő Null megjelenik a játékostól 20-35 blokkra (parancsból is). */
	public static boolean summonWatcher(ServerPlayer player) {
		if (!(player.level() instanceof ServerLevel level)) return false;
		for (int i = 0; i < 8; i++) {
			double angle = player.getRandom().nextDouble() * Math.PI * 2;
			double dist = 20 + player.getRandom().nextDouble() * 15;
			Vec3 at = player.position().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
			BlockPos spot = EndMobs.safeSpot(level, at, 4, 2.0);
			if (spot == null) continue;
			NullEntity watcher = Compat.create(ModEntities.NULL, level);
			if (watcher == null) return false;
			Compat.snap(watcher, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0F, 0F);
			watcher.setLife(20 * 30);
			level.addFreshEntity(watcher);
			return true;
		}
		return false;
	}

	/** 3x3-as magenta-fekete hibafolt az end kövön, fél perc múlva helyreáll. */
	private static void corruptPatch(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition().offset(random.nextInt(13) - 6, -1, random.nextInt(13) - 6);
		Map<BlockPos, BlockState> original = new HashMap<>();
		BlockState magenta = Build.id("magenta_concrete"), black = Build.id("black_concrete");
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos pos = center.offset(dx, 0, dz);
				BlockState state = level.getBlockState(pos);
				if (!state.is(Blocks.END_STONE)) continue;
				original.put(pos, state);
				level.setBlock(pos, (dx + dz) % 2 == 0 ? magenta : black, 3);
			}
		}
		if (original.isEmpty()) return;
		WorldUtil.playTo(player, ModSounds.STATIC, 0.6F, 1.4F);
		Scheduler.later(20 * 30, () -> original.forEach((pos, state) -> {
			BlockState now = level.getBlockState(pos);
			if (now.is(magenta.getBlock()) || now.is(black.getBlock())) level.setBlock(pos, state, 3);
		}));
	}

	/** Jel a háta mögött: tábla, minden sorában "null", vagy egy fordított kereszt. */
	public static boolean omen(ServerLevel level, ServerPlayer player) {
		if (Wards.isSacred(level, player.blockPosition())) return false;
		BlockPos pos = WorldUtil.findStandPos(level, player, 12, 24, false, WorldUtil.isInCave(level, player));
		if (pos == null || !level.isEmptyBlock(pos)) return false;
		if (player.getRandom().nextBoolean()) {
			double yawLook = Math.toDegrees(Math.atan2(-(pos.getX() + 0.5 - player.getX()), pos.getZ() + 0.5 - player.getZ()));
			int rotation = (int) Math.floor((yawLook + 180.0) * 16.0 / 360.0 + 0.5) & 15;
			level.setBlock(pos, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.StandingSignBlock.ROTATION, rotation), 3);
			Component line = Component.literal("null");
			Compat.writeSign(level, pos, new Component[]{line, line, line, line});
		} else {
			BlockState post = Build.axis(Blocks.DARK_OAK_LOG, net.minecraft.core.Direction.Axis.Y);
			for (int h = 0; h < 4; h++) {
				if (!level.isEmptyBlock(pos.above(h))) return false;
			}
			for (int h = 0; h < 4; h++) level.setBlock(pos.above(h), post, 3);
			// fordított: a keresztgerenda alul van
			net.minecraft.core.Direction side = player.getDirection().getClockWise();
			BlockState arm = Build.axis(Blocks.DARK_OAK_LOG, side.getAxis());
			if (level.isEmptyBlock(pos.above().relative(side))) level.setBlock(pos.above().relative(side), arm, 3);
			if (level.isEmptyBlock(pos.above().relative(side.getOpposite()))) level.setBlock(pos.above().relative(side.getOpposite()), arm, 3);
		}
		return true;
	}

	public static void reset() {
		OMEN.clear();
		WATCH.clear();
		CORRUPT.clear();
		WHISPER.clear();
		STUTTER.clear();
	}

	private NullPresence() {
	}
}
