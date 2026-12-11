package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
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
		// Kávája: kifelé nyitott, fordított lépcsős kőperem, a sarkokon falpillérek gyertyával
		Frame f = new Frame(level, c, Direction.SOUTH, random);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				if (!wall) continue;
				boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
				if (corner) {
					f.set(dx, 0, dz, s(Blocks.CHISELED_STONE_BRICKS));
					f.set(dx, 1, dz, s(Blocks.MOSSY_STONE_BRICK_WALL));
					if (random.nextFloat() < 0.6F) f.set(dx, 2, dz, Build.candles("white", 1 + random.nextInt(3), random.nextBoolean()));
				} else {
					L out = Math.abs(dx) == 2 ? (dx > 0 ? L.RIGHT : L.LEFT) : (dz > 0 ? L.FRONT : L.BACK);
					f.set(dx, 0, dz, f.stair(random.nextFloat() < 0.5F ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, Frame.opposite(out), true));
				}
			}
		}
		// Lépcsőfok körben a kút körül (a sarkok kimaradnak)
		for (int a = -2; a <= 2; a++) {
			f.set(a, 0, -3, Build.slab(Blocks.STONE_BRICK_SLAB, false));
			f.set(a, 0, 3, Build.slab(Blocks.STONE_BRICK_SLAB, false));
			f.set(-3, 0, a, Build.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false));
			f.set(3, 0, a, Build.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false));
		}
		// Két tartóoszlop, gerenda csigával, nyeregtető deszka oromfalakkal
		for (int x = -2; x <= 2; x += 4) {
			f.fill(x, 1, 0, x, 4, 0, f.log(Blocks.DARK_OAK_LOG, 'y'));
			f.set(x, 3, -1, f.stair(Blocks.DARK_OAK_STAIRS, L.FRONT, true));
			f.set(x, 3, 1, f.stair(Blocks.DARK_OAK_STAIRS, L.BACK, true));
		}
		f.fill(-2, 5, 0, 2, 5, 0, f.log(Blocks.STRIPPED_DARK_OAK_LOG, 'x'));
		f.gableRoof(-2, 2, -2, 2, 5, false, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, s(Blocks.DARK_OAK_PLANKS), 1);
		f.set(-2, 6, 0, s(Blocks.DARK_OAK_PLANKS));
		f.set(2, 6, 0, s(Blocks.DARK_OAK_PLANKS));
		f.set(0, 9, 0, Build.skull(false, random.nextInt(16)));
		// Hiányzó tetőcserepek
		for (int i = 0; i < 3; i++) {
			int x = random.nextInt(7) - 3, z = random.nextBoolean() ? -3 : 3;
			f.set(x, 5, z, s(Blocks.AIR));
		}
		// Lógó lélek-lámpások az oromfal alatt
		Build.hangingLantern(level, f.at(-2, 4, -1), 0, true);
		Build.hangingLantern(level, f.at(2, 4, 1), 0, true);
		// Lánc a gerendáról (a vödör rég eltűnt), az üst a peremen
		if (Compat.CHAIN != null) {
			f.set(0, 4, 0, Compat.CHAIN);
			f.set(0, 3, 0, Compat.CHAIN);
		}
		f.set(1, 1, 2, s(Blocks.CAULDRON));
		f.set(-1, 1, -2, Build.candles("black", 2, false));
		// Kis kőpad és korsók
		f.set(-3, 0, 1, f.stair(Blocks.STONE_BRICK_STAIRS, L.RIGHT, false));
		f.set(-3, 0, -1, s(Blocks.DECORATED_POT));
		if (random.nextBoolean()) f.set(3, 0, -2, s(Blocks.POTTED_DEAD_BUSH));
		sign(level, c.offset(3, 0, 3), 6, "sign.herobrine.well.1", "sign.herobrine.well.2");
		if (random.nextFloat() < 0.2F) {
			BlockPos spot = origin.offset(random.nextBoolean() ? 7 : -7, 0, random.nextBoolean() ? 7 : -7);
			BlockPos top = new BlockPos(spot.getX(), surface(level, spot.getX(), spot.getZ()), spot.getZ());
			if (level.isEmptyBlock(top) && Build.solid(level, top.below()) && Build.solid(level, top.below(3))) timeCapsule(level, top, random);
		}
		return true;
	}
}
