package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Oltárrom a Netherben: égő idéző oltár feketekő gyűrűben, csontoszlopokkal.
 */
public class NetherAltarFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = netherFloor(level, origin, 5);
		if (center == null) {
			return false;
		}
		BlockState blackstone = Blocks.BLACKSTONE.defaultBlockState();
		BlockState polished = Blocks.POLISHED_BLACKSTONE.defaultBlockState();

		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > 4.5) continue;
				BlockPos floor = center.offset(dx, -1, dz);
				foundation(level, floor, pick(random, blackstone, polished, 0.4F));
				clear(level, floor.above(), floor.above(3));
			}
		}
		// Oltár
		set(level, center, Blocks.NETHERRACK.defaultBlockState());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, center.offset(dx, 0, dz), pick(random, Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.GILDED_BLACKSTONE.defaultBlockState(), 0.5F));
			}
		}
		fire(level, center.above());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			redstoneTorch(level, center.relative(dir, 2));
		}
		// Csontoszlopok lélek-lámpással
		for (int i = 0; i < 4; i++) {
			double angle = Math.PI / 4 + i * Math.PI / 2;
			BlockPos pillar = center.offset((int) Math.round(Math.cos(angle) * 3.5), 0, (int) Math.round(Math.sin(angle) * 3.5));
			int height = 2 + random.nextInt(2);
			for (int h = 0; h < height; h++) {
				set(level, pillar.above(h), Blocks.BONE_BLOCK.defaultBlockState());
			}
			set(level, pillar.above(height), Blocks.SOUL_LANTERN.defaultBlockState());
		}
		if (random.nextFloat() < 0.5F) {
			set(level, center.offset(2, 0, -3), Blocks.SKELETON_SKULL.defaultBlockState());
		}
		if (random.nextFloat() < 0.4F) {
			chest(level, center.offset(-3, 0, 1), Direction.EAST, loot("nether_altar"), random, 0.6F);
		}
		return true;
	}
}
