package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kísértett bánya: elhagyott, ácsolt tárna a mélyben, kísértet bányász spawnerrel és ládával.
 */
public class HauntedMineFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
		Direction side = dir.getClockWise();
		int half = 9;
		// Csak tömör kőbe
		for (int i = -half; i <= half; i += 6) {
			BlockPos check = origin.relative(dir, i);
			if (!level.getBlockState(check.above(4)).isSolidRender(level, check.above(4))
					|| !level.getFluidState(check).isEmpty()) {
				return false;
			}
		}
		BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		for (int i = -half; i <= half; i++) {
			BlockPos base = origin.relative(dir, i);
			for (int w = -1; w <= 1; w++) {
				BlockPos col = base.relative(side, w);
				set(level, col.below(), random.nextFloat() < 0.7F ? planks : Blocks.GRAVEL.defaultBlockState());
				for (int h = 0; h < 3; h++) {
					BlockPos pos = col.above(h);
					if (!level.getFluidState(pos).isEmpty()) continue;
					set(level, pos, Blocks.AIR.defaultBlockState());
				}
			}
			if (Math.floorMod(i, 4) == 0) {
				// Ácsolat
				set(level, base.relative(side, -1), fence);
				set(level, base.relative(side, -1).above(), fence);
				set(level, base.relative(side, 1), fence);
				set(level, base.relative(side, 1).above(), fence);
				for (int w = -1; w <= 1; w++) {
					set(level, base.relative(side, w).above(2), planks);
				}
				if (random.nextFloat() < 0.4F) {
					set(level, base.above(1), Blocks.COBWEB.defaultBlockState());
				}
			} else if (random.nextFloat() < 0.55F) {
				set(level, base, Blocks.RAIL.defaultBlockState());
			}
			if (random.nextFloat() < 0.08F) {
				set(level, base.relative(side, random.nextBoolean() ? 1 : -1).above(2), Blocks.COBWEB.defaultBlockState());
			}
		}
		// Fülke spawnerrel és ládával
		BlockPos alcove = origin.relative(side, 2);
		for (int h = 0; h < 3; h++) {
			set(level, alcove.above(h), Blocks.AIR.defaultBlockState());
			set(level, alcove.relative(side).above(h), Blocks.AIR.defaultBlockState());
		}
		set(level, alcove.below(), planks);
		set(level, alcove.relative(side).below(), planks);
		spawner(level, alcove.relative(side), ModEntities.HAUNTED_MINER, random);
		chest(level, alcove, side.getOpposite(), loot("mine"), random, 0.5F);
		set(level, origin.relative(dir, 2).above(2), Blocks.LANTERN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
		wallSign(level, origin.relative(dir, -3).relative(side, -1).above(1), side,
				"sign.herobrine_visszateres.dig.1", "sign.herobrine_visszateres.dig.2");
		return true;
	}
}
