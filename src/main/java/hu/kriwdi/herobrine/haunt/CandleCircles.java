package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Gyertyakör: legalább 8 meggyújtott gyertya körben (2-5 blokkra egy középponttól, minden irányban) egy éjszakára
 * megvédi a belsejét: Herobrine nem jelenhet meg 8 blokkon belül. Reggelre a gyertyák leégnek.
 */
public final class CandleCircles {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(CandleCircles::reset);
	}

	private record Circle(ResourceKey<Level> dimension, BlockPos center, List<BlockPos> candles) {
	}

	private static final List<Circle> ACTIVE = new ArrayList<>();
	public static final int RADIUS = 8;

	public static boolean protects(ServerLevel level, BlockPos pos) {
		for (Circle circle : ACTIVE) {
			if (circle.dimension == level.dimension() && circle.center.distSqr(pos) <= RADIUS * RADIUS) return true;
		}
		return false;
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 40) return;
		ServerLevel overworld = server.overworld();
		long time = Compat.dayTime(overworld) % 24000L;
		boolean morning = time < 1000L || time > 23500L;
		if (morning && !ACTIVE.isEmpty()) {
			for (Circle circle : ACTIVE) burnDown(server.getLevel(circle.dimension), circle);
			ACTIVE.clear();
			return;
		}
		if (time < 12000L) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerLevel level = player.level();
			if (protects(level, player.blockPosition())) continue;
			Circle circle = find(level, player.blockPosition());
			if (circle != null) {
				ACTIVE.add(circle);
				Compat.actionBar(player, Component.translatable("candles.herobrine.circle").withStyle(ChatFormatting.GOLD));
				level.playSound(null, circle.center, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 0.8F);
				for (BlockPos c : circle.candles) {
					level.sendParticles(ParticleTypes.END_ROD, c.getX() + 0.5, c.getY() + 0.6, c.getZ() + 0.5, 3, 0.05, 0.2, 0.05, 0.01);
				}
			}
		}
	}

	/** Gyertyák a játékos körül; ha körbefogják (mind a 8 irányban van gyertya), kör. */
	private static Circle find(ServerLevel level, BlockPos center) {
		List<BlockPos> candles = new ArrayList<>();
		boolean[] octants = new boolean[8];
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -1, -5), center.offset(5, 1, 5))) {
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof CandleBlock) || !state.getValue(CandleBlock.LIT)) continue;
			int dx = pos.getX() - center.getX(), dz = pos.getZ() - center.getZ();
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d < 2 || d > 5.5) continue;
			candles.add(pos.immutable());
			double angle = Math.atan2(dz, dx);
			octants[(int) Math.floor((angle + Math.PI) / (Math.PI / 4)) & 7] = true;
		}
		if (candles.size() < 8) return null;
		for (boolean o : octants) if (!o) return null;
		return new Circle(level.dimension(), center.immutable(), candles);
	}

	private static void burnDown(ServerLevel level, Circle circle) {
		if (level == null) return;
		for (BlockPos pos : circle.candles) {
			if (!level.isLoaded(pos) || !(level.getBlockState(pos).getBlock() instanceof CandleBlock)) continue;
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0.01);
		}
		level.playSound(null, circle.center, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.8F);
	}

	public static void reset() {
		ACTIVE.clear();
	}

	private CandleCircles() {
	}
}
