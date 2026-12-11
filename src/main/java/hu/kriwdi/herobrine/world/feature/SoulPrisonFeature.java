package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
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
 * Lélekbörtön (Nether): hosszú, bazaltoszlopos feketekő épület. Középen lélek-lámpásos folyosó,
 * két oldalán három-három rácsos cella (lélekhomok, láncok, csontok, egy-egy elveszett lélek).
 * A folyosó végén az őrszoba a fegyőr asztalával, ládával; a kaput két wither-koponya őrzi. Lovagok vigyáznak rá.
 */
public class SoulPrisonFeature extends HeroFeature {
	private static final int HX = 6;
	private static final int HZ = 9;
	private static final int HEIGHT = 6;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = netherFloor(level, origin, 8);
		if (base == null) {
			return false;
		}
		// Héj
		for (int dx = -HX; dx <= HX; dx++) {
			for (int dz = -HZ; dz <= HZ; dz++) {
				BlockPos floor = base.offset(dx, -1, dz);
				foundation(level, floor, s(Blocks.BLACKSTONE));
				set(level, floor, Math.abs(dx) <= 1 ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(Blocks.SOUL_SOIL));
				boolean wallX = Math.abs(dx) == HX, wallZ = Math.abs(dz) == HZ;
				for (int h = 0; h <= HEIGHT; h++) {
					BlockPos pos = base.offset(dx, h, dz);
					if (h == HEIGHT) {
						set(level, pos, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
					} else if ((wallX || wallZ) && (Math.floorMod(dz, 3) == 0 && wallX || wallX && wallZ)) {
						set(level, pos, Build.axis(Blocks.BASALT, Direction.Axis.Y)); // oszlopok
					} else if (wallX || wallZ) {
						boolean slit = h == 3 && wallX && Math.floorMod(dz, 3) == 1;
						set(level, pos, slit ? s(Blocks.IRON_BARS) : Build.blackstoneBricks(random));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
				clear(level, base.offset(dx, HEIGHT + 1, dz), base.offset(dx, HEIGHT + 2, dz));
			}
		}
		// Lőréses tetőperem
		for (int dx = -HX; dx <= HX; dx++) {
			for (int dz = -HZ; dz <= HZ; dz++) {
				boolean rim = Math.abs(dx) == HX || Math.abs(dz) == HZ;
				if (rim && (dx + dz) % 2 == 0) set(level, base.offset(dx, HEIGHT + 1, dz), s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL));
			}
		}
		// Kapu délen, két wither-koponyával
		clear(level, base.offset(0, 0, HZ), base.offset(0, 2, HZ));
		set(level, base.offset(-1, 3, HZ + 1), Build.wallSkull(true, Direction.SOUTH));
		set(level, base.offset(1, 3, HZ + 1), Build.wallSkull(true, Direction.SOUTH));
		set(level, base.offset(0, 3, HZ), s(Blocks.CHISELED_POLISHED_BLACKSTONE));
		set(level, base.offset(0, 2, HZ + 1), Build.lantern(true, true));
		set(level, base.offset(0, 3, HZ + 1), Compat.CHAIN);

		// Cellák: három-három a folyosó két oldalán
		for (int side = -1; side <= 1; side += 2) {
			for (int cell = 0; cell < 3; cell++) {
				int zc = -HZ + 4 + cell * 4;
				// Válaszfalak
				for (int x = 2; x < HX; x++) {
					for (int h = 0; h < HEIGHT; h++) {
						set(level, base.offset(side * x, h, zc - 2), Build.blackstoneBricks(random));
						set(level, base.offset(side * x, h, zc + 2), Build.blackstoneBricks(random));
					}
				}
				// Rácsfal a folyosó felé, ajtónyílás nélkül
				for (int dz = -1; dz <= 1; dz++) {
					for (int h = 0; h < 4; h++) set(level, base.offset(side * 2, h, zc + dz), s(Blocks.IRON_BARS));
					set(level, base.offset(side * 2, 4, zc + dz), s(Blocks.POLISHED_BLACKSTONE_BRICKS));
				}
				// Berendezés: láncok a falon, csontok, lélek
				BlockPos inner = base.offset(side * (HX - 1), 0, zc);
				set(level, inner.above(3), Compat.CHAIN);
				set(level, inner.above(2), Compat.CHAIN);
				set(level, inner.offset(0, 0, random.nextBoolean() ? 1 : -1), random.nextBoolean() ? Build.skull(false, random.nextInt(16)) : s(Blocks.BONE_BLOCK));
				if (random.nextFloat() < 0.4F) set(level, inner.offset(-side, 0, 1), Build.slab(Blocks.POLISHED_BLACKSTONE_SLAB, false));
				spawn(level, ModEntities.LOST_SOUL, base.offset(side * 4, 1, zc), random);
			}
		}
		// Lélek-lámpások a folyosón
		for (int dz = -HZ + 3; dz <= HZ - 3; dz += 4) {
			Build.hangingLantern(level, base.offset(0, HEIGHT - 2, dz), 1, true);
		}
		// Őrszoba az északi végen
		BlockPos guard = base.offset(0, 0, -HZ + 1);
		set(level, guard.offset(-1, 0, 0), Build.stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, false));
		set(level, guard.offset(1, 0, 0), s(Blocks.DARK_OAK_FENCE));
		set(level, guard.offset(1, 1, 0), s(Blocks.DARK_OAK_PRESSURE_PLATE));
		set(level, guard.offset(0, 0, 0), s(Blocks.LECTERN));
		chest(level, guard.offset(-HX + 2, 0, 0), Direction.EAST, loot("prison"), random, 0.6F);
		set(level, guard.offset(HX - 2, 0, 0), s(Blocks.BARREL));
		set(level, guard.offset(0, 3, -1).south(), Build.wallBanner("black", Direction.SOUTH));
		decorate(level, base, random);
		spawn(level, ModEntities.KNIGHT, base.offset(0, 0, 2), random);
		if (random.nextBoolean()) {
			spawn(level, ModEntities.KNIGHT, base.offset(0, 0, -4), random);
		}
		return true;
	}

