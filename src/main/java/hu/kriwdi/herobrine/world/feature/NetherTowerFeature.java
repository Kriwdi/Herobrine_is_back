package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Herobrine tornya a Netherben: 9x9-es feketekő torony támpillérekkel, a falak mentén körbefutó csigalépcsővel.
 * Szintenként más-más terem: lélektüzes előcsarnok, térképszoba, a hívek hálója (az ágyak a Netherben felrobbannak!)
 * és fegyverterem. A tetején lőréses kilátó, rajta arany tornyocska örök tűzzel.
 */
public class NetherTowerFeature extends HeroFeature {
	private static final int R = 4;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = netherFloor(level, origin, 12);
		if (base == null) {
			return false;
		}
		int height = 18;
		while (height < 26 && level.isEmptyBlock(base.above(height + 4))) {
			height++;
		}
		Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(random);

		// Talapzat és a torony héja
		for (int dx = -R - 1; dx <= R + 1; dx++) {
			for (int dz = -R - 1; dz <= R + 1; dz++) {
				BlockPos floor = base.offset(dx, -1, dz);
				foundation(level, floor, s(Blocks.NETHER_BRICKS));
				set(level, floor, Build.mix(random, s(Blocks.POLISHED_BLACKSTONE_BRICKS), 3, s(Blocks.NETHER_BRICKS), 2));
				boolean outside = Math.abs(dx) == R + 1 || Math.abs(dz) == R + 1;
				if (outside) continue;
				boolean wallX = Math.abs(dx) == R, wallZ = Math.abs(dz) == R;
				for (int h = 0; h < height; h++) {
					BlockPos pos = base.offset(dx, h, dz);
					if (wallX && wallZ) {
						set(level, pos, h % 7 == 6 ? s(Blocks.GILDED_BLACKSTONE) : s(Blocks.NETHER_BRICKS));
					} else if (wallX || wallZ) {
						boolean window = h % 6 == 3 && (dx == 0 || dz == 0 || Math.abs(dx) == 2 || Math.abs(dz) == 2);
						set(level, pos, window ? s(Blocks.IRON_BARS) : h % 6 == 0 ? s(Blocks.POLISHED_BLACKSTONE) : Build.blackstoneBricks(random));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
			}
		}
		// Támpillérek a sarkokon (lépcsőzetesen keskenyedő)
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				for (int h = 0; h < 8; h++) {
					set(level, base.offset(sx * (R + 1), h, sz * R), s(Blocks.NETHER_BRICKS));
					set(level, base.offset(sx * R, h, sz * (R + 1)), s(Blocks.NETHER_BRICKS));
				}
				set(level, base.offset(sx * (R + 1), 8, sz * R), Build.stair(Blocks.NETHER_BRICK_STAIRS, sx > 0 ? Direction.WEST : Direction.EAST, false));
				set(level, base.offset(sx * R, 8, sz * (R + 1)), Build.stair(Blocks.NETHER_BRICK_STAIRS, sz > 0 ? Direction.NORTH : Direction.SOUTH, false));
			}
		}

