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
		spawn(level, ModEntities.KNIGHT, base.offset(0, 0, 2), random);
		if (random.nextBoolean()) {
			spawn(level, ModEntities.KNIGHT, base.offset(0, 0, -4), random);
		}
		return true;
	}
}
