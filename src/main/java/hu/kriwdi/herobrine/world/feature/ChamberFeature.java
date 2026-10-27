package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rejtett kamra a mélyben: bejárat nélküli kőszoba, benne romos oltár és láda.
 * Bányászás közben lehet rábukkanni.
 */
public class ChamberFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		// Csak tömör kőbe épül, víz és barlang mellé nem.
		for (int dx = -4; dx <= 4; dx += 4) {
			for (int dy = -1; dy <= 4; dy += 5) {
				for (int dz = -4; dz <= 4; dz += 4) {
					BlockPos pos = origin.offset(dx, dy, dz);
					if (!level.getBlockState(pos).isSolidRender(level, pos) || !level.getFluidState(pos).isEmpty()) {
						return false;
					}
				}
			}
		}
		BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
		if (origin.getY() < 0) {
			bricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
			mossy = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
			cracked = Blocks.DEEPSLATE_TILES.defaultBlockState();
		}

		// Falak, padló, mennyezet
		for (int dx = -4; dx <= 4; dx++) {
			for (int dy = -1; dy <= 4; dy++) {
				for (int dz = -4; dz <= 4; dz++) {
					BlockPos pos = origin.offset(dx, dy, dz);
					boolean shell = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -1 || dy == 4;
					if (shell) {
						float roll = random.nextFloat();
						set(level, pos, roll < 0.2F ? mossy : roll < 0.35F ? cracked : bricks);
					} else {
						set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		// Romos oltár középen
		set(level, origin, Blocks.NETHERRACK.defaultBlockState());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, origin.offset(dx, 0, dz), pick(random, Blocks.GOLD_BLOCK.defaultBlockState(), bricks, 0.5F));
			}
		}
		fire(level, origin.above());
		// Fáklyák a falakon
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			wallTorch(level, origin.relative(dir, 3).above(2), dir.getOpposite());
		}
		// Pókháló a sarkokban
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				if (random.nextBoolean()) {
					set(level, origin.offset(sx * 3, 3, sz * 3), Blocks.COBWEB.defaultBlockState());
				}
			}
		}
		chest(level, origin.offset(0, 0, 3), Direction.NORTH, loot("chamber"), random, 1.0F);
		sign(level, origin.offset(-3, 0, -3), 2, "sign.herobrine_visszateres.deep.1", "sign.herobrine_visszateres.deep.2");
		return true;
	}
}
