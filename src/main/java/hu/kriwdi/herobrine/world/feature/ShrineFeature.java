package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes.Frame;
import hu.kriwdi.herobrine.world.Shapes.L;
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

		// 4) Csúcsíves kapu az oltár mögött: oszlopfők, oromzat, lógó lélek-lámpás, a kapu két oldalán pilaszterek
		Frame f = new Frame(level, c, front, random);
		gate(f, level, c, back, front);

		// 5) Oszlopsor körben: néhány ép (lábazat, fejezet, gyertya), a többi letört, darabjai a földön
		for (int i = 0; i < 7; i++) {
			double angle = i * Math.PI * 2 / 7 + random.nextDouble() * 0.2;
			int px = (int) Math.round(Math.cos(angle) * 5), pz = (int) Math.round(Math.sin(angle) * 5);
			if (pz <= -3 && Math.abs(px) <= 4) continue; // a kapu helye
			if (pz >= 3 && Math.abs(px) <= 1) continue;  // az ösvény
			int height = 2 + random.nextInt(4);
			boolean intact = height >= 4;
			f.set(px, -1, pz, s(Blocks.CHISELED_STONE_BRICKS));
			f.column(px, 0, pz, height, s(Blocks.CHISELED_STONE_BRICKS),
					() -> random.nextFloat() < 0.3F ? s(Blocks.MOSSY_STONE_BRICKS) : s(Blocks.STONE_BRICKS),
					intact ? Blocks.STONE_BRICK_STAIRS : null);
			if (intact) {
				f.set(px, height, pz, Build.slab(Blocks.SMOOTH_STONE_SLAB, false));
				float roll = random.nextFloat();
				if (roll < 0.5F) f.set(px, height + 1, pz, Build.candles("red", 1 + random.nextInt(3), true));
				else if (roll < 0.75F) f.set(px, height + 1, pz, Build.skull(false, random.nextInt(16)));
			} else {
				f.set(px, height - 1, pz, s(Blocks.CRACKED_STONE_BRICKS));
				Direction fall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
				BlockPos foot = f.at(px, 0, pz);
				for (int k = 1; k <= 2; k++) {
					BlockPos piece = foot.relative(fall, k);
					if (level.isEmptyBlock(piece)) set(level, piece, k == 1 ? Build.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false) : Build.slab(Blocks.STONE_BRICK_SLAB, false));
				}
			}
		}

		// Díszes padlóminta: belső gyűrű csiszolt andezit, egy vésett kőgyűrű és kifelé lépcsős perem
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) continue;
				if (d > 3.5 && d <= 4.4) f.set(dx, -1, dz, (dx + dz) % 2 == 0 ? s(Blocks.CHISELED_STONE_BRICKS) : s(Blocks.POLISHED_ANDESITE));
				else if (d <= 3.5) f.set(dx, -1, dz, s(Blocks.POLISHED_ANDESITE));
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

	/** A kapu: kőfal csúcsíves nyílással, oszlopfőkkel, lépcsős oromzattal és koponyával a csúcsán. */
	private static void gate(Frame f, WorldGenLevel level, BlockPos c, Direction back, Direction front) {
		RandomSource random = f.random;
		int z = -4;
		f.foundation(-3, z, 3, z, -1, () -> s(Blocks.STONE_BRICKS));
		f.fill(-3, 0, z, 3, 6, z, () -> Build.stoneBricks(random));
		f.arch(-2, 2, 0, z, 4, Blocks.STONE_BRICK_STAIRS, s(Blocks.CHISELED_STONE_BRICKS), true);
		// oromzat
		f.gableRoof(-3, 3, z, z, 7, true, Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB, Build.stoneBricks(random), 0);
		f.set(0, 10, z, Build.skull(true, f.rotation16(L.FRONT)));
		// pilaszterek elöl és hátul, fejezettel
		for (int x = -3; x <= 3; x += 6) {
			for (int dz = -1; dz <= 1; dz += 2) {
				f.set(x, 0, z + dz, s(Blocks.CHISELED_STONE_BRICKS));
				for (int y = 1; y <= 4; y++) f.set(x, y, z + dz, s(Blocks.STONE_BRICK_WALL));
				f.set(x, 5, z + dz, f.stair(Blocks.STONE_BRICK_STAIRS, dz > 0 ? L.BACK : L.FRONT, true));
			}
			f.set(x, 6, z + 1, Build.candles("red", 2, true));
		}
		// a nyílás szélén vésett kövek, alul küszöb
		f.set(-2, 0, z, Build.stair(Blocks.STONE_BRICK_STAIRS, f.dir(L.RIGHT), false));
		f.set(2, 0, z, Build.stair(Blocks.STONE_BRICK_STAIRS, f.dir(L.LEFT), false));
		f.set(-1, -1, z, s(Blocks.POLISHED_ANDESITE));
		f.set(0, -1, z, s(Blocks.CHISELED_STONE_BRICKS));
		f.set(1, -1, z, s(Blocks.POLISHED_ANDESITE));
		Build.hangingLantern(level, f.at(0, 3, z), 1, true);
		// repedések, moha
		for (int i = 0; i < 6; i++) {
			int x = random.nextInt(7) - 3, y = random.nextInt(7);
			if (!f.air(x, y, z)) f.set(x, y, z, random.nextBoolean() ? s(Blocks.MOSSY_STONE_BRICKS) : s(Blocks.CRACKED_STONE_BRICKS));
		}
	}
}
