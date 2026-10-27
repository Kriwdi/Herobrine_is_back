package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Szentély: romos idézőoltár egy lépcsőzetes, mohos kőemelvényen. Mögötte kettős oszlopkapu
 * lógó lélek-lámpással, körben ledőlt oszlopok, gyertyák, koponyák, csontok és régi áldozatok maradványai.
 */
public class ShrineFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, c, 5, 2)) {
			return false;
		}
		Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Direction back = front.getOpposite();
		Direction side = front.getClockWise();

		// 1) Kör alakú, kopott kőpadló (sugár 6), a széle beleolvad a talajba
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				if (!Build.inCircle(dx, dz, 6)) continue;
				BlockPos floor = c.offset(dx, -1, dz);
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > 5 && random.nextFloat() < 0.45F) continue; // szétszórt szél
				Build.foundation(level, floor, s(Blocks.COBBLESTONE));
				set(level, floor, dist > 4.5 ? Build.cobble(random) : Build.stoneBricks(random));
				clear(level, floor.above(), floor.above(6));
			}
		}

		// 2) Lépcsős emelvény (5x5) az oltár alatt
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				BlockPos pos = c.offset(dx, 0, dz);
				if (!edge) {
					set(level, pos, s(Blocks.POLISHED_ANDESITE));
				} else if ((Math.abs(dx) == 2 && Math.abs(dz) == 2) || dx == 0 || dz == 0) {
					set(level, pos, s(Blocks.CHISELED_STONE_BRICKS));
				} else {
					Direction out = Math.abs(dx) == 2 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
					set(level, pos, Build.stair(random.nextFloat() < 0.3F ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, out.getOpposite(), false));
				}
			}
		}

		// 3) Az oltár: arany a netherrack körül, örök tűz, négy redstone fáklya (az eredeti idézés formája)
		BlockPos altar = c.above();
		set(level, altar, s(Blocks.NETHERRACK));
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, altar.offset(dx, 0, dz), random.nextFloat() < 0.35F ? s(Blocks.MOSSY_COBBLESTONE) : s(Blocks.GOLD_BLOCK));
			}
		}
		fire(level, altar.above());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.85F) redstoneTorch(level, altar.relative(dir, 2));
		}

		// 4) Kettős oszlopkapu az oltár mögött, szemöldökfával és lógó lélek-lámpással
		BlockPos gate = c.relative(back, 4);
		for (int s2 = -2; s2 <= 2; s2 += 4) {
			BlockPos col = gate.relative(side, s2);
			Build.foundation(level, col.below(), s(Blocks.STONE_BRICKS));
			for (int h = 0; h < 5; h++) set(level, col.above(h), h == 0 ? s(Blocks.CHISELED_STONE_BRICKS) : Build.stoneBricks(random));
		}
		for (int s2 = -2; s2 <= 2; s2++) {
			BlockPos lintel = gate.relative(side, s2).above(5);
			if (Math.abs(s2) == 2) {
				set(level, lintel, s(Blocks.STONE_BRICKS));
			} else if (s2 == 0) {
				set(level, lintel, s(Blocks.CHISELED_STONE_BRICKS));
			} else {
				set(level, lintel, Build.slab(Blocks.STONE_BRICK_SLAB, false));
			}
		}
		set(level, gate.relative(side, -2).above(6), Build.stair(Blocks.STONE_BRICK_STAIRS, side, false));
		set(level, gate.relative(side, 2).above(6), Build.stair(Blocks.STONE_BRICK_STAIRS, side.getOpposite(), false));
		set(level, gate.above(6), Build.skull(true, front.get2DDataValue() * 4));
		Build.hangingLantern(level, gate.above(3), 1, true);

		// 5) Ledőlt / félbetört oszlopok körben
		for (int i = 0; i < 6; i++) {
			double angle = i * Math.PI / 3 + random.nextDouble() * 0.3;
			BlockPos pillar = c.offset((int) Math.round(Math.cos(angle) * 5), 0, (int) Math.round(Math.sin(angle) * 5));
			if (pillar.distManhattan(gate) < 4) continue;
			int height = random.nextInt(4);
			for (int h = 0; h < height; h++) set(level, pillar.above(h), s(random.nextBoolean() ? Blocks.MOSSY_STONE_BRICK_WALL : Blocks.STONE_BRICK_WALL));
			BlockPos top = pillar.above(height);
			float roll = random.nextFloat();
			if (roll < 0.3F) {
				set(level, top, Build.candles("red", 1 + random.nextInt(3), true));
			} else if (roll < 0.5F) {
				set(level, top, Build.skull(false, random.nextInt(16)));
			} else if (roll < 0.75F) {
				redstoneTorch(level, top);
			} else {
				// a ledőlt oszlop darabjai a földön
				Direction fall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
				for (int k = 1; k <= 2; k++) {
					BlockPos piece = pillar.relative(fall, k);
					if (level.isEmptyBlock(piece)) set(level, piece, Build.axis(Blocks.BONE_BLOCK, fall.getAxis()));
				}
			}
		}

		// 6) Áldozati maradványok: gyertyák, csontok, korsók, pókháló
		for (int i = 0; i < 7; i++) {
			BlockPos pos = c.offset(random.nextInt(11) - 5, 0, random.nextInt(11) - 5);
			if (Math.abs(pos.getX() - c.getX()) <= 2 && Math.abs(pos.getZ() - c.getZ()) <= 2) continue;
			if (!level.isEmptyBlock(pos)) continue;
			BlockState deco = Build.mix(random,
					Build.candles("black", 1 + random.nextInt(4), random.nextBoolean()), 3,
					s(Blocks.POTTED_WITHER_ROSE), 1,
					s(Blocks.POTTED_DEAD_BUSH), 2,
					s(Blocks.DECORATED_POT), 1,
					Build.skull(false, random.nextInt(16)), 1,
					s(Blocks.COBWEB), 2);
			set(level, pos, deco);
		}

		// 7) Kavicsos ösvény az emelvény elé
		for (int i = 3; i <= 9; i++) {
			BlockPos column = c.relative(front, i).relative(side, random.nextInt(3) - 1);
			int y = surface(level, column.getX(), column.getZ()) - 1;
			BlockPos ground = new BlockPos(column.getX(), y, column.getZ());
			if (level.getFluidState(ground).isEmpty() && i > 5) set(level, ground, random.nextBoolean() ? s(Blocks.GRAVEL) : s(Blocks.COARSE_DIRT));
		}

		// 8) Láda az oltár mögött, tábla elöl
		if (random.nextFloat() < 0.75F) {
			chest(level, c.relative(back, 2).above(), front, loot("shrine"), random, 0.6F);
		}
		BlockPos signPos = c.relative(front, 3);
		sign(level, signPos, front.get2DDataValue() * 4, randomSign(random));
		return true;
	}
}
