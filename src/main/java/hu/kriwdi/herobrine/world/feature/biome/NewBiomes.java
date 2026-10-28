package hu.kriwdi.herobrine.world.feature.biome;

import hu.kriwdi.herobrine.world.BiomeBlocks;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * A 4. kör új biomjainak talaj- és növényzet-featurei.
 * Overworld: fehér fák, Elhagyott mezők, Csend-mocsár. Nether: Áldozati mezők, Obszidián katedrálisvölgy, Lelkek erdeje.
 * End: Üres pusztaság, Leégett End-erdő.
 */
public final class NewBiomes {

	// ---------------- Közös segédek ----------------

	/** A chunk minden oszlopán végigmegy, és a legfelső szilárd felszínt adja vissza (overworld/End). */
	interface Column {
		void at(BlockPos floor, int dx, int dz);
	}

	static void columns(WorldGenLevel level, BlockPos origin, Column column) {
		int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = cx + dx, z = cz + dz;
				int y = HeroFeature.surfaceY(level, x, z) - 1;
				BlockPos floor = new BlockPos(x, y, z);
				while (floor.getY() > -60 && !Build.solid(level, floor)) floor = floor.below();
				column.at(floor, dx, dz);
			}
		}
	}

	/** A Nether minden "padlóján" (levegő alatti szilárd blokk) lefut, a mennyezet alatt is. */
	interface Floor {
		void at(BlockPos floor, BlockState state);
	}

	static void netherFloors(WorldGenLevel level, BlockPos origin, Floor floor) {
		int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				boolean air = false;
				for (int y = 122; y > 31; y--) {
					BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
					BlockState state = level.getBlockState(pos);
					if (state.isAir()) {
						air = true;
						continue;
					}
					if (air && state.isSolid()) floor.at(pos, state);
					air = false;
				}
			}
		}
	}

	/** Szabad padlóhely keresése a Netherben (levegő fölötte, szilárd alatta). */
	static BlockPos netherSpot(WorldGenLevel level, int x, int z, int clearance) {
		for (int y = 110; y > 32; y--) {
			BlockPos base = new BlockPos(x, y, z);
			if (!Build.solid(level, base.below()) || !level.getFluidState(base.below()).isEmpty()) continue;
			boolean free = true;
			for (int h = 0; h < clearance && free; h++) free = level.isEmptyBlock(base.above(h));
			if (free) return base;
		}
		return null;
	}

	static BlockPos surfaceSpot(WorldGenLevel level, int x, int z) {
		int y = HeroFeature.surfaceY(level, x, z);
		BlockPos base = new BlockPos(x, y, z);
		if (!level.isEmptyBlock(base) || !Build.solid(level, base.below()) || !level.getFluidState(base.below()).isEmpty()) return null;
		if (level.getBlockState(base.below()).is(BlockTags.LOGS) || level.getBlockState(base.below()).is(BlockTags.LEAVES)) return null;
		return base;
	}

	static void put(WorldGenLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, Block.UPDATE_CLIENTS);
	}

	static void putIfAir(WorldGenLevel level, BlockPos pos, BlockState state) {
		if (level.isEmptyBlock(pos)) put(level, pos, state);
	}

	static void blob(WorldGenLevel level, BlockPos center, int radius, BlockState state, RandomSource random, float fill) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius + 1; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy * 1.5 + dz * dz > radius * radius + 0.5) continue;
					if (random.nextFloat() > fill) continue;
					putIfAir(level, center.offset(dx, dy, dz), state);
				}
			}
		}
	}

	// ---------------- Overworld ----------------

	/** Fehér erdő: a saját fehér fák (a régi csontfák és nyírfák mellett). */
	public static void whiteTree(WorldGenLevel level, BlockPos base, RandomSource random) {
		int height = 7 + random.nextInt(5);
		for (int h = 0; h < height; h++) {
			if (!level.isEmptyBlock(base.above(h)) && !level.getBlockState(base.above(h)).canBeReplaced()) return;
		}
		BlockState log = Build.axis(BiomeBlocks.WHITE_LOG, Direction.Axis.Y);
		BlockState leaves = s(BiomeBlocks.WHITE_LEAVES).setValue(LeavesBlock.PERSISTENT, true);
		for (int h = 0; h < height; h++) put(level, base.above(h), log);
		BlockPos top = base.above(height);
		blob(level, top, 3, leaves, random, 0.72F);
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.45F) continue;
			BlockPos b = base.above(height - 3 - random.nextInt(2));
			int len = 2 + random.nextInt(2);
			for (int k = 0; k < len; k++) {
				b = b.relative(dir);
				if (k > 0 && random.nextBoolean()) b = b.above();
				put(level, b, Build.axis(BiomeBlocks.WHITE_LOG, dir.getAxis()));
			}
			blob(level, b.above(), 2, leaves, random, 0.65F);
		}
		// Néhány levél lehull a fa tövébe
		for (int i = 0; i < 4; i++) {
			BlockPos p = surfaceSpot(level, base.getX() + random.nextInt(7) - 3, base.getZ() + random.nextInt(7) - 3);
			if (p != null && random.nextBoolean()) put(level, p, Blocks.SNOW.defaultBlockState());
		}
	}

	/** Elhagyott mezők: kiszáradt sorok, elszáradt búza, rothadt széna, madárijesztők, kidőlt kerítések. */
	public static class AbandonedFields extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			boolean rows = random.nextFloat() < 0.6F;
			boolean alongX = random.nextBoolean();
			columns(level, origin, (floor, dx, dz) -> {
				BlockState state = level.getBlockState(floor);
				if (!state.is(Blocks.GRASS_BLOCK) && !state.is(Blocks.DIRT)) return;
				if (!level.getFluidState(floor.above()).isEmpty()) return;
				BlockPos above = floor.above();
				BlockState plant = level.getBlockState(above);
				if (!plant.isAir() && plant.canBeReplaced()) put(level, above, s(Blocks.AIR));
				int line = alongX ? dz : dx;
				if (rows && line % 3 != 2) {
					put(level, floor, random.nextFloat() < 0.3F ? s(Blocks.DIRT) : s(Blocks.COARSE_DIRT));
					if (random.nextFloat() < 0.55F) putIfAir(level, above, s(BiomeBlocks.WITHERED_WHEAT));
				} else {
					float r = random.nextFloat();
					if (r < 0.25F) put(level, floor, s(Blocks.COARSE_DIRT));
					else if (r < 0.32F) put(level, floor, s(Blocks.ROOTED_DIRT));
					if (level.isEmptyBlock(above)) {
						float g = random.nextFloat();
						if (g < 0.18F) put(level, above, s(Blocks.SHORT_GRASS));
						else if (g < 0.24F) put(level, above, s(BiomeBlocks.WITHERED_WHEAT));
						else if (g < 0.245F) put(level, above, s(Blocks.DEAD_BUSH));
					}
				}
			});
			if (random.nextFloat() < 0.12F) {
				BlockPos p = surfaceSpot(level, cx + 4 + random.nextInt(8), cz + 4 + random.nextInt(8));
				if (p != null) scarecrow(level, p, random);
			}
			if (random.nextFloat() < 0.18F) {
				BlockPos p = surfaceSpot(level, cx + 2 + random.nextInt(12), cz + 2 + random.nextInt(12));
				if (p != null) fence(level, p, random);
			}
			if (random.nextFloat() < 0.14F) {
				BlockPos p = surfaceSpot(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10));
				if (p != null) {
					put(level, p, s(BiomeBlocks.ROTTEN_HAY));
					if (random.nextBoolean()) putIfAir(level, p.above(), s(BiomeBlocks.ROTTEN_HAY));
					for (Direction d : Direction.Plane.HORIZONTAL) if (random.nextFloat() < 0.4F) putIfAir(level, p.relative(d), s(BiomeBlocks.ROTTEN_HAY));
				}
			}
			if (random.nextFloat() < 0.03F) {
				BlockPos p = surfaceSpot(level, cx + 5 + random.nextInt(6), cz + 5 + random.nextInt(6));
				if (p != null) shed(level, p, random);
			}
			return true;
		}

		private static void scarecrow(WorldGenLevel level, BlockPos p, RandomSource random) {
			put(level, p, s(Blocks.OAK_FENCE));
			put(level, p.above(), s(BiomeBlocks.ROTTEN_HAY));
			Direction face = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			put(level, p.above(2), Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, face));
			Direction side = face.getClockWise();
			putIfAir(level, p.above().relative(side), s(Blocks.OAK_FENCE));
			putIfAir(level, p.above().relative(side.getOpposite()), s(Blocks.OAK_FENCE));
			if (random.nextFloat() < 0.4F) putIfAir(level, p.above(3), s(Blocks.COBWEB));
		}

		private static void fence(WorldGenLevel level, BlockPos p, RandomSource random) {
			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			int len = 3 + random.nextInt(5);
			BlockPos at = p;
			for (int i = 0; i < len; i++) {
				BlockPos spot = surfaceSpot(level, at.getX(), at.getZ());
				if (spot != null && random.nextFloat() < 0.75F) put(level, spot, s(random.nextFloat() < 0.3F ? Blocks.SPRUCE_FENCE : Blocks.OAK_FENCE));
				at = at.relative(dir);
			}
		}

		private static void shed(WorldGenLevel level, BlockPos p, RandomSource random) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
					put(level, p.offset(dx, -1, dz), Build.cobble(random));
					if (!wall) continue;
					int h = 1 + random.nextInt(3);
					for (int y = 0; y < h; y++) {
						if (dx == 0 && dz == 2 && y < 2) continue;
						put(level, p.offset(dx, y, dz), random.nextFloat() < 0.6F ? s(Blocks.OAK_PLANKS) : s(Blocks.MOSSY_COBBLESTONE));
					}
				}
			}
			put(level, p.offset(1, 0, -1), s(BiomeBlocks.ROTTEN_HAY));
			put(level, p.offset(-1, 0, -1), Blocks.CHEST.defaultBlockState());
			net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, random, p.offset(-1, 0, -1), loot("village"));
		}
	}

	/** Csend-mocsár: néma iszap, csend-moha, halott nád, levél nélküli fák. */
	public static class SilenceSwamp extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			columns(level, origin, (floor, dx, dz) -> {
				BlockState state = level.getBlockState(floor);
				boolean wet = !level.getFluidState(floor.above()).isEmpty();
				// A mocsár "fáinak" leveleit eltüntetjük
				for (int y = floor.getY() + 1; y < floor.getY() + 14; y++) {
					BlockPos p = new BlockPos(floor.getX(), y, floor.getZ());
					BlockState b = level.getBlockState(p);
					if (b.is(BlockTags.LEAVES) || b.is(Blocks.VINE)) put(level, p, s(Blocks.AIR));
				}
				if (!(state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.CLAY) || state.is(Blocks.MUD) || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL))) return;
				float r = random.nextFloat();
				put(level, floor, r < 0.45F ? s(BiomeBlocks.SILENT_MUD) : r < 0.75F ? s(Blocks.MUD) : r < 0.9F ? s(Blocks.PACKED_MUD) : s(Blocks.COARSE_DIRT));
				BlockPos above = floor.above();
				if (wet) {
					if (random.nextFloat() < 0.05F && level.getBlockState(above.above()).isAir()) put(level, above, s(Blocks.WATER));
					return;
				}
				BlockState plant = level.getBlockState(above);
				if (!plant.isAir() && plant.canBeReplaced()) put(level, above, s(Blocks.AIR));
				if (!level.isEmptyBlock(above)) return;
				boolean shore = false;
				for (Direction d : Direction.Plane.HORIZONTAL) shore |= !level.getFluidState(above.relative(d)).isEmpty() || !level.getFluidState(floor.relative(d)).isEmpty();
				float g = random.nextFloat();
				if (shore && g < 0.45F) put(level, above, s(BiomeBlocks.DEAD_REEDS));
				else if (g < 0.22F) put(level, above, s(BiomeBlocks.HUSH_MOSS));
				else if (g < 0.26F) put(level, above, s(BiomeBlocks.DEAD_REEDS));
			});
			int trees = random.nextInt(3);
			for (int i = 0; i < trees; i++) {
				BlockPos p = surfaceSpot(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10));
				if (p != null) deadTree(level, p, random);
			}
			return true;
		}

		private static void deadTree(WorldGenLevel level, BlockPos base, RandomSource random) {
			int height = 4 + random.nextInt(5);
			Block wood = random.nextBoolean() ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_LOG;
			for (int h = 0; h < height; h++) {
				if (!level.isEmptyBlock(base.above(h))) return;
			}
			for (int h = 0; h < height; h++) put(level, base.above(h), Build.axis(wood, Direction.Axis.Y));
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.5F) continue;
				BlockPos b = base.above(height - 1 - random.nextInt(2)).relative(dir);
				putIfAir(level, b, Build.axis(wood, dir.getAxis()));
				if (random.nextFloat() < 0.4F) putIfAir(level, b.below(), s(Blocks.COBWEB));
				if (random.nextFloat() < 0.25F) putIfAir(level, b.relative(dir), s(Blocks.HANGING_ROOTS));
			}
		}
	}

	// ---------------- Nether ----------------

	/** Áldozati mezők: vértalaj, karók koponyákkal, csontkupacok, áldozati körök. */
	public static class SacrificialFields extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			netherFloors(level, origin, (pos, state) -> {
				if (!(state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.GRAVEL))) return;
				float r = random.nextFloat();
				put(level, pos, r < 0.55F ? s(BiomeBlocks.BLOOD_SOIL) : r < 0.8F ? s(Blocks.NETHERRACK) : r < 0.92F ? s(Blocks.NETHER_WART_BLOCK) : s(Blocks.SOUL_SOIL));
				if (level.isEmptyBlock(pos.above()) && random.nextFloat() < 0.012F) put(level, pos.above(), s(Blocks.BONE_BLOCK));
			});
			int stakes = random.nextInt(3);
			for (int i = 0; i < stakes; i++) {
				BlockPos p = netherSpot(level, cx + 2 + random.nextInt(12), cz + 2 + random.nextInt(12), 5);
				if (p == null) continue;
				int h = 2 + random.nextInt(3);
				for (int k = 0; k < h; k++) put(level, p.above(k), s(Blocks.NETHER_BRICK_FENCE));
				put(level, p.above(h), Build.skull(random.nextFloat() < 0.3F, random.nextInt(16)));
				if (random.nextBoolean()) putIfAir(level, p.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)), s(Blocks.SOUL_FIRE));
			}
			if (random.nextFloat() < 0.08F) {
				BlockPos c = netherSpot(level, cx + 8, cz + 8, 3);
				if (c != null) circle(level, c, random);
			}
			return true;
		}

		private static void circle(WorldGenLevel level, BlockPos c, RandomSource random) {
			for (int dx = -4; dx <= 4; dx++) {
				for (int dz = -4; dz <= 4; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					BlockPos p = c.offset(dx, -1, dz);
					if (d <= 4.4) put(level, p, d > 3.4 ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(BiomeBlocks.BLOOD_SOIL));
					if (d > 3.4 && d <= 4.4 && (dx == 0 || dz == 0)) {
						put(level, p.above(), s(Blocks.POLISHED_BLACKSTONE_WALL));
						put(level, p.above(2), Build.candles("red", 1 + random.nextInt(3), true));
					}
				}
			}
			put(level, c.below(), s(BiomeBlocks.CHISELED_OBSIDIAN));
			put(level, c, s(Blocks.SOUL_CAMPFIRE));
		}
	}

	/** Obszidián katedrálisvölgy: magas, csúcsíves obszidián tornyok síró ablakokkal. */
	public static class CathedralValley extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			netherFloors(level, origin, (pos, state) -> {
				if (!(state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.GRAVEL) || state.is(Blocks.MAGMA_BLOCK))) return;
				float r = random.nextFloat();
				put(level, pos, r < 0.35F ? s(Blocks.BLACKSTONE) : r < 0.6F ? s(Blocks.POLISHED_BLACKSTONE) : r < 0.75F ? s(Blocks.OBSIDIAN) : r < 0.8F ? s(BiomeBlocks.POLISHED_OBSIDIAN) : s(Blocks.BASALT));
			});
			if (random.nextFloat() < 0.45F) {
				BlockPos p = netherSpot(level, cx + 5 + random.nextInt(6), cz + 5 + random.nextInt(6), 8);
				if (p != null) spire(level, p, random);
			}
			return true;
		}

		private static void spire(WorldGenLevel level, BlockPos base, RandomSource random) {
			int height = 12 + random.nextInt(14);
			int radius = 2 + random.nextInt(2);
			for (int y = -2; y < height; y++) {
				int r = y < height * 0.55 ? radius : y < height * 0.8 ? Math.max(1, radius - 1) : 0;
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						if (Math.abs(dx) + Math.abs(dz) > r + 1) continue;
						BlockPos p = base.offset(dx, y, dz);
						if (!level.isEmptyBlock(p) && y >= 0 && !level.getBlockState(p).is(Blocks.LAVA)) continue;
						boolean edge = Math.abs(dx) == r || Math.abs(dz) == r;
						BlockState st;
						if (y % 6 == 5) st = s(BiomeBlocks.CHISELED_OBSIDIAN);
						else if (edge && y % 6 >= 2 && y % 6 <= 3 && (dx == 0 || dz == 0)) st = s(Blocks.CRYING_OBSIDIAN);
						else st = random.nextFloat() < 0.6F ? s(BiomeBlocks.OBSIDIAN_BRICKS) : s(Blocks.OBSIDIAN);
						put(level, p, st);
					}
				}
			}
			put(level, base.above(height), s(BiomeBlocks.POLISHED_OBSIDIAN));
			put(level, base.above(height + 1), s(Blocks.SOUL_LANTERN));
			// Kis "támpillérek" a tövénél
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.4F) continue;
				BlockPos b = base.relative(d, radius + 1);
				for (int y = 0; y < 3 + random.nextInt(3); y++) putIfAir(level, b.above(y), s(BiomeBlocks.OBSIDIAN_BRICKS));
			}
		}
	}

	/** Lelkek erdeje: lélekfák kékesen derengő lombbal, lélekhajtások, lélektüzek. */
	public static class SoulForest extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			netherFloors(level, origin, (pos, state) -> {
				if (!(state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.GRAVEL))) return;
				put(level, pos, random.nextFloat() < 0.7F ? s(Blocks.SOUL_SOIL) : s(Blocks.SOUL_SAND));
				if (!level.isEmptyBlock(pos.above())) return;
				float g = random.nextFloat();
				if (g < 0.18F) put(level, pos.above(), s(BiomeBlocks.SOUL_SPROUTS));
				else if (g < 0.185F) put(level, pos.above(), s(Blocks.SOUL_FIRE));
			});
			int trees = 1 + random.nextInt(3);
			for (int i = 0; i < trees; i++) {
				BlockPos p = netherSpot(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10), 10);
				if (p != null) soulTree(level, p, random);
			}
			return true;
		}

		private static void soulTree(WorldGenLevel level, BlockPos base, RandomSource random) {
			int height = 5 + random.nextInt(5);
			for (int h = 0; h < height; h++) put(level, base.above(h), Build.axis(BiomeBlocks.SOUL_LOG, Direction.Axis.Y));
			BlockPos top = base.above(height);
			blob(level, top, 2 + random.nextInt(2), s(BiomeBlocks.SOUL_LEAVES), random, 0.8F);
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.5F) continue;
				BlockPos b = base.above(height - 2).relative(d);
				put(level, b, Build.axis(BiomeBlocks.SOUL_LOG, d.getAxis()));
				blob(level, b.relative(d).above(), 1, s(BiomeBlocks.SOUL_LEAVES), random, 0.9F);
				if (random.nextFloat() < 0.35F && level.isEmptyBlock(b.below())) put(level, b.below(), Build.lantern(true, true));
			}
		}
	}

	// ---------------- End ----------------

	/** Üres pusztaság: sima, néma End-kő, void-üveg szilánkok és foltok, semmi növényzet. */
	public static class EmptyWasteland extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			boolean[] any = {false};
			columns(level, origin, (floor, dx, dz) -> {
				BlockState state = level.getBlockState(floor);
				if (state.is(Blocks.CHORUS_PLANT) || state.is(Blocks.CHORUS_FLOWER)) return;
				if (!state.is(Blocks.END_STONE)) return;
				any[0] = true;
				float r = random.nextFloat();
				if (r < 0.06F) put(level, floor, s(BiomeBlocks.VOID_GLASS));
				else if (r < 0.2F) put(level, floor, s(BiomeBlocks.END_ASH));
			});
			if (!any[0]) return false;
			// Korusz nem marad
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int top = HeroFeature.surfaceY(level, cx + dx, cz + dz);
					for (int y = top; y > top - 24; y--) {
						BlockPos p = new BlockPos(cx + dx, y, cz + dz);
						BlockState b = level.getBlockState(p);
						if (b.is(Blocks.CHORUS_PLANT) || b.is(Blocks.CHORUS_FLOWER)) put(level, p, s(Blocks.AIR));
					}
				}
			}
			if (random.nextFloat() < 0.3F) {
				BlockPos p = surfaceSpot(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10));
				if (p != null) shard(level, p, random);
			}
			return true;
		}

		private static void shard(WorldGenLevel level, BlockPos p, RandomSource random) {
			int h = 3 + random.nextInt(6);
			int lx = random.nextInt(3) - 1, lz = random.nextInt(3) - 1;
			for (int y = 0; y < h; y++) {
				BlockPos at = p.offset(lx * y / 3, y, lz * y / 3);
				put(level, at, s(BiomeBlocks.VOID_GLASS));
				if (y < h / 2) putIfAir(level, at.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)), s(BiomeBlocks.VOID_GLASS));
			}
		}
	}

	/** Leégett End-erdő: szenes korusz-fák, hamu, parázsló End-kő. */
	public static class BurntEndForest extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			boolean[] any = {false};
			columns(level, origin, (floor, dx, dz) -> {
				if (!level.getBlockState(floor).is(Blocks.END_STONE)) return;
				any[0] = true;
				float r = random.nextFloat();
				put(level, floor, r < 0.5F ? s(BiomeBlocks.END_ASH) : r < 0.58F ? s(BiomeBlocks.EMBER_END_STONE) : s(Blocks.END_STONE));
			});
			if (!any[0]) return false;
			// A korusz elszenesedik
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int top = HeroFeature.surfaceY(level, cx + dx, cz + dz);
					for (int y = top; y > top - 24; y--) {
						BlockPos p = new BlockPos(cx + dx, y, cz + dz);
						BlockState b = level.getBlockState(p);
						if (b.is(Blocks.CHORUS_PLANT)) put(level, p, Build.axis(BiomeBlocks.CHARRED_CHORUS, Direction.Axis.Y));
						else if (b.is(Blocks.CHORUS_FLOWER)) put(level, p, s(Blocks.AIR));
					}
				}
			}
			int trees = 1 + random.nextInt(2);
			for (int i = 0; i < trees; i++) {
				BlockPos p = surfaceSpot(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10));
				if (p != null) charredTree(level, p, random, 0);
			}
			return true;
		}

		private static void charredTree(WorldGenLevel level, BlockPos base, RandomSource random, int depth) {
			int height = 3 + random.nextInt(4) - depth;
			BlockPos at = base;
			for (int h = 0; h < height; h++) {
				if (!level.isEmptyBlock(at)) return;
				put(level, at, Build.axis(BiomeBlocks.CHARRED_CHORUS, Direction.Axis.Y));
				at = at.above();
			}
			if (depth >= 2) return;
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.55F) continue;
				BlockPos b = at.below().relative(d);
				if (!level.isEmptyBlock(b)) continue;
				put(level, b, Build.axis(BiomeBlocks.CHARRED_CHORUS, d.getAxis()));
				charredTree(level, b.above(), random, depth + 1);
			}
		}
	}

	private NewBiomes() {
	}
}
