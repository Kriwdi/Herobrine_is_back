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
 * Fekete obeliszk: obszidián tű arany koronával. Alatta rejtett kincs, mellette lovag és hívő őrködik.
 */
public class ObeliskFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 4, 3)) {
			return false;
		}
		BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
		BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
		BlockState blackstone = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
		// Talapzat 7x7
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				BlockPos pos = base.offset(dx, -1, dz);
				foundation(level, pos, blackstone);
				clear(level, pos.above(), pos.above(3));
			}
		}
		// Tű: 3x3 alul, 1x1 felül
		int height = 14 + random.nextInt(7);
		for (int h = 0; h < height; h++) {
			int r = h < height * 0.6 ? 1 : 0;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					set(level, base.offset(dx, h, dz), random.nextFloat() < 0.12F ? crying : obsidian);
				}
			}
		}
		set(level, base.above(height), Blocks.GOLD_BLOCK.defaultBlockState());
		redstoneTorch(level, base.above(height + 1));
		// Négy kis oszlop
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				BlockPos pillar = base.offset(sx * 3, 0, sz * 3);
				set(level, pillar, blackstone);
				set(level, pillar.above(), blackstone);
				redstoneTorch(level, pillar.above(2));
			}
		}
		// Rejtett kincs a talapzat alatt
		BlockPos hidden = base.offset(0, -3, 2);
		set(level, hidden.below(), blackstone);
		chest(level, hidden, Direction.NORTH, loot("obelisk"), random, 0.8F);
		spawn(level, ModEntities.KNIGHT, base.offset(2, 0, -2), random);
		spawn(level, ModEntities.CULTIST, base.offset(-2, 0, 2), random);
		sign(level, base.offset(0, 0, 3), 0, "sign.herobrine_visszateres.obelisk.1", "sign.herobrine_visszateres.obelisk.2");
		return true;
	}
}
