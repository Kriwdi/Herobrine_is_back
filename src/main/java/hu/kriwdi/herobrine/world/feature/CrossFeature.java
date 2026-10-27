package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sírkereszt: kőkereszt lélekhomok-dombon, a karjain redstone fáklyákkal.
 */
public class CrossFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 2, 2)) {
			return false;
		}
		boolean alongX = random.nextBoolean();
		BlockState stone = random.nextFloat() < 0.3F ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();

		// Sírdomb a kereszt előtt
		Direction front = alongX ? Direction.SOUTH : Direction.EAST;
		for (int i = 1; i <= 2; i++) {
			BlockPos mound = base.relative(front, i).below();
			set(level, mound, Blocks.SOUL_SAND.defaultBlockState());
			set(level, mound.relative(front.getClockWise()), Blocks.COARSE_DIRT.defaultBlockState());
			set(level, mound.relative(front.getCounterClockWise()), Blocks.COARSE_DIRT.defaultBlockState());
		}
		// Kereszt
		foundation(level, base.below(), Blocks.COBBLESTONE.defaultBlockState());
		for (int h = 0; h < 4; h++) {
			set(level, base.above(h), stone);
		}
		Direction side = alongX ? Direction.EAST : Direction.SOUTH;
		set(level, base.above(2).relative(side), stone);
		set(level, base.above(2).relative(side.getOpposite()), stone);
		redstoneTorch(level, base.above(3).relative(side));
		redstoneTorch(level, base.above(3).relative(side.getOpposite()));
		redstoneTorch(level, base.above(4));

		int rotation = front == Direction.SOUTH ? 0 : 12;
		sign(level, base.relative(front, 3), rotation, "sign.herobrine_visszateres.grave.1", "sign.herobrine_visszateres.grave.2", "sign.herobrine_visszateres.grave.3");
		return true;
	}
}
