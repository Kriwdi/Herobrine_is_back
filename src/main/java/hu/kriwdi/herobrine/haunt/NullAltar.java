package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A fordított oltár (csak az Endben): Herobrine oltárának tükörképe. 8 obszidián egy síkban, középen síró obszidián,
 * a négy oldalon lélekfáklya (az obszidián tetején vagy közvetlenül mellette kívül). Herobrine fejét a közepére téve
 * Null megidéződik: az oltár fölött, magasan az ürességben megkezdődik a harc.
 */
public final class NullAltar {

	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || hit.getDirection() != Direction.UP) return InteractionResult.PASS;
		if (!player.getItemInHand(hand).is(ModItems.HEROBRINE_HEAD)) return InteractionResult.PASS;
		BlockPos center = hit.getBlockPos();
		if (!isAltar(level, center)) return InteractionResult.PASS;
		ServerLevel serverLevel = (ServerLevel) level;
		Scheduler.later(4, () -> activate(serverLevel, center, serverPlayer));
		return InteractionResult.PASS;
	}

	public static boolean isAltar(Level level, BlockPos center) {
		if (!level.getBlockState(center).is(Blocks.CRYING_OBSIDIAN)) return false;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				if (!level.getBlockState(center.offset(dx, 0, dz)).is(Blocks.OBSIDIAN)) return false;
			}
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (!isSoulTorch(level.getBlockState(center.relative(dir, 2))) && !isSoulTorch(level.getBlockState(center.relative(dir).above()))) return false;
		}
		return true;
	}

	private static boolean isSoulTorch(BlockState state) {
		return state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH);
	}

	/** Teszthez / bemutatáshoz: felépíti az oltárt (fej nélkül). */
	public static void build(ServerLevel level, BlockPos center) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = 1; dy <= 3; dy++) level.setBlock(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
				if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
				level.setBlock(center.offset(dx, -1, dz), Blocks.END_STONE.defaultBlockState(), 3);
				level.setBlock(center.offset(dx, 0, dz), Blocks.END_STONE_BRICKS.defaultBlockState(), 3);
			}
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				level.setBlock(center.offset(dx, 0, dz), dx == 0 && dz == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState(), 3);
			}
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) level.setBlock(center.relative(dir, 2), Blocks.SOUL_TORCH.defaultBlockState(), 3);
	}

	private static void activate(ServerLevel level, BlockPos center, ServerPlayer player) {
		if (!isAltar(level, center) || !level.getBlockState(center.above()).is(ModBlocks.HEROBRINE_HEAD)) return;
		if (level.dimension() != Level.END) {
			Compat.actionBar(player, Component.translatable("null.herobrine_visszateres.only_end").withStyle(ChatFormatting.DARK_GRAY));
			return;
		}
		HauntData data = HauntData.get(level.getServer());
		if (!data.nullAwakened) {
			Compat.actionBar(player, Component.translatable("null.herobrine_visszateres.asleep").withStyle(ChatFormatting.DARK_GRAY));
			return;
		}
		if (NullFight.active()) return;
		// A fej elnyelődik, a semmi megnyílik
		level.setBlock(center.above(), Blocks.AIR.defaultBlockState(), 3);
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.getX() + 0.5, center.getY() + 1.2, center.getZ() + 0.5, 120, 0.6, 1.2, 0.6, 0.15);
		level.sendParticles(ParticleTypes.SQUID_INK, center.getX() + 0.5, center.getY() + 1.2, center.getZ() + 0.5, 40, 0.4, 0.4, 0.4, 0.05);
		level.playSound(null, center, ModSounds.STATIC, SoundSource.HOSTILE, 2.0F, 0.4F);
		for (ServerPlayer near : level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(center).inflate(48.0))) {
			near.sendSystemMessage(Component.literal("null null null").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		}
		Scheduler.later(60, () -> NullFight.start(level, center));
	}

	private NullAltar() {
	}
}
