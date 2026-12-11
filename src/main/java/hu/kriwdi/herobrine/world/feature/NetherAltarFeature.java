package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes.Frame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Oltárrom a Netherben: háromlépcsős, kerek feketekő emelvény aranyozott peremmel és négy feljáróval.
 * A tetején égő idéző oltár, körülötte négy csontoszlop láncokon lógó koponyákkal és lélek-lámpásokkal,
 * a padlóban izzó magmaerek, a peremen lélektűz-parázstartók.
 */
public class NetherAltarFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = netherFloor(level, origin, 7);
		if (center == null) {
			return false;
		}
		int radius = 6;
		// Emelvény: három szint, kifelé lépcsőzve
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (!Build.inCircle(dx, dz, radius)) continue;
				double dist = Math.sqrt(dx * dx + dz * dz);
				int tier = dist <= 2.6 ? 2 : dist <= 4.4 ? 1 : 0;
				BlockPos floor = center.offset(dx, -1, dz);
				foundation(level, floor.below(), s(Blocks.BLACKSTONE));
				for (int t = 0; t <= tier; t++) {
					BlockPos pos = floor.above(t);
					boolean rimOfTier = t == tier && tier < 2 && dist > (tier == 0 ? 4.4 : 2.6) && dist <= (tier == 0 ? 4.4 : 2.6) + 1.2;
					set(level, pos, t < tier ? s(Blocks.POLISHED_BLACKSTONE_BRICKS)
							: rimOfTier && random.nextFloat() < 0.35F ? s(Blocks.GILDED_BLACKSTONE)
							: Build.mix(random, s(Blocks.POLISHED_BLACKSTONE), 4, s(Blocks.BLACKSTONE), 2, s(Blocks.MAGMA_BLOCK), 0.35F));
				}
				clear(level, floor.above(tier + 1), floor.above(tier + 7));
			}
		}
		BlockPos top = center.above(2);
		// Feljárók a négy égtáj felől
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			set(level, center.relative(dir, 4), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, dir.getOpposite(), false));
			set(level, center.relative(dir, 3).above(), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, dir.getOpposite(), false));
			set(level, center.relative(dir, 6), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, dir.getOpposite(), false));
		}
		// Oltár a csúcson
		set(level, top, s(Blocks.NETHERRACK));
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, top.offset(dx, 0, dz), (dx != 0 && dz != 0) ? s(Blocks.GOLD_BLOCK) : s(Blocks.GILDED_BLACKSTONE));
			}
		}
		fire(level, top.above());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			redstoneTorch(level, top.relative(dir, 2).relative(dir.getClockWise()));
		}
		// Baldachin az oltár fölött: négy oszlop fejezettel, mind a négy oldalon csúcsív, gerendázat és gúlatető tornyocskával
		Frame f = new Frame(level, center, Direction.SOUTH, random);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				f.column(sx * 3, 1, sz * 3, 6, s(Blocks.CHISELED_POLISHED_BLACKSTONE), () -> s(Blocks.NETHER_BRICKS), Blocks.NETHER_BRICK_STAIRS);
			}
		}
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				if (Math.abs(x) == 3 || Math.abs(z) == 3) f.set(x, 6, z, s(Blocks.NETHER_BRICKS));
			}
		}
		for (int k = -1; k <= 1; k += 2) {
			f.arch(-2, 2, 2, k * 3, 3, Blocks.NETHER_BRICK_STAIRS, s(Blocks.CHISELED_NETHER_BRICKS), true);
			new Frame(level, center, Direction.EAST, random).arch(-2, 2, 2, k * 3, 3, Blocks.NETHER_BRICK_STAIRS, s(Blocks.CHISELED_NETHER_BRICKS), true);
		}
		f.fill(-2, 7, -2, 2, 7, 2, s(Blocks.NETHER_BRICKS));
		f.hipRoof(-3, 3, -3, 3, 7, Blocks.NETHER_BRICK_STAIRS, s(Blocks.RED_NETHER_BRICKS));
		f.set(0, 11, 0, s(Blocks.NETHER_BRICK_FENCE));
		f.set(0, 12, 0, Build.lantern(true, false));
		Build.hangingLantern(level, f.at(0, 6, 0), 0, true);
		// Láncon lógó koponyák a négy ív alatt
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos hang = center.relative(dir, 3).above(5);
			if (Compat.CHAIN != null) set(level, hang, Compat.CHAIN);
		}
		// Lélektűz-parázstartók a peremen
		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4 + Math.PI / 8;
			BlockPos brazier = center.offset((int) Math.round(Math.cos(angle) * 5.5), 0, (int) Math.round(Math.sin(angle) * 5.5));
			if (!level.isEmptyBlock(brazier)) continue;
			set(level, brazier.below(), s(Blocks.SOUL_SOIL));
			set(level, brazier, random.nextBoolean() ? Build.campfire(true, true) : s(Blocks.SOUL_FIRE));
		}
		if (random.nextFloat() < 0.6F) {
			set(level, top.offset(2, 0, -1), Build.skull(false, random.nextInt(16)));
		}
		if (random.nextFloat() < 0.5F) {
			chest(level, center.offset(-3, 1, 1), Direction.EAST, loot("nether_altar"), random, 0.6F);
		}
		return true;
	}
}