	/**
	 * Külső: négy sarokbástya pártázattal és lélek-lámpással, támpillérek a bazaltoszlopoknál,
	 * kaputorony csúcsíves átjáróval, és a kapu két oldalán láncon lógó vasketrecek.
	 */
	private static void decorate(WorldGenLevel level, BlockPos base, RandomSource random) {
		hu.kriwdi.herobrine.world.Shapes.Frame f = new hu.kriwdi.herobrine.world.Shapes.Frame(level, base, Direction.SOUTH, random);
		// Az f keretben: x = kelet felé (-x a nyugat), z = dél felé (a kapu). A frame RIGHT iránya = kelet.
		for (int sx = -1; sx <= 1; sx += 2)
			for (int sz = -1; sz <= 1; sz += 2) {
				int cx = sx * HX, cz = sz * HZ;
				for (int h = 0; h <= HEIGHT + 4; h++)
					for (int dx = -1; dx <= 1; dx++)
						for (int dz = -1; dz <= 1; dz++) {
							BlockState st = h == HEIGHT + 3 ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : h % 4 == 0 ? s(Blocks.POLISHED_BLACKSTONE) : Build.blackstoneBricks(random);
							if (h == HEIGHT + 4) st = (dx + dz) % 2 == 0 ? s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) : s(Blocks.AIR);
							f.set(cx + dx, h, cz + dz, st);
						}
				f.set(cx, HEIGHT + 4, cz, s(Blocks.SOUL_SOIL));
				f.set(cx, HEIGHT + 5, cz, s(Blocks.SOUL_FIRE));
				f.set(cx + sx * 2, HEIGHT + 1, cz, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, sx > 0 ? hu.kriwdi.herobrine.world.Shapes.L.LEFT : hu.kriwdi.herobrine.world.Shapes.L.RIGHT, true));
				f.set(cx, HEIGHT + 1, cz + sz * 2, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, sz > 0 ? hu.kriwdi.herobrine.world.Shapes.L.BACK : hu.kriwdi.herobrine.world.Shapes.L.FRONT, true));
				f.set(cx + sx * 2, HEIGHT + 2, cz, Build.lantern(true, false));
			}
		// támpillérek a hosszanti falakon (a bazaltoszlopoknál)
		for (int dz = -HZ + 3; dz <= HZ - 3; dz += 3) {
			f.buttress(-HX, 0, dz, hu.kriwdi.herobrine.world.Shapes.L.LEFT, 4, () -> Build.blackstoneBricks(random), Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
			f.buttress(HX, 0, dz, hu.kriwdi.herobrine.world.Shapes.L.RIGHT, 4, () -> Build.blackstoneBricks(random), Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
		}
		// kaputorony a déli oldalon
		for (int x = -2; x <= 2; x++)
			for (int z = HZ; z <= HZ + 2; z++)
				for (int h = 0; h <= HEIGHT + 3; h++) {
					boolean edge = Math.abs(x) == 2 || z == HZ + 2 && h > 3 || h >= HEIGHT + 2;
					if (h == HEIGHT + 3) f.set(x, h, z, (x + z) % 2 == 0 ? s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) : s(Blocks.AIR));
					else f.set(x, h, z, edge || h > 3 ? (Math.abs(x) == 2 && z == HZ + 2 ? s(Blocks.POLISHED_BLACKSTONE) : Build.blackstoneBricks(random)) : s(Blocks.AIR));
				}
		f.arch(-1, 1, 0, HZ + 2, 3, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, s(Blocks.CHISELED_POLISHED_BLACKSTONE), true);
		f.set(0, 0, HZ, s(Blocks.AIR));
		f.set(0, 1, HZ, s(Blocks.AIR));
		f.set(0, 2, HZ, s(Blocks.AIR));
		for (int x = -1; x <= 1; x++) f.set(x, 3, HZ + 1, s(Blocks.IRON_BARS)); // csapórács-szerű rács fent
		f.set(-1, 5, HZ + 3, Build.wallSkull(true, Direction.SOUTH));
		f.set(1, 5, HZ + 3, Build.wallSkull(true, Direction.SOUTH));
		f.set(0, 6, HZ + 2, s(Blocks.CHISELED_POLISHED_BLACKSTONE));
		// lógó vasketrecek a kapu két oldalán
		for (int side = -1; side <= 1; side += 2) {
			int x = side * 4, z = HZ + 2;
			if (hu.kriwdi.herobrine.compat.Compat.CHAIN != null) f.set(x, HEIGHT + 1, z, hu.kriwdi.herobrine.compat.Compat.CHAIN);
			f.set(x, HEIGHT, z, hu.kriwdi.herobrine.compat.Compat.CHAIN);
			f.set(x, HEIGHT - 1, z, s(Blocks.POLISHED_BLACKSTONE_SLAB));
			f.set(x, HEIGHT - 2, z, s(Blocks.IRON_BARS));
			f.set(x, HEIGHT - 3, z, s(Blocks.IRON_BARS));
			f.set(x, HEIGHT - 4, z, s(Blocks.POLISHED_BLACKSTONE_SLAB));
			f.set(x, HEIGHT + 1, z - 1, s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL));
		}
	}
}