		// Csigalépcső a fal mentén (a belső gyűrűn)
		List<int[]> ring = ring(R - 1);
		int offset = random.nextInt(ring.size());
		for (int h = 0; h < height; h++) {
			int[] cell = ring.get((h + offset) % ring.size());
			int[] next = ring.get((h + offset + 1) % ring.size());
			Direction travel = toward(cell, next);
			set(level, base.offset(cell[0], h, cell[1]), Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, travel, false));
		}

		// Belső szintek (5x5): előcsarnok, térképszoba, hálóterem, fegyverterem
		int[] floors = {6, 12, 18};
		for (int f : floors) {
			if (f >= height - 3) break;
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					set(level, base.offset(dx, f - 1, dz), (Math.abs(dx) == 2 || Math.abs(dz) == 2) ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(Blocks.NETHER_BRICKS));
				}
			}
		}
		// Előcsarnok
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				set(level, base.offset(sx * 2, -1, sz * 2), s(Blocks.SOUL_SOIL));
				set(level, base.offset(sx * 2, 0, sz * 2), s(Blocks.SOUL_FIRE));
			}
		}
		for (int i = -1; i <= 1; i++) set(level, base.offset(i, 0, 0), Build.id("red_carpet"));
		chest(level, base.offset(0, 0, 1), Direction.NORTH, loot("nether_tower"), random, 0.7F);
		Build.hangingLantern(level, base.above(4), 0, true);
		// Térképszoba
		BlockPos map = base.above(6);
		set(level, map, s(Blocks.CARTOGRAPHY_TABLE));
		set(level, map.east(), s(Blocks.LECTERN));
		set(level, map.west(), s(Blocks.BOOKSHELF));
		set(level, map.north(), s(Blocks.BOOKSHELF));
		set(level, map.north().above(), Build.candles("black", 3, true));
		if (random.nextBoolean()) chest(level, map.south(), Direction.SOUTH, loot("nether_tower"), random, 0.3F);
		// Hálóterem: két ágy (a Netherben felrobban, ha valaki alszik benne)
		if (height > 15) {
			BlockPos dorm = base.above(12);
			Build.bed(level, dorm.offset(-1, 0, -1), Direction.NORTH, "red");
			Build.bed(level, dorm.offset(1, 0, -1), Direction.NORTH, "black");
			set(level, dorm.offset(0, 0, 1), Build.candles("red", 2, true));
			spawn(level, ModEntities.CULTIST, dorm, random);
		}
		// Fegyverterem
		if (height > 21) {
			BlockPos armory = base.above(18);
			Build.armorStand(level, armory.offset(-1, 0, 0), 90F, new ItemStack(Items.GOLDEN_HELMET), new ItemStack(Items.GOLDEN_CHESTPLATE),
					null, null, new ItemStack(Items.GOLDEN_SWORD));
			Build.armorStand(level, armory.offset(1, 0, 0), 270F, new ItemStack(Items.CHAINMAIL_HELMET), null, null, null,
					new ItemStack(Items.CROSSBOW));
			set(level, armory.offset(0, 0, -1), Build.skull(true, 0));
		}

		// Bejárat ívvel, előtte lámpások
		BlockPos doorPos = base.relative(door, R);
		clear(level, doorPos, doorPos.above());
		set(level, doorPos.above(2), Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, door, true));
		set(level, base.relative(door, R + 1).relative(door.getClockWise(), 2), Build.lantern(true, false));
		set(level, base.relative(door, R + 1).relative(door.getCounterClockWise(), 2), Build.lantern(true, false));
		set(level, doorPos.above(3).relative(door), Build.wallBanner("red", door));

		// Kilátó: kiugró párkány, lőrések, nyílás a lépcsőnek
		BlockPos roof = base.above(height);
		for (int dx = -R - 1; dx <= R + 1; dx++) {
			for (int dz = -R - 1; dz <= R + 1; dz++) {
				boolean rim = Math.abs(dx) == R + 1 || Math.abs(dz) == R + 1;
				set(level, roof.offset(dx, -1, dz), rim ? Build.stair(Blocks.NETHER_BRICK_STAIRS,
						Math.abs(dx) == R + 1 ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH), true)
						: s(Blocks.POLISHED_BLACKSTONE_BRICKS));
				clear(level, roof.offset(dx, 0, dz), roof.offset(dx, 6, dz));
				if (rim && (dx + dz) % 2 == 0) {
					set(level, roof.offset(dx, 0, dz), s(Blocks.NETHER_BRICKS));
					if (Math.abs(dx) == R + 1 && Math.abs(dz) == R + 1) redstoneTorch(level, roof.offset(dx, 1, dz));
				}
			}
		}
		// Nyílás a tetőn a lépcső utolsó fokai fölött, az utolsó fok a tető szintjén
		for (int h = height - 4; h <= height - 2; h++) {
			int[] cell = ring.get((h + offset) % ring.size());
			set(level, base.offset(cell[0], height - 1, cell[1]), s(Blocks.AIR));
		}
		int[] last = ring.get((height - 1 + offset) % ring.size());
		int[] after = ring.get((height + offset) % ring.size());
		set(level, base.offset(last[0], height - 1, last[1]), Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, toward(last, after), false));
		// Arany tornyocska örök tűzzel
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				set(level, roof.offset(dx, 0, dz), (dx == 0 || dz == 0) ? s(Blocks.POLISHED_BLACKSTONE) : s(Blocks.GOLD_BLOCK));
			}
		}
		set(level, roof.above(), s(Blocks.NETHERRACK));
		fire(level, roof.above(2));
		decorate(level, base, height, door, random);
		cultists(level, roof, 1 + random.nextInt(2), 3, random);
		cultists(level, base, 1 + random.nextInt(2), 2, random);
		return true;
	}

	/**
	 * Külső díszítés: négy kerek sarok-tornyocska kőkonzolokon, kúpos nether-tégla sisakkal és lélek-lámpással,
	 * aranyozott övpárkányok, csúcsíves kapukeret, és a falakon lógó láncok.
	 */
	private static void decorate(WorldGenLevel level, BlockPos base, int height, Direction door, RandomSource random) {
		hu.kriwdi.herobrine.world.Shapes.Frame f = new hu.kriwdi.herobrine.world.Shapes.Frame(level, base, door, random);
		// övpárkányok
		for (int h = 7; h < height - 2; h += 7) {
			for (int x = -R - 1; x <= R + 1; x++)
				for (int z = -R - 1; z <= R + 1; z++) {
					if (Math.abs(x) != R + 1 && Math.abs(z) != R + 1) continue;
					if (Math.abs(x) == R + 1 && Math.abs(z) == R + 1) continue;
					hu.kriwdi.herobrine.world.Shapes.L out = Math.abs(x) == R + 1 ? (x > 0 ? hu.kriwdi.herobrine.world.Shapes.L.RIGHT : hu.kriwdi.herobrine.world.Shapes.L.LEFT)
							: (z > 0 ? hu.kriwdi.herobrine.world.Shapes.L.FRONT : hu.kriwdi.herobrine.world.Shapes.L.BACK);
					if (f.air(x, h, z)) f.set(x, h, z, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, hu.kriwdi.herobrine.world.Shapes.Frame.opposite(out), true));
				}
		}
		// sarok-tornyocskák
		int t0 = height - 7;
		for (int sx = -1; sx <= 1; sx += 2)
			for (int sz = -1; sz <= 1; sz += 2) {
				int cx = sx * (R + 1), cz = sz * (R + 1);
				// konzol
				f.set(cx, t0 - 1, cz, s(Blocks.NETHER_BRICKS));
				f.set(cx, t0 - 2, cz, Build.stair(Blocks.NETHER_BRICK_STAIRS, f.dir(sx > 0 ? hu.kriwdi.herobrine.world.Shapes.L.LEFT : hu.kriwdi.herobrine.world.Shapes.L.RIGHT), true));
				for (int h = t0; h <= height + 2; h++) {
					for (int dx = -1; dx <= 1; dx++)
						for (int dz = -1; dz <= 1; dz++) {
							boolean ring = dx != 0 || dz != 0;
							if (!ring) continue;
							boolean slit = (h - t0) % 4 == 2 && (dx == 0 || dz == 0);
							f.set(cx + dx, h, cz + dz, slit ? s(Blocks.IRON_BARS) : (h - t0) % 4 == 0 ? s(Blocks.CHISELED_NETHER_BRICKS) : s(Blocks.NETHER_BRICKS));
						}
					f.set(cx, h, cz, s(Blocks.AIR));
				}
				f.set(cx, height + 2, cz, Build.lantern(true, true));
				f.set(cx, height + 3, cz, s(Blocks.NETHER_BRICKS));
				f.cone(cx, height + 3, cz, 2.0, Blocks.NETHER_BRICK_STAIRS, s(Blocks.NETHER_BRICKS), 1.0);
				f.set(cx, height + 6, cz, s(Blocks.NETHER_BRICK_FENCE));
				f.set(cx, height + 7, cz, s(Blocks.NETHER_BRICK_FENCE));
			}
		// csúcsíves kapukeret
		f.set(-1, 2, R, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, hu.kriwdi.herobrine.world.Shapes.L.LEFT, true));
		f.set(1, 2, R, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, hu.kriwdi.herobrine.world.Shapes.L.RIGHT, true));
		f.set(0, 3, R, s(Blocks.GILDED_BLACKSTONE));
		f.set(-2, 0, R + 1, s(Blocks.POLISHED_BLACKSTONE_WALL));
		f.set(2, 0, R + 1, s(Blocks.POLISHED_BLACKSTONE_WALL));
		f.set(-2, 1, R + 1, Build.lantern(true, false));
		f.set(2, 1, R + 1, Build.lantern(true, false));
		// láncok a falon
		for (int i = 0; i < 4; i++) {
			int h = 9 + random.nextInt(Math.max(1, height - 12));
			int x = random.nextInt(2 * R - 1) - R + 1;
			if (f.air(x, h, -R - 1) && hu.kriwdi.herobrine.compat.Compat.CHAIN != null) {
				for (int k = 0; k < 3; k++) if (f.air(x, h - k, -R - 1)) f.set(x, h - k, -R - 1, hu.kriwdi.herobrine.compat.Compat.CHAIN);
			}
		}
	}

	private static Direction toward(int[] from, int[] to) {
		int dx = to[0] - from[0], dz = to[1] - from[1];
		if (Math.abs(dx) >= Math.abs(dz)) return dx >= 0 ? Direction.EAST : Direction.WEST;
		return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
	}

	/** A belső gyűrű cellái körbe (óramutató járása szerint). */
	private static List<int[]> ring(int r) {
		List<int[]> cells = new ArrayList<>();
		for (int x = -r; x < r; x++) cells.add(new int[]{x, -r});
		for (int z = -r; z < r; z++) cells.add(new int[]{r, z});
		for (int x = r; x > -r; x--) cells.add(new int[]{x, r});
		for (int z = r; z > -r; z--) cells.add(new int[]{-r, z});
		return cells;
	}
}
