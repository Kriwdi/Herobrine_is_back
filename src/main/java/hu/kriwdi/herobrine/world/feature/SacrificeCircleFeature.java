package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

/**
 * Áldozati kör a Netherben: lélektűz gyűrű, középen láncra fűzött redstone fény, hívekkel.
 */
public class SacrificeCircleFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = netherFloor(level, origin, 6);
		if (center == null) {
			return false;
		}
		int radius = 4 + random.nextInt(2);
		for (int dx = -radius - 1; dx <= radius + 1; dx++) {
			for (int dz = -radius - 1; dz <= radius + 1; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius + 0.6) continue;
				BlockPos floor = center.offset(dx, -1, dz);
				foundation(level, floor, Blocks.BASALT.defaultBlockState());
				clear(level, floor.above(), floor.above(4));
				if (dist > radius - 0.6) {
					set(level, floor, Blocks.SOUL_SOIL.defaultBlockState());
					if (random.nextFloat() < 0.7F) {
						set(level, floor.above(), Blocks.SOUL_FIRE.defaultBlockState());
					}
				} else if (random.nextFloat() < 0.3F) {
					set(level, floor, Blocks.SOUL_SAND.defaultBlockState());
				}
			}
		}
		// Középső oszlop
		for (int h = 0; h < 3; h++) {
			set(level, center.above(h), Blocks.BONE_BLOCK.defaultBlockState());
		}
		set(level, center.above(3), Blocks.GOLD_BLOCK.defaultBlockState());
		redstoneTorch(level, center.above(4));
		cultists(level, center, 2 + random.nextInt(2), radius - 1, random);
		return true;
	}
}
