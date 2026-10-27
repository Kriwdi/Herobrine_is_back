package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Szentély: romos idéző oltár mohás kőemelvényen, sarokoszlopokon redstone fáklyák.
 */
public class ShrineFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, center, 3, 2)) {
			return false;
		}
		BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
		BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();

		// Emelvény
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				BlockPos pos = center.offset(dx, -1, dz);
				foundation(level, pos, pick(random, mossy, cobble, 0.4F));
				clear(level, pos.above(), pos.above(4));
			}
		}
		// Oltár: középen netherrack, körülötte arany (romos: néhány hiányzik)
		set(level, center, Blocks.NETHERRACK.defaultBlockState());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, center.offset(dx, 0, dz), pick(random, Blocks.GOLD_BLOCK.defaultBlockState(), mossy, 0.45F));
			}
		}
		fire(level, center.above());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.75F) {
				redstoneTorch(level, center.relative(dir, 2));
			}
		}
		// Sarokoszlopok
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				int height = 2 + random.nextInt(2);
				BlockPos base = center.offset(sx * 3, 0, sz * 3);
				for (int h = 0; h < height; h++) {
					set(level, base.above(h), pick(random, mossy, cobble, 0.3F));
				}
				redstoneTorch(level, base.above(height));
			}
		}
		// Láda az oltár mögött, és egy tábla
		if (random.nextFloat() < 0.7F) {
			chest(level, center.offset(0, 0, 3), Direction.NORTH, loot("shrine"), random, 0.6F);
		}
		sign(level, center.offset(0, 0, -3), 8, randomSign(random));
		return true;
	}
}
