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
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Herobrine-falu: a hívők elhagyott települése. Középen kövezett tér egy tetővel fedett, aranyozott kúttal,
 * benne örök tűz. Körülötte nyeregtetős házak (ágy, asztal, könyvespolc, sötét ablakok), egy kultusz-csarnok
 * padsorokkal, oltárral és fehéren izzó szemekkel, egy akasztófa és egy faragott tökföld. A hívek még itt vannak.
 */
public class VillageFeature extends HeroFeature {

	/** Elforgatott helyi koordináták: a = jobbra, b = előre (az ajtó felé), h = fel. */
	private record Frame(BlockPos base, Direction forward) {
		Direction right() {
			return forward.getClockWise();
		}

		BlockPos at(int a, int b, int h) {
			return base.relative(right(), a).relative(forward, b).above(h);
		}
	}

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, center, 13, 4)) {
			return false;
		}
		plaza(level, center, random);
		well(level, center, random);

		Direction[] dirs = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
		int hall = random.nextInt(4);
		int chests = 0;
		for (int i = 0; i < 4; i++) {
			Direction out = dirs[i];
			path(level, center, out, i == hall ? 5 : 7, random);
			if (i == hall) {
				cultHall(level, new Frame(ground(level, center.relative(out, 10)), out.getOpposite()), random);
			} else if (random.nextFloat() < 0.85F) {
				int shift = random.nextInt(5) - 2;
				Frame frame = new Frame(ground(level, center.relative(out, 11).relative(out.getClockWise(), shift)), out.getOpposite());
				boolean chest = chests < 2 && random.nextFloat() < 0.65F;
				if (cottage(level, frame, random, chest) && chest) chests++;
			}
		}
		Direction corner = dirs[(hall + 1) % 4];
		gallows(level, ground(level, center.relative(corner, 6).relative(corner.getClockWise(), 6)), corner, random);
		pumpkins(level, ground(level, center.relative(corner.getOpposite(), 6).relative(corner.getCounterClockWise(), 6)), random);
		lampPosts(level, center, random);
		cultists(level, center, 3 + random.nextInt(3), 8, random);
		sign(level, center.offset(4, 0, 4), 6, "sign.herobrine_visszateres.village.1", "sign.herobrine_visszateres.village.2");
		return true;
	}

	private BlockPos ground(WorldGenLevel level, BlockPos pos) {
		return new BlockPos(pos.getX(), surface(level, pos.getX(), pos.getZ()), pos.getZ());
	}

	// ---------------- Tér és kút ----------------

	private void plaza(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int dx = -5; dx <= 5; dx++) {
			for (int dz = -5; dz <= 5; dz++) {
				if (!Build.inCircle(dx, dz, 5)) continue;
				BlockPos pos = center.offset(dx, -1, dz);
				foundation(level, pos, s(Blocks.COBBLESTONE));
				set(level, pos, Build.mix(random, s(Blocks.POLISHED_BLACKSTONE_BRICKS), 3, s(Blocks.COBBLESTONE), 3,
						s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS), 1, s(Blocks.MOSSY_COBBLESTONE), 1, s(Blocks.GRAVEL), 1));
				clear(level, pos.above(), pos.above(6));
			}
		}
	}

	private void well(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos pos = center.offset(dx, -1, dz);
				boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
				for (int d = 1; d <= 4; d++) set(level, pos.below(d), rim ? s(Blocks.STONE_BRICKS) : s(Blocks.WATER));
				set(level, pos.below(5), s(Blocks.SOUL_SAND));
				if (rim) {
					set(level, pos, Build.stoneBricks(random));
					set(level, pos.above(), corner ? s(Blocks.GOLD_BLOCK)
							: Build.stair(Blocks.STONE_BRICK_STAIRS, Math.abs(dx) == 2 ? (dx > 0 ? Direction.WEST : Direction.EAST)
							: (dz > 0 ? Direction.NORTH : Direction.SOUTH), true));
				} else {
					set(level, pos, s(Blocks.WATER));
				}
			}
		}
		// Középen netherrack oszlop örök tűzzel
		for (int d = 0; d <= 5; d++) set(level, center.below(d), s(Blocks.NETHERRACK));
		fire(level, center.above());
		// Sarokoszlopok és piramis tető
		for (int sx = -2; sx <= 2; sx += 4) {
			for (int sz = -2; sz <= 2; sz += 4) {
				set(level, center.offset(sx, 1, sz), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
				set(level, center.offset(sx, 2, sz), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
				set(level, center.offset(sx, 3, sz), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
			}
		}
		for (int layer = 0; layer <= 2; layer++) {
			int r = 3 - layer;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					boolean rim = Math.abs(dx) == r || Math.abs(dz) == r;
					BlockPos pos = center.offset(dx, 4 + layer, dz);
					if (rim) {
						Direction in = Math.abs(dx) == r ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
						if (random.nextFloat() < 0.9F) set(level, pos, Build.stair(Blocks.DARK_OAK_STAIRS, in, false));
					} else if (layer == 2) {
						set(level, pos, s(Blocks.DARK_OAK_PLANKS));
					}
				}
			}
		}
		set(level, center.above(7), s(Blocks.DARK_OAK_FENCE));
		set(level, center.above(8), Build.skull(false, random.nextInt(16)));
	}

	private void path(WorldGenLevel level, BlockPos center, Direction dir, int length, RandomSource random) {
		for (int i = 5; i <= length; i++) {
			for (int w = -1; w <= 1; w++) {
				if (w != 0 && random.nextFloat() < 0.4F) continue;
				BlockPos column = center.relative(dir, i).relative(dir.getClockWise(), w);
				BlockPos ground = ground(level, column).below();
				if (!level.getFluidState(ground).isEmpty()) continue;
				set(level, ground, Build.mix(random, s(Blocks.GRAVEL), 4, s(Blocks.COARSE_DIRT), 2, s(Blocks.COBBLESTONE), 1));
			}
		}
	}

	// ---------------- Házak ----------------

	/** Nyeregtetős ház 5x7 alapon, az ajtó a tér felé néz. */
	private boolean cottage(WorldGenLevel level, Frame f, RandomSource random, boolean withChest) {
		if (!level.getFluidState(f.base().below()).isEmpty()) return false;
		BlockState log = Build.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y);
		boolean spruce = random.nextBoolean();
		BlockState planks = spruce ? s(Blocks.SPRUCE_PLANKS) : s(Blocks.DARK_OAK_PLANKS);
		int wall = 3;
		for (int a = -2; a <= 2; a++) {
			for (int b = -3; b <= 3; b++) {
				BlockPos floor = f.at(a, b, -1);
				foundation(level, floor, Build.cobble(random));
				set(level, floor, (Math.abs(a) == 2 || Math.abs(b) == 3) ? Build.cobble(random) : planks);
				clear(level, f.at(a, b, 0), f.at(a, b, wall + 4));
				boolean edgeA = Math.abs(a) == 2, edgeB = Math.abs(b) == 3;
				if (!edgeA && !edgeB) continue;
				for (int h = 0; h < wall; h++) {
					BlockPos pos = f.at(a, b, h);
					if (edgeA && edgeB) {
						set(level, pos, log);
					} else if (h == 1 && ((edgeA && b == 0) || (edgeB && a == 0 && b < 0))) {
						set(level, pos, s(Blocks.TINTED_GLASS));
					} else if (h > 0 && random.nextFloat() < 0.08F) {
						set(level, pos, s(Blocks.AIR)); // repedések, lyukak
					} else {
						set(level, pos, h == 0 ? Build.cobble(random) : planks);
					}
				}
			}
		}
		// Gerendák a falak tetején
		for (int b = -3; b <= 3; b++) {
			set(level, f.at(-2, b, wall), Build.axis(Blocks.DARK_OAK_LOG, f.forward().getAxis()));
			set(level, f.at(2, b, wall), Build.axis(Blocks.DARK_OAK_LOG, f.forward().getAxis()));
		}
		// Nyeregtető (gerinc előre-hátra), a végeken oromfal
		Direction right = f.right();
		for (int k = 0; k <= 3; k++) {
			for (int b = -4; b <= 4; b++) {
				int h = wall + k;
				if (k < 3) {
					if (random.nextFloat() < 0.93F) {
						set(level, f.at(-3 + k, b, h), Build.stair(spruce ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS, right, false));
						set(level, f.at(3 - k, b, h), Build.stair(spruce ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS, right.getOpposite(), false));
					}
					if (Math.abs(b) == 3 && k > 0) {
						for (int a = -2 + k; a <= 2 - k; a++) set(level, f.at(a, b, h), planks);
					}
				} else {
					set(level, f.at(0, b, h), Build.slab(spruce ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB, false));
				}
			}
		}
		// Ajtó (néha nyitva)
		BlockPos doorPos = f.at(0, 3, 0);
		BlockState door = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, f.forward().getOpposite())
				.setValue(DoorBlock.OPEN, random.nextFloat() < 0.4F);
		set(level, doorPos, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		set(level, doorPos.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		set(level, f.at(0, 4, -1), Build.mix(random, s(Blocks.COBBLESTONE), 1, s(Blocks.MOSSY_COBBLESTONE), 1));
		// Berendezés
		Build.bed(level, f.at(-1, -2, 0), f.forward().getOpposite(), random.nextBoolean() ? "black" : "gray");
		set(level, f.at(1, -2, 0), s(Blocks.BOOKSHELF));
		set(level, f.at(1, -2, 1), random.nextBoolean() ? Build.candles("black", 1 + random.nextInt(3), false) : s(Blocks.FLOWER_POT));
		set(level, f.at(1, 0, 0), s(Blocks.DARK_OAK_FENCE));
		set(level, f.at(1, 0, 1), s(Blocks.DARK_OAK_PRESSURE_PLATE));
		if (random.nextBoolean()) set(level, f.at(1, 1, 0), Build.stair(Blocks.DARK_OAK_STAIRS, right, false));
		Build.hangingLantern(level, f.at(0, 0, wall), 0, random.nextBoolean());
		if (random.nextFloat() < 0.6F) set(level, f.at(-1, 1, 0), Build.skull(false, random.nextInt(16)));
		Build.webs(level, f.at(-1, -2, 2), f.at(1, 2, 2), random, 0.12F);
		if (withChest) {
			chest(level, f.at(-1, 1, 0).relative(f.forward(), 1), right, loot("village"), random, 0.8F);
		}
		return true;
	}

	/** Kultusz-csarnok 7x11 alapon: padsorok, piros szőnyeg, oltár és két izzó szem a hátsó falon. */
	private void cultHall(WorldGenLevel level, Frame f, RandomSource random) {
		int wall = 5;
		Direction right = f.right();
		for (int a = -3; a <= 3; a++) {
			for (int b = -5; b <= 5; b++) {
				BlockPos floor = f.at(a, b, -1);
				foundation(level, floor, s(Blocks.BLACKSTONE));
				set(level, floor, Build.mix(random, s(Blocks.POLISHED_BLACKSTONE_BRICKS), 4, s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS), 1));
				clear(level, f.at(a, b, 0), f.at(a, b, wall + 5));
				boolean edgeA = Math.abs(a) == 3, edgeB = Math.abs(b) == 5;
				if (!edgeA && !edgeB) continue;
				for (int h = 0; h < wall; h++) {
					BlockPos pos = f.at(a, b, h);
					if (edgeA && edgeB) {
						set(level, pos, Build.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
					} else if (edgeA && (h == 2 || h == 3) && Math.floorMod(b, 3) == 0) {
						set(level, pos, s(Blocks.TINTED_GLASS));
					} else {
						set(level, pos, h == 0 || h == wall - 1 ? s(Blocks.POLISHED_BLACKSTONE) : Build.blackstoneBricks(random));
					}
				}
			}
		}
		// Magas nyeregtető
		for (int k = 0; k <= 4; k++) {
			for (int b = -6; b <= 6; b++) {
				int h = wall + k;
				if (k < 4) {
					set(level, f.at(-4 + k, b, h), Build.stair(Blocks.DEEPSLATE_TILE_STAIRS, right, false));
					set(level, f.at(4 - k, b, h), Build.stair(Blocks.DEEPSLATE_TILE_STAIRS, right.getOpposite(), false));
					if (Math.abs(b) == 5 && k > 0) {
						for (int a = -3 + k; a <= 3 - k; a++) set(level, f.at(a, b, h), Build.blackstoneBricks(random));
					}
				} else {
					set(level, f.at(0, b, h), s(Blocks.DEEPSLATE_TILES));
				}
			}
		}
		// Kapu, fölötte koponya
		clear(level, f.at(0, 5, 0), f.at(0, 5, 2));
		set(level, f.at(0, 5, 3), s(Blocks.CHISELED_POLISHED_BLACKSTONE));
		set(level, f.at(0, 6, 3), Build.wallSkull(true, f.forward()));
		for (int side = -1; side <= 1; side += 2) {
			set(level, f.at(side * 2, 6, 0), s(Blocks.POLISHED_BLACKSTONE_WALL));
			set(level, f.at(side * 2, 6, 1), Build.lantern(true, false));
		}
		// Szőnyeg és padsorok (az oltár felé néznek)
		for (int b = -2; b <= 4; b++) set(level, f.at(0, b, 0), Build.id("red_carpet"));
		for (int b = 0; b <= 4; b += 2) {
			for (int a = 1; a <= 2; a++) {
				set(level, f.at(a, b, 0), Build.stair(Blocks.DARK_OAK_STAIRS, f.forward(), false));
				set(level, f.at(-a, b, 0), Build.stair(Blocks.DARK_OAK_STAIRS, f.forward(), false));
			}
		}
		// Oltár
		for (int a = -1; a <= 1; a++) {
			set(level, f.at(a, -4, 0), a == 0 ? s(Blocks.GOLD_BLOCK) : Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, f.forward(), false));
		}
		set(level, f.at(0, -4, 1), Build.campfire(true, true));
		set(level, f.at(-2, -4, 0), Build.candles("black", 3, true));
		set(level, f.at(2, -4, 0), Build.candles("red", 3, true));
		// Izzó szemek a hátsó falon, zászlók
		set(level, f.at(-1, -5, 3), s(Blocks.SEA_LANTERN));
		set(level, f.at(1, -5, 3), s(Blocks.SEA_LANTERN));
		set(level, f.at(-2, -4, 3), Build.wallBanner("black", f.forward()));
		set(level, f.at(2, -4, 3), Build.wallBanner("black", f.forward()));
		set(level, f.at(-3, 0, 3).relative(right), Build.wallBanner("red", right));
		set(level, f.at(3, 0, 3).relative(right.getOpposite()), Build.wallBanner("red", right.getOpposite()));
		Build.hangingLantern(level, f.at(0, 1, wall + 2), 2, true);
		Build.hangingLantern(level, f.at(0, -2, wall + 2), 2, true);
		chest(level, f.at(-2, -4, 0).relative(f.forward().getOpposite()).relative(right, 0), f.forward(), loot("village"), random, 1.0F);
		spawn(level, ModEntities.CULTIST, f.at(1, -2, 0), random);
		if (random.nextBoolean()) spawn(level, ModEntities.CULTIST, f.at(-1, 2, 0), random);
	}

	// ---------------- Díszletek ----------------

	private void gallows(WorldGenLevel level, BlockPos base, Direction dir, RandomSource random) {
		if (!level.getFluidState(base.below()).isEmpty()) return;
		Direction side = dir.getClockWise();
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				set(level, base.relative(side, a).relative(dir, b).below(), s(Blocks.DARK_OAK_PLANKS));
			}
		}
		for (int sign = -1; sign <= 1; sign += 2) {
			BlockPos post = base.relative(side, sign * 2);
			set(level, post.below(), s(Blocks.COBBLESTONE));
			for (int h = 0; h < 5; h++) set(level, post.above(h), Build.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
		}
		for (int a = -1; a <= 1; a++) set(level, base.relative(side, a).above(4), Build.axis(Blocks.DARK_OAK_LOG, side.getAxis()));
		set(level, base.above(3), Compat.CHAIN);
		set(level, base.above(2), Build.skull(false, random.nextInt(16)));
		set(level, base.relative(dir, 2).below(), s(Blocks.DARK_OAK_PLANKS));
		set(level, base.relative(dir, 2), Build.stair(Blocks.DARK_OAK_STAIRS, dir.getOpposite(), false));
	}

	private void pumpkins(WorldGenLevel level, BlockPos base, RandomSource random) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos pos = new BlockPos(base.getX() + dx, surface(level, base.getX() + dx, base.getZ() + dz), base.getZ() + dz);
				if (!level.getFluidState(pos.below()).isEmpty() || !level.isEmptyBlock(pos)) continue;
				boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				if (edge) {
					set(level, pos, s(Blocks.DARK_OAK_FENCE));
					if (Math.abs(dx) == 2 && Math.abs(dz) == 2) set(level, pos.above(), Build.facing(Blocks.JACK_O_LANTERN,
							Direction.Plane.HORIZONTAL.getRandomDirection(random)));
				} else {
					set(level, pos.below(), s(Blocks.COARSE_DIRT));
					float roll = random.nextFloat();
					if (roll < 0.45F) {
						set(level, pos, Build.facing(Blocks.CARVED_PUMPKIN, Direction.Plane.HORIZONTAL.getRandomDirection(random)));
					} else if (roll < 0.6F) {
						set(level, pos, s(Blocks.PUMPKIN));
					} else if (roll < 0.75F) {
						set(level, pos, s(Blocks.DEAD_BUSH));
					}
				}
			}
		}
	}

	private void lampPosts(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int i = 0; i < 5; i++) {
			int x = center.getX() + random.nextInt(19) - 9;
			int z = center.getZ() + random.nextInt(19) - 9;
			if (Math.abs(x - center.getX()) <= 5 && Math.abs(z - center.getZ()) <= 5) continue;
			BlockPos post = new BlockPos(x, surface(level, x, z), z);
			if (!level.isEmptyBlock(post) || !level.getFluidState(post.below()).isEmpty()) continue;
			set(level, post, s(Blocks.DARK_OAK_FENCE));
			set(level, post.above(), s(Blocks.DARK_OAK_FENCE));
			set(level, post.above(2), s(Blocks.DARK_OAK_FENCE));
			if (random.nextBoolean()) {
				redstoneTorch(level, post.above(3));
			} else {
				set(level, post.above(3), Build.lantern(true, false));
			}
		}
	}
}
