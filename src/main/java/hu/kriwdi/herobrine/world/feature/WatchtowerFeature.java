package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Figyelőtorony: magas, karcsú obszidián-netherrack torony, belül létrával és pihenőkkel.
 * A tetején lőréses kilátó örök tűzzel, és két fehéren izzó "szem"-ablak, ami a vidéket figyeli.
 */
public class WatchtowerFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 3, 3)) {
			return false;
		}
		int height = 14 + random.nextInt(7);
		Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		BlockState obsidian = s(Blocks.OBSIDIAN);
		BlockState crying = s(Blocks.CRYING_OBSIDIAN);

		// 1) Széles, lépcsős talapzat (7x7) feketekőből
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				BlockPos pos = base.offset(dx, -1, dz);
				Build.foundation(level, pos, s(Blocks.BLACKSTONE));
				set(level, pos, Build.mix(random, s(Blocks.POLISHED_BLACKSTONE), 3, s(Blocks.BLACKSTONE), 2, s(Blocks.COBBLESTONE), 1));
				clear(level, pos.above(), pos.above(height + 4));
				boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				if (rim && !(Math.abs(dx) == 3 && Math.abs(dz) == 3)) {
					Direction out = Math.abs(dx) == 3 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
					set(level, pos.above(), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, out.getOpposite(), false));
				}
			}
		}

		// 2) A torony teste 5x5: obszidián sarkok, netherrack/feketekő falak, belül üreges
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean cornerX = Math.abs(dx) == 2, cornerZ = Math.abs(dz) == 2;
				for (int h = 0; h < height; h++) {
					BlockPos pos = base.offset(dx, h, dz);
					if (cornerX && cornerZ) {
						set(level, pos, h % 6 == 5 ? crying : obsidian);
					} else if (cornerX || cornerZ) {
						boolean slit = h % 5 == 3 && (dx == 0 || dz == 0);
						set(level, pos, slit ? s(Blocks.IRON_BARS)
								: Build.mix(random, s(Blocks.NETHER_BRICKS), 4, s(Blocks.NETHERRACK), 2, s(Blocks.CRACKED_NETHER_BRICKS), 1, crying, 0.2F));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
			}
		}
		// Ajtónyílás, fölötte ív
		BlockPos doorPos = base.relative(door, 2);
		clear(level, doorPos, doorPos.above());
		set(level, doorPos.above(2), Build.stair(Blocks.NETHER_BRICK_STAIRS, door, true));

		// 3) Létra a belső falon, 5 blokkonként pihenő (félblokk)
		Direction ladderWall = door.getOpposite();
		for (int h = 0; h < height; h++) {
			BlockPos ladder = base.relative(ladderWall, 1);
			set(level, ladder.above(h), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, door));
			if (h > 0 && h % 5 == 0 && h < height - 2) {
				for (int a = -1; a <= 1; a++) {
					for (int b = -1; b <= 0; b++) {
						if (a == 0 && b == -1) continue; // a létra helye
						BlockPos landing = base.relative(door.getClockWise(), a).relative(door, b).above(h);
						set(level, landing, Build.slab(Blocks.NETHER_BRICK_SLAB, true));
					}
				}
				Build.hangingLantern(level, base.relative(door, 1).above(h - 1), 0, true);
			}
		}

		// 4) Kilátó: kiugró párkány, lőrések, sarkokban kis tornyocskák
		BlockPos top = base.above(height);
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				set(level, top.offset(dx, -1, dz), rim ? Build.stair(Blocks.NETHER_BRICK_STAIRS,
						Math.abs(dx) == 3 ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH), true)
						: s(Blocks.NETHER_BRICKS));
				if (rim) {
					boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
					if (corner) {
						set(level, top.offset(dx, 0, dz), obsidian);
						set(level, top.offset(dx, 1, dz), obsidian);
						redstoneTorch(level, top.offset(dx, 2, dz));
					} else if ((dx + dz) % 2 == 0) {
						set(level, top.offset(dx, 0, dz), s(Blocks.NETHER_BRICK_FENCE));
					}
				}
			}
		}
		// A létra feljáró nyílása
		set(level, top.below().relative(ladderWall, 1), s(Blocks.AIR));
		set(level, top.below().relative(ladderWall, 1), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, door));

		// 5) Örök tűz egy feketekő tálban középen
		set(level, top, s(Blocks.NETHERRACK));
		fire(level, top.above());
		set(level, top.relative(Direction.NORTH), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.SOUTH, false));
		set(level, top.relative(Direction.SOUTH), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.NORTH, false));
		set(level, top.relative(Direction.EAST), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.WEST, false));
		set(level, top.relative(Direction.WEST), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.EAST, false));

		// 6) A "szemek": két izzó ablak a torony felső részén, a bejárattal szemben (a vidéket figyeli)
		Direction look = door.getOpposite();
		Direction across = look.getClockWise();
		BlockPos eyes = base.relative(look, 2).above(height - 3);
		set(level, eyes.relative(across, 1), s(Blocks.SEA_LANTERN));
		set(level, eyes.relative(across, -1), s(Blocks.SEA_LANTERN));
		set(level, eyes, obsidian);

		// 7) Kint: láncok a párkányról, csontok és egy elhagyott fegyver
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.5F) {
				BlockPos chain = top.relative(dir, 3).below(2);
				set(level, chain, Compat.CHAIN);
				set(level, chain.below(), Compat.CHAIN);
				if (random.nextBoolean()) set(level, chain.below(2), Build.skull(false, random.nextInt(16)));
			}
		}
		if (random.nextFloat() < 0.6F) {
			chest(level, top.offset(-2, 0, -2), Direction.SOUTH, loot("shrine"), random, 0.5F);
		}
		Build.webs(level, base.offset(-1, 1, -1), base.offset(1, height - 1, 1), random, 0.03F);
		sign(level, base.relative(door, 4), door.get2DDataValue() * 4, "sign.herobrine_visszateres.guard.1", "sign.herobrine_visszateres.guard.2");
		return true;
	}
}
