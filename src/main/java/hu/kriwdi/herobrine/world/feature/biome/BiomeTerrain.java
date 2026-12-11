package hu.kriwdi.herobrine.world.feature.biome;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/** A biomok talaj- és növényzet-featurei (chunkonként, a chunk saját oszlopain dolgoznak). */
public final class BiomeTerrain {

	/**
	 * Fehér erdő talaja. Egységes anyag: fehér betonpor (a "néma föld", lásd WhiteForest), rajta összefüggő
	 * kalcitfoltok és hófúvások – nincs blokkonkénti tarkaság. A biom szélén oszloponként mért "fehérség" alapján
	 * fokozatosan, zajjal szaggatott határral olvad bele a szomszéd biomba (nem chunk-szélességű kockákban).
	 */
	public static class WhiteGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					int top = surface(level, x, z);
					double t = whiteness(level, x, top, z);
					if (t <= EDGE) continue;
					int ground = top;
					for (int y = top + 2; y > top - 30; y--) {
						BlockPos pos = new BlockPos(x, y, z);
						BlockState state = level.getBlockState(pos);
						if (state.is(hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LEAVES)) continue;
						if ((state.is(BlockTags.LEAVES) || state.is(Blocks.VINE)) && t > 0.7) {
							set(level, pos, s(Blocks.AIR));
							continue;
						}
						if (Build.solid(level, pos) && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES)) {
							ground = y;
							break;
						}
					}
					whiteColumn(level, new BlockPos(x, ground, z), t, random);
				}
			}
			return true;
		}
	}

	/** Az átmenet alsó határa: ez alatt a talaj érintetlen. */
	static final double EDGE = 0.35;
	static final double FULL = 0.86;

	/**
	 * Mennyire "fehér erdő" ez a pont: a környező biomok aránya (25 minta 10 blokkos körben) plusz egy lassú zaj,
	 * ami a határvonalat szabálytalanná teszi. 0 = egyáltalán nem, 1+ = teljesen.
	 */
	public static double whiteness(WorldGenLevel level, int x, int y, int z) {
		// 5x5 minta 5 blokkonként (±10 blokk): széles, fokozatos átmenet
		// Csak a generálási régió (3x3 chunk) által elérhető chunkokból mintázunk, különben a világgenerálás
		// "Requested chunk unavailable" hibával leáll; a régió szélén így kevesebb mintából átlagolunk.
		int hits = 0, samples = 0;
		for (int ox = -10; ox <= 10; ox += 5)
			for (int oz = -10; oz <= 10; oz += 5) {
				int sx = x + ox, sz = z + oz;
				if (!biomesReady(level, sx >> 4, sz >> 4)) continue;
				samples++;
				// getNoiseBiome: közvetlenül ennek a chunknak a biomcellája, a getBiome() "elmosása" nélkül,
				// ami a chunk szélén a szomszédos (esetleg elérhetetlen) chunkba is belenyúlna
				if (level.getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(sx), net.minecraft.core.QuartPos.fromBlock(y),
						net.minecraft.core.QuartPos.fromBlock(sz)).is(hu.kriwdi.herobrine.world.HerobrineBiomes.WHITE_FOREST)) hits++;
			}
		if (hits == 0) return 0;
		return (double) hits / samples + (noise(x, z, 9.0, 11) - 0.5) * 0.4;
	}

	/**
	 * Olvasható-e a chunk biomja a generálási régióból. A régió a szomszéd chunkokat csak egy bizonyos
	 * generálási állapotig engedi olvasni; ugyanazzal a hívással próbáljuk, mint a getNoiseBiome, és az
	 * eredményt régiónként chunkonként megjegyezzük (szálanként, mert a generálás párhuzamos).
	 */
	private static final ThreadLocal<java.util.WeakHashMap<WorldGenLevel, it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap>> BIOME_READY =
			ThreadLocal.withInitial(java.util.WeakHashMap::new);

	private static boolean biomesReady(WorldGenLevel level, int cx, int cz) {
		if (!level.hasChunk(cx, cz)) return false;
		var cache = BIOME_READY.get().computeIfAbsent(level, l -> new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap());
		long key = net.minecraft.world.level.ChunkPos.pack(cx, cz);
		if (cache.containsKey(key)) return cache.get(key);
		boolean ok;
		try {
			ok = level.getChunk(cx, cz, net.minecraft.world.level.chunk.status.ChunkStatus.BIOMES, false) != null;
		} catch (IllegalStateException | net.minecraft.ReportedException e) {
			ok = false;
		}
		cache.put(key, ok);
		return ok;
	}

	/** A talajoszlop kifehérítése a "fehérség" (t) szerint. */
	public static void whiteColumn(WorldGenLevel level, BlockPos floor, double t, RandomSource random) {
		BlockState floorState = level.getBlockState(floor);
		boolean soil = floorState.is(Blocks.GRASS_BLOCK) || floorState.is(Blocks.DIRT) || floorState.is(Blocks.COARSE_DIRT)
				|| floorState.is(Blocks.PODZOL) || floorState.is(Blocks.ROOTED_DIRT) || floorState.is(Blocks.MOSS_BLOCK);
		if (!soil || !level.getFluidState(floor.above()).isEmpty()) return;
		int x = floor.getX(), z = floor.getZ();
		BlockPos above = floor.above();
		BlockState plant = level.getBlockState(above);
		boolean drift = noise(x, z, 6.0, 29) > 0.6;
		if (t > FULL) {
			boolean calcite = t > 0.95 && noise(x, z, 5.0, 17) > 0.7;
			Build.set(level, floor, calcite ? s(Blocks.CALCITE) : Build.id("white_concrete_powder"));
			if (!plant.isAir() && !Build.solid(level, above) && !plant.is(BlockTags.LOGS)) Build.set(level, above, s(Blocks.AIR));
			if (level.isEmptyBlock(above)) {
				if (drift && random.nextFloat() < 0.8F) {
					Build.set(level, above, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + random.nextInt(2)));
				} else if (random.nextFloat() < 0.012F) {
					Build.set(level, above, s(Blocks.LILY_OF_THE_VALLEY));
				}
			}
		} else {
			// Átmeneti sáv: a fű foltokban kifakul, a növényzet ritkul, a hófúvások már megjelennek
			double k = (t - EDGE) / (FULL - EDGE);
			if (random.nextFloat() < k * k) {
				Build.set(level, floor, Build.id("white_concrete_powder"));
				if (!plant.isAir() && !Build.solid(level, above) && !plant.is(BlockTags.LOGS)) Build.set(level, above, s(Blocks.AIR));
			} else if (!plant.isAir() && plant.canBeReplaced() && random.nextFloat() < k) {
				Build.set(level, above, s(Blocks.AIR));
			}
			if (drift && level.isEmptyBlock(above) && random.nextFloat() < k * 0.7F) {
				Build.set(level, above, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1));
			}
		}
	}

	/** Sima, ismételhető 2D értékzaj (0..1), koordinátából számolva – a foltok chunkhatáron át is folytonosak. */
	public static double noise(int x, int z, double scale, int seed) {
		double fx = x / scale, fz = z / scale;
		int x0 = (int) Math.floor(fx), z0 = (int) Math.floor(fz);
		double tx = fx - x0, tz = fz - z0;
		tx = tx * tx * (3 - 2 * tx);
		tz = tz * tz * (3 - 2 * tz);
		double a = hash(x0, z0, seed), b = hash(x0 + 1, z0, seed), c = hash(x0, z0 + 1, seed), d = hash(x0 + 1, z0 + 1, seed);
		return (a + (b - a) * tx) + ((c + (d - c) * tx) - (a + (b - a) * tx)) * tz;
	}

	private static double hash(int x, int z, int seed) {
		long h = x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL + seed * 0x165667B19E3779F9L;
		h ^= h >>> 29;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 32;
		return (h & 0xFFFFFF) / (double) 0xFFFFFF;
	}

	/** Fehér erdő fái: a saját fehér fa – lombos példányok bent, kopár, letört csonkok a szélen. */
	public static class WhiteTrees extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			int count = 2 + random.nextInt(3);
			for (int i = 0; i < count; i++) {
				int x = cx + 2 + random.nextInt(12), z = cz + 2 + random.nextInt(12);
				int y = surface(level, x, z);
				BlockPos base = new BlockPos(x, y, z);
				BlockState below = level.getBlockState(base.below());
				if (!level.isEmptyBlock(base) && !level.getBlockState(base).is(Blocks.SNOW)) continue;
				if (!Build.solid(level, base.below()) || below.is(BlockTags.LOGS) || !level.getFluidState(base.below()).isEmpty()) continue;
				double t = whiteness(level, x, y, z);
				if (t <= EDGE + 0.1) continue;
				if (t > 0.9 && random.nextFloat() < 0.7F) NewBiomes.whiteTree(level, base, random);
				else whiteSnag(level, base, random);
			}
			return true;
		}
	}

	/** Levél nélküli fehér facsonk: ugyanabból a fából, mint az élő fák, csak kopár, néhány rövid ággal. */
	public static void whiteSnag(WorldGenLevel level, BlockPos base, RandomSource random) {
		int height = 4 + random.nextInt(5);
		for (int h = 0; h < height; h++) {
			BlockState here = level.getBlockState(base.above(h));
			if (!here.isAir() && !here.canBeReplaced()) return;
		}
		Block log = hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LOG;
		for (int h = 0; h < height; h++) Build.set(level, base.above(h), Build.axis(log, Direction.Axis.Y));
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.5F) continue;
			BlockPos branch = base.above(height - 1 - random.nextInt(2));
			int length = 1 + random.nextInt(2);
			for (int k = 0; k < length; k++) {
				branch = branch.relative(dir);
				if (k > 0 && random.nextBoolean()) branch = branch.above();
				if (level.isEmptyBlock(branch)) Build.set(level, branch, Build.axis(log, dir.getAxis()));
			}
		}
		// letört csúcs
		if (random.nextBoolean()) Build.set(level, base.above(height), Build.axis(hu.kriwdi.herobrine.world.BiomeBlocks.STRIPPED_WHITE_LOG, Direction.Axis.Y));
	}

	/** Hamupuszta: a padló szürke hamuvá (tufa, sima bazalt, szürke betonpor) válik, csontfák nőnek. */
	public static class AshGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					boolean air = false;
					for (int y = 122; y > 31; y--) {
						BlockPos pos = new BlockPos(x, y, z);
						BlockState state = level.getBlockState(pos);
						if (state.isAir()) {
							air = true;
							continue;
						}
						if (air && (state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.GRAVEL))) {
							set(level, pos, Build.mix(random, s(Blocks.TUFF), 3, Build.id("gray_concrete_powder"), 4, s(Blocks.SMOOTH_BASALT), 2, s(Blocks.BLACKSTONE), 1));
							if (random.nextFloat() < 0.5F) set(level, pos.below(), Build.mix(random, s(Blocks.TUFF), 1, s(Blocks.BASALT), 1));
							if (random.nextFloat() < 0.012F && level.isEmptyBlock(pos.above())) set(level, pos.above(), s(Blocks.SOUL_FIRE));
						}
						air = false;
					}
				}
			}
			int trees = random.nextInt(3);
			for (int i = 0; i < trees; i++) {
				int x = cx + 2 + random.nextInt(12), z = cz + 2 + random.nextInt(12);
				for (int y = 110; y > 32; y--) {
					BlockPos base = new BlockPos(x, y, z);
					if (level.isEmptyBlock(base) && level.isEmptyBlock(base.above()) && Build.solid(level, base.below()) && level.getFluidState(base.below()).isEmpty()) {
						boneTree(level, base, random);
						break;
					}
				}
			}
			return true;
		}

		private static void boneTree(WorldGenLevel level, BlockPos base, RandomSource random) {
			int height = 4 + random.nextInt(4);
			for (int h = 0; h < height; h++) {
				if (!level.isEmptyBlock(base.above(h))) return;
			}
			for (int h = 0; h < height; h++) set(level, base.above(h), Build.axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.35F) continue;
				BlockPos b = base.above(height - 1 - random.nextInt(2));
				for (int k = 0; k < 1 + random.nextInt(2); k++) {
					b = b.relative(dir);
					if (random.nextBoolean()) b = b.above();
					if (level.isEmptyBlock(b)) set(level, b, Build.axis(Blocks.BONE_BLOCK, dir.getAxis()));
				}
				if (random.nextFloat() < 0.3F && level.isEmptyBlock(b.below())) set(level, b.below(), Build.lantern(true, true));
			}
			if (random.nextFloat() < 0.3F) set(level, base.above(height), Build.skull(false, random.nextInt(16)));
		}
	}

	/** Null-puszta: a felszín "hibás" lesz (obszidián, fekete beton, síró obszidián foltok), glitch-oszlopok és lebegő kockák. */
	public static class NullGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			boolean any = false;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					int top = surface(level, x, z) - 1;
					BlockPos pos = new BlockPos(x, top, z);
					if (!level.getBlockState(pos).is(Blocks.END_STONE)) continue;
					any = true;
					float roll = random.nextFloat();
					if (roll < 0.10F) set(level, pos, s(Blocks.OBSIDIAN));
					else if (roll < 0.22F) set(level, pos, Build.id("black_concrete"));
					else if (roll < 0.24F) set(level, pos, s(Blocks.CRYING_OBSIDIAN));
					else if (roll < 0.30F) set(level, pos, s(Blocks.END_STONE_BRICKS));
					if (random.nextFloat() < 0.004F) set(level, pos.above(), s(Blocks.END_ROD));
				}
			}
			if (!any) return false;
			if (random.nextFloat() < 0.35F) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = surface(level, x, z);
				int h = 2 + random.nextInt(5);
				for (int i = 0; i < h; i++) set(level, new BlockPos(x, y + i, z), (i % 2 == 0) ? Build.id("magenta_concrete") : Build.id("black_concrete"));
			}
			if (random.nextFloat() < 0.25F) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = surface(level, x, z) + 4 + random.nextInt(6);
				set(level, new BlockPos(x, y, z), random.nextBoolean() ? Build.id("black_concrete") : Build.id("magenta_concrete"));
			}
			return true;
		}
	}

	private BiomeTerrain() {
	}
}
