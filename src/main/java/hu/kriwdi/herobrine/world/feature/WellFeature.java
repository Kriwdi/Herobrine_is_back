package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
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
 * Herobrine kútja: egy régi, tetővel fedett kút, ami végtelennek tűnő, sötét aknába vezet.
 * Az akna alja síró obszidián: ami oda leesik, azt a kút elnyeli, és néha valami mást dob vissza helyette
 * (lásd {@link hu.kriwdi.herobrine.haunt.Wells}). Leugrani nem ajánlott.
 */
public class WellFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, c, 4, 2) || !level.getFluidState(c.below()).isEmpty()) {
			return false;
		}
		int bottom = Math.max(Compat.minY(level.getLevel()) + 6, c.getY() - 44);
		if (c.getY() - bottom < 20) return false;
		// Kövezett kör a kút körül
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				if (!Build.inCircle(dx, dz, 4)) continue;
				BlockPos pos = c.offset(dx, -1, dz);
				foundation(level, pos, s(Blocks.COBBLESTONE));
				set(level, pos, Build.mix(random, s(Blocks.COBBLESTONE), 3, s(Blocks.MOSSY_COBBLESTONE), 3, s(Blocks.GRAVEL), 1, s(Blocks.COARSE_DIRT), 1));
				clear(level, pos.above(), pos.above(6));
			}
		}
		// Az akna: 3x3 nyílás, körben fal, lefelé egyre sötétebb kő
		for (int y = c.getY(); y >= bottom; y--) {
			boolean deep = y < 0;
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					BlockPos pos = new BlockPos(c.getX() + dx, y, c.getZ() + dz);
					boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
					if (wall) {
						BlockState stone = deep ? Build.deepslateBricks(random) : Build.mix(random, s(Blocks.MOSSY_STONE_BRICKS), 3,
								s(Blocks.STONE_BRICKS), 3, s(Blocks.CRACKED_STONE_BRICKS), 2, s(Blocks.MOSSY_COBBLESTONE), 1);
						if (c.getY() - y > 25 && random.nextFloat() < 0.08F) stone = s(Blocks.CRYING_OBSIDIAN);
						set(level, pos, stone);
					} else {
						set(level, pos, y == bottom ? s(Blocks.CRYING_OBSIDIAN) : s(Blocks.AIR));
					}
				}
			}
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) set(level, new BlockPos(c.getX() + dx, bottom - 1, c.getZ() + dz), s(Blocks.OBSIDIAN));
		}
		// Fülkék lélek-lámpással és koponyával az akna alján (a 3x3-on kívül, hogy a tárgyak ne akadjanak meg rajtuk)
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos niche = new BlockPos(c.getX(), bottom + 2, c.getZ()).relative(dir, 2);
			set(level, niche, dir.getAxis() == Direction.Axis.X ? Build.lantern(true, false) : Build.skull(false, dir.getOpposite().get2DDataValue() * 4));
		}
		// Kávája: alacsony kőperem lépcsőkkel
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				if (!wall) continue;
				boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
				BlockPos pos = c.offset(dx, 0, dz);
				if (corner) {
					for (int h = 0; h < 4; h++) set(level, pos.above(h), h == 0 ? s(Blocks.MOSSY_STONE_BRICKS) : Build.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
				} else {
					Direction out = Math.abs(dx) == 2 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
					set(level, pos, Build.stair(Blocks.MOSSY_STONE_BRICK_STAIRS, out.getOpposite(), true));
				}
			}
		}
		// Piramis tető, alatta lógó lámpások a perem fölött
		for (int layer = 0; layer <= 2; layer++) {
			int r = 3 - layer;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					boolean rim = Math.abs(dx) == r || Math.abs(dz) == r;
					BlockPos pos = c.offset(dx, 4 + layer, dz);
					if (rim) {
						Direction in = Math.abs(dx) == r ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
						set(level, pos, Build.stair(Blocks.DARK_OAK_STAIRS, in, false));
					} else if (layer == 2) {
						set(level, pos, s(Blocks.DARK_OAK_PLANKS));
					}
				}
			}
		}
		set(level, c.above(7), Build.skull(false, random.nextInt(16)));
		for (int side = -1; side <= 1; side += 2) {
			for (int h = 4; h <= 4; h++) set(level, c.offset(side * 2, h, 0), s(Blocks.DARK_OAK_PLANKS));
			Build.hangingLantern(level, c.offset(side * 2, 3, 0), 0, true);
		}
		// Gerenda vödörrel (láncon lógó üst a tető alatt, a perem fölött)
		set(level, c.offset(0, 4, 2), Compat.CHAIN);
		set(level, c.offset(0, 3, 2), Compat.CHAIN);
		set(level, c.offset(0, 2, 2), s(Blocks.CAULDRON));
		sign(level, c.offset(3, 0, 3), 6, "sign.herobrine.well.1", "sign.herobrine.well.2");
		if (random.nextFloat() < 0.2F) {
			BlockPos spot = origin.offset(random.nextBoolean() ? 7 : -7, 0, random.nextBoolean() ? 7 : -7);
			BlockPos top = new BlockPos(spot.getX(), surface(level, spot.getX(), spot.getZ()), spot.getZ());
			if (level.isEmptyBlock(top) && Build.solid(level, top.below()) && Build.solid(level, top.below(3))) timeCapsule(level, top, random);
		}
		return true;
	}
}
