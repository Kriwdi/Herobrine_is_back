package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Áldozati kör a Netherben: bazalt menhirek gyűrűje (néhány ledőlt), köztük lélektűz-árok.
 * Középen csontemelvény az áldozati asztallal (vörös "vérfolt"), fölötte csontkeretről láncon lógó koponyák,
 * a körben netherbibircsók-foltok és koponyakupacok. A hívek a kör szélén állnak.
 */
public class SacrificeCircleFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = netherFloor(level, origin, 7);
		if (center == null) {
			return false;
		}
		int radius = 7;
		for (int dx = -radius - 1; dx <= radius + 1; dx++) {
			for (int dz = -radius - 1; dz <= radius + 1; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius + 0.6) continue;
				BlockPos floor = center.offset(dx, -1, dz);
				foundation(level, floor, s(Blocks.BASALT));
				clear(level, floor.above(), floor.above(6));
				if (dist > radius - 1.4) {
					// Lélektűz-árok
					set(level, floor, s(Blocks.SOUL_SOIL));
					if (random.nextFloat() < 0.75F) set(level, floor.above(), s(Blocks.SOUL_FIRE));
				} else if (dist > radius - 2.4) {
					set(level, floor, Build.mix(random, s(Blocks.POLISHED_BASALT), 3, s(Blocks.SMOOTH_BASALT), 2));
				} else {
					set(level, floor, Build.mix(random, s(Blocks.SOUL_SAND), 3, s(Blocks.SOUL_SOIL), 2, s(Blocks.BLACKSTONE), 2,
							s(Blocks.NETHER_WART_BLOCK), 0.4F));
					if (random.nextFloat() < 0.06F && dist > 3) {
						set(level, floor, s(Blocks.SOUL_SAND));
						set(level, floor.above(), Blocks.NETHER_WART.defaultBlockState());
					}
				}
			}
		}
		// Kőkör: az égtájakon trilitonok (két álló kő szemöldökkővel), köztük elvékonyodó menhirek
		int stones = 8;
		for (int i = 0; i < stones; i++) {
			double angle = i * Math.PI * 2 / stones;
			BlockPos stone = center.offset((int) Math.round(Math.cos(angle) * (radius - 2)), 0, (int) Math.round(Math.sin(angle) * (radius - 2)));
			if (i % 2 == 0) {
				Direction.Axis tangent = (i % 4 == 0) ? Direction.Axis.Z : Direction.Axis.X;
				Direction t = tangent == Direction.Axis.Z ? Direction.SOUTH : Direction.EAST;
				boolean broken = random.nextFloat() < 0.25F;
				for (int k = -1; k <= 1; k += 2) {
					BlockPos leg = stone.relative(t, k);
					set(level, leg.below(), s(Blocks.POLISHED_BLACKSTONE_BRICKS));
					for (int h = 0; h < 4; h++) set(level, leg.above(h), h == 0 ? s(Blocks.CHISELED_POLISHED_BLACKSTONE) : Build.axis(Blocks.POLISHED_BASALT, Direction.Axis.Y));
				}
				if (broken) {
					// a szemöldökkő lezuhant, ferdén fekszik a lábaknál
					Direction out = Direction.getApproximateNearest(stone.getX() - center.getX(), 0, stone.getZ() - center.getZ());
					for (int k = -1; k <= 1; k++) set(level, stone.relative(out).relative(t, k), Build.axis(Blocks.BASALT, tangent));
				} else {
					for (int k = -2; k <= 2; k++) {
						BlockPos lintel = stone.relative(t, k).above(4);
						set(level, lintel, Math.abs(k) == 2 ? Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, k > 0 ? t.getOpposite() : t, false)
								: Build.axis(Blocks.BASALT, tangent));
					}
					set(level, stone.above(5), random.nextBoolean() ? Build.skull(true, random.nextInt(16)) : Build.candles("red", 3, true));
					if (Compat.CHAIN != null) {
						set(level, stone.above(3), Compat.CHAIN);
						set(level, stone.above(2), Build.lantern(true, true));
					}
				}
				continue;
			}
			int height = 3 + random.nextInt(3);
			for (int h = 0; h < height; h++) {
				set(level, stone.above(h), h == height - 2 && random.nextBoolean() ? s(Blocks.GILDED_BLACKSTONE)
						: Build.axis(Blocks.POLISHED_BASALT, Direction.Axis.Y));
			}
			set(level, stone.above(height), s(Blocks.POLISHED_BLACKSTONE_WALL));
			if (random.nextFloat() < 0.5F) set(level, stone.above(height + 1), Build.skull(random.nextFloat() < 0.3F, random.nextInt(16)));
			else redstoneTorch(level, stone.above(height + 1));
			// a menhir tövében lépcsős talp
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (level.isEmptyBlock(stone.relative(d))) set(level, stone.relative(d), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, d.getOpposite(), false));
			}
		}
		// Csontemelvény az áldozati asztallal
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				set(level, center.offset(dx, 0, dz), rim ? Build.slab(Blocks.POLISHED_BLACKSTONE_SLAB, false) : s(Blocks.BONE_BLOCK));
			}
		}
		BlockPos table = center.above();
		set(level, table.west(), Build.slab(Blocks.POLISHED_BLACKSTONE_SLAB, true));
		set(level, table, Build.slab(Blocks.POLISHED_BLACKSTONE_SLAB, true));
		set(level, table.east(), Build.slab(Blocks.POLISHED_BLACKSTONE_SLAB, true));
		set(level, table.above(), Build.id("red_carpet"));
		if (random.nextBoolean()) set(level, table.east().above(), Build.id("red_carpet"));
		set(level, table.west().above(), Build.candles("red", 2, true));
		// Csontkeret az asztal fölött, láncokon lógó koponyákkal
		for (int side = -2; side <= 2; side += 4) {
			for (int h = 1; h <= 5; h++) set(level, center.offset(side, h, 0), Build.axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
		}
		for (int dx = -2; dx <= 2; dx++) set(level, center.offset(dx, 6, 0), Build.axis(Blocks.BONE_BLOCK, Direction.Axis.X));
		for (int dx = -1; dx <= 1; dx += 2) {
			set(level, center.offset(dx, 5, 0), Compat.CHAIN);
			set(level, center.offset(dx, 4, 0), Compat.CHAIN);
			set(level, center.offset(dx, 3, 0), Build.skull(dx > 0, random.nextInt(16)));
		}
		set(level, center.offset(0, 5, 0), Build.lantern(true, true));
		// Koponyakupacok
		for (int i = 0; i < 3; i++) {
			BlockPos pile = center.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
			if (Math.abs(pile.getX() - center.getX()) <= 2 && Math.abs(pile.getZ() - center.getZ()) <= 2) continue;
			if (level.isEmptyBlock(pile)) set(level, pile, Build.skull(false, random.nextInt(16)));
		}
		cultists(level, center, 2 + random.nextInt(3), radius - 3, random);
		return true;
	}
}
