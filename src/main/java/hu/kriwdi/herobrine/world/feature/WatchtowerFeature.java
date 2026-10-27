package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Figyelőtorony: magas, vékony obszidián-netherrack oszlop, a tetején örök tűz.
 */
public class WatchtowerFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 2, 3)) {
			return false;
		}
		int height = 10 + random.nextInt(8);
		BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
		BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
		BlockState netherrack = Blocks.NETHERRACK.defaultBlockState();

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos column = base.offset(dx, 0, dz);
				foundation(level, column.below(), obsidian);
				boolean corner = dx != 0 && dz != 0;
				for (int h = 0; h < height; h++) {
					BlockState state = corner ? pick(random, obsidian, crying, 0.15F) : pick(random, netherrack, obsidian, 0.35F);
					set(level, column.above(h), state);
				}
			}
		}
		BlockPos top = base.above(height);
		set(level, top.below(), netherrack);
		fire(level, top);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				redstoneTorch(level, top.offset(sx, 0, sz));
			}
		}
		sign(level, base.relative(Direction.SOUTH, 2), 0, "sign.herobrine_visszateres.guard.1", "sign.herobrine_visszateres.guard.2");
		return true;
	}
}
