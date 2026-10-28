package hu.kriwdi.herobrine.world.feature.darkness;

import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.world.MegaStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * A Sötétség monumentális tervrajzai. Mind a Sötétség saját blokkjaiból épül.
 */
public final class Blueprints {
	static BlockState s(Block block) {
		return block.defaultBlockState();
	}

	static final BlockState AIR = Blocks.AIR.defaultBlockState();

	static int hash(int x, int y, int z, long seed) {
		long h = (x * 73856093L) ^ (y * 19349663L) ^ (z * 83492791L) ^ seed;
		h = (h ^ (h >>> 31)) * 0x7fb5d329728ea185L;
		return (int) ((h ^ (h >>> 27)) & 0x7fffffff);
	}

	/** Téglafal kis változatossággal (repedt, csiszolt). */
	static BlockState brick(int x, int y, int z, long seed) {
		int h = hash(x, y, z, seed) % 20;
		if (h == 0) return s(DarkBlocks.CRACKED_GLOOMSTONE_BRICKS);
		if (h == 1) return s(DarkBlocks.POLISHED_GLOOMSTONE);
		return s(DarkBlocks.GLOOMSTONE_BRICKS);
	}

	/** A Sötétség citadellája: 90 blokk széles fal, nyolc torony, középen a trónterem. */
	public static final MegaStructures.Blueprint CITADEL = new MegaStructures.Blueprint() {
		static final int R = 44, WALL = 22, KEEP_Z = -8, KEEP = 16, KEEP_H = 30;

		@Override
		public int radius() {
			return R + 6;
		}

		@Override
		public int down() {
			return 1;
		}

		@Override
		public int up() {
			return 48;
		}

		@Override
		public BlockState foundation(int dx, int dz, long seed) {
			return dx * dx + dz * dz <= (R + 6) * (R + 6) ? s(DarkBlocks.GLOOMSTONE) : null;
		}

		@Override
		public BlockState at(int dx, int dy, int dz, long seed) {
			double r = Math.sqrt(dx * dx + dz * dz);
			// Tornyok a fal mentén
			for (int k = 0; k < 8; k++) {
				double a = k * Math.PI / 4.0;
				int tx = (int) Math.round(Math.cos(a) * (R - 1)), tz = (int) Math.round(Math.sin(a) * (R - 1));
				double tr = Math.sqrt((dx - tx) * (dx - tx) + (dz - tz) * (dz - tz));
				if (tr <= 6.5) {
					if (dy <= 0) return s(DarkBlocks.POLISHED_GLOOMSTONE);
					if (dy <= 34) {
						if (tr > 5.0) return dy % 8 == 4 && (dx + dz) % 3 == 0 ? s(DarkBlocks.NIGHT_GLASS) : brick(dx, dy, dz, seed);
						if (dy % 10 == 0) return s(DarkBlocks.SHADOW_PLANKS);
						return AIR;
					}
					double cone = 6.5 * (1.0 - (dy - 34) / 13.0);
					if (tr <= cone) return dy == 35 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.UMBRAL_OBSIDIAN);
					return dy <= 48 ? AIR : null;
				}
			}
			if (r > R + 1) return null;
			// Külső fal (déli kapuval)
			if (r >= R - 3) {
				if (dy <= 0) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				boolean gate = dz > 0 && Math.abs(dx) <= 3 && dy <= 9;
				if (gate) return dy == 9 || (dy == 8 && Math.abs(dx) == 3) ? s(DarkBlocks.CHISELED_GLOOMSTONE) : AIR;
				if (dy <= WALL) return brick(dx, dy, dz, seed);
				if (dy == WALL + 1) return (int) (Math.atan2(dz, dx) * 40) % 2 == 0 ? brick(dx, dy, dz, seed) : AIR;
				return AIR;
			}
			// A vár (trónterem)
			int kz = dz - KEEP_Z;
			if (Math.abs(dx) <= KEEP && Math.abs(kz) <= KEEP) {
				boolean wall = Math.abs(dx) >= KEEP - 1 || Math.abs(kz) >= KEEP - 1;
				if (dy <= 0) return (dx + kz) % 4 == 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (dy > KEEP_H + 6) return AIR;
				if (dy > KEEP_H) {
					// Tetőtüskék
					return (Math.abs(dx) == KEEP && Math.abs(kz) % 8 == 0 || Math.abs(kz) == KEEP && Math.abs(dx) % 8 == 0) && dy <= KEEP_H + 6
							? s(DarkBlocks.UMBRAL_OBSIDIAN) : AIR;
				}
				if (dy == KEEP_H) return s(DarkBlocks.GLOOMSTONE_BRICKS);
				if (wall) {
					// A trónterem kapuja: lepecsételve (a nyolc őrző pecsétjével nyílik)
					if (kz >= KEEP - 1 && Math.abs(dx) <= 2 && dy <= 8) return s(DarkBlocks.THRONE_SEAL);
					if (dy % 9 == 5 && Math.abs(dx + kz) % 6 == 3) return s(DarkBlocks.NIGHT_GLASS);
					return brick(dx, dy, dz, seed);
				}
				// Oszlopok
				if (Math.abs(dx) % 8 == 4 && Math.abs(kz) % 8 == 4 && Math.abs(dx) < KEEP - 2) {
					return dy % 10 == 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE);
				}
				// Trón az északi végén, lépcsős emelvényen
				int back = -kz - (KEEP - 6);
				if (back >= 0 && Math.abs(dx) <= 6 - back / 2 && dy <= 1 + back / 2 && dy >= 1) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (kz == -(KEEP - 3) && Math.abs(dx) <= 1 && dy >= 4 && dy <= 9) return dy == 9 ? s(DarkBlocks.LIGHT_CRYSTAL_BLOCK) : s(DarkBlocks.UMBRAL_OBSIDIAN);
				return AIR;
			}
			// Udvar: kövezett, a fal belsejében üres
			if (dy == 0) return Math.abs(dx) <= 3 && dz > 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : hash(dx, 0, dz, seed) % 7 == 0 ? s(DarkBlocks.ASHEN_SOIL) : brick(dx, dy, dz, seed);
			if (dy < 0) return null;
			return dy <= WALL + 2 ? AIR : null;
		}

		@Override
		public void decorate(WorldGenLevel level, BlockPos origin, BoundingBox chunk, RandomSource random) {
			// Ősi lámpások az oszlopokon és a kapu mentén
			for (int dx = -12; dx <= 12; dx += 8) {
				for (int kz = -12; kz <= 12; kz += 8) {
					lantern(level, chunk, origin.offset(dx, 9, KEEP_Z + kz).north(), true);
				}
			}
			vault(level, chunk, origin.offset(-4, 1, 13), random);
			vault(level, chunk, origin.offset(4, 1, 13), random);
			for (int z = 10; z <= R - 4; z += 6) {
				lantern(level, chunk, origin.offset(-4, 1, z), false);
				lantern(level, chunk, origin.offset(4, 1, z), false);
			}
		}

		private void lantern(WorldGenLevel level, BoundingBox chunk, BlockPos pos, boolean hanging) {
			if (!chunk.isInside(pos)) return;
			level.setBlock(pos, DarkBlocks.ANCIENT_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging), Block.UPDATE_CLIENTS);
		}
	};

	/** Óriásszobor: csuklyás alak, kardját maga elé szúrva; a szeme világít. */
	public static final MegaStructures.Blueprint STATUE = new MegaStructures.Blueprint() {
		@Override
		public int radius() {
			return 12;
		}

		@Override
		public int down() {
			return 1;
		}

		@Override
		public int up() {
			return 46;
		}

		@Override
		public BlockState foundation(int dx, int dz, long seed) {
			return Math.abs(dx) <= 6 && Math.abs(dz) <= 6 ? s(DarkBlocks.GLOOMSTONE) : null;
		}

		@Override
		public BlockState at(int dx, int dy, int dz, long seed) {
			int ax = Math.abs(dx), az = Math.abs(dz);
			BlockState stone = hash(dx, dy, dz, seed) % 9 == 0 ? s(DarkBlocks.POLISHED_GLOOMSTONE) : s(DarkBlocks.SILENT_STONE);
			if (dy <= 5) {
				if (ax <= 6 - (dy > 3 ? 1 : 0) && az <= 6 - (dy > 3 ? 1 : 0)) return dy == 5 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.GLOOMSTONE_BRICKS);
				return dy >= 0 ? AIR : null;
			}
			// Kard: a talapzatba szúrva, a markolat a kezekben
			if (dx == 0 && dz == -4 && dy >= 6 && dy <= 24) return s(DarkBlocks.NIGHT_GLASS);
			if (dz == -4 && ax <= 2 && dy == 24) return s(DarkBlocks.UMBRAL_OBSIDIAN);
			if (dx == 0 && dz == -4 && dy >= 25 && dy <= 27) return s(DarkBlocks.UMBRAL_OBSIDIAN);
			// Lábak és köpeny
			if (dy <= 13) return ax >= 1 && ax <= 3 && az <= 1 ? stone : AIR;
			if (dy <= 30) {
				int w = 4 + (dy - 14) / 6;
				if (ax <= w && az <= 2) return stone;
				// Karok előre, a kardmarkolat felé
				if (dy >= 22 && dy <= 27 && ax <= 3 && dz >= -4 && dz <= -2) return stone;
				return AIR;
			}
			// Fej és csuklya
			if (dy <= 38) {
				if (ax <= 3 && az <= 3) {
					if (dz == -3 && dy == 34 && (dx == -1 || dx == 1)) return s(DarkBlocks.LIGHT_CRYSTAL_BLOCK);
					if (dz == -3 && ax <= 2 && dy <= 36 && dy >= 32) return s(DarkBlocks.UMBRAL_OBSIDIAN);
					return stone;
				}
				return AIR;
			}
			if (dy <= 41) return ax <= 3 - (dy - 39) && az <= 3 - (dy - 39) ? stone : AIR;
			return AIR;
		}
	};

	/** Óriáshíd: magasan ívelő fedélzet, ívek és pillérek, a végein lerámpázva. */
	public static final MegaStructures.Blueprint BRIDGE = new MegaStructures.Blueprint() {
		static final int L = 40, H = 16;

		@Override
		public int radius() {
			return L + 2;
		}

		@Override
		public int down() {
			return 1;
		}

		@Override
		public int up() {
			return H + 4;
		}

		@Override
		public BlockState foundation(int dx, int dz, long seed) {
			return Math.abs(dz) <= 2 && Math.abs(dx) % 16 <= 1 && Math.abs(dx) < L - 6 ? s(DarkBlocks.GLOOMSTONE_BRICKS) : null;
		}

		@Override
		public BlockState at(int dx, int dy, int dz, long seed) {
			int ax = Math.abs(dx), az = Math.abs(dz);
			if (az > 3) return null;
			int deck = ax <= L - 10 ? H : H - (ax - (L - 10)) * H / 10;
			if (dy == deck && az <= 2) return az == 2 ? s(DarkBlocks.POLISHED_GLOOMSTONE) : brick(dx, dy, dz, seed);
			if (dy == deck + 1 && az == 2) return ax % 4 == 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE);
			if (dy == deck + 2 && az == 2 && ax % 8 == 0) return s(DarkBlocks.ANCIENT_LANTERN);
			if (dy > deck && dy <= deck + 4 && az <= 1) return AIR;
			// Pillérek és ívek a fedélzet alatt
			if (dy < deck && dy >= 0 && az <= 2 && ax < L - 6) {
				int m = ax % 16;
				if (m <= 1) return brick(dx, dy, dz, seed);
				double arch = deck - 1 - Math.sqrt(Math.max(0, 49 - (m - 8) * (m - 8))) * 0.8;
				if (dy >= arch) return brick(dx, dy, dz, seed);
			}
			return null;
		}
	};

	/** Lépcsős templom: öt szint, déli főlépcső, a csúcson fénykristály-jelzőfény. */
	public static final MegaStructures.Blueprint ZIGGURAT = new MegaStructures.Blueprint() {
		@Override
		public void decorate(WorldGenLevel level, BlockPos origin, BoundingBox chunk, RandomSource random) {
			vault(level, chunk, origin.offset(2, 20, 0), random);
			vault(level, chunk, origin.offset(-2, 20, 0), random);
		}

		@Override
		public int radius() {
			return 24;
		}

		@Override
		public int down() {
			return 1;
		}

		@Override
		public int up() {
			return 32;
		}

		@Override
		public BlockState foundation(int dx, int dz, long seed) {
			return Math.abs(dx) <= 21 && Math.abs(dz) <= 21 ? s(DarkBlocks.GLOOMSTONE) : null;
		}

		@Override
		public BlockState at(int dx, int dy, int dz, long seed) {
			int ax = Math.abs(dx), az = Math.abs(dz);
			if (ax > 21 || az > 21) return dy >= 0 && dy <= 30 && Math.max(ax, az) <= 24 ? AIR : null;
			int tier = Math.max(0, dy) / 4;
			int half = 21 - tier * 4;
			if (dz > 0 && ax <= 2 && dy >= 0 && dy <= 21) {
				// Főlépcső a déli oldalon
				int hs = 21 - dz;
				if (dy == hs) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (dy > hs) return AIR;
			}
			if (tier <= 4 && ax <= half && az <= half) {
				boolean edge = ax == half || az == half;
				if (dy % 4 == 3 && edge) return s(DarkBlocks.CHISELED_GLOOMSTONE);
				return edge || dy % 4 == 0 ? brick(dx, dy, dz, seed) : brick(dx, dy, dz, seed);
			}
			// Szentély a tetőn
			if (dy >= 20 && dy <= 26 && ax <= 3 && az <= 3) {
				boolean corner = ax == 3 && az == 3;
				if (corner) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (dy == 26) return s(DarkBlocks.UMBRAL_OBSIDIAN);
				if (ax == 0 && az == 0 && dy == 21) return s(DarkBlocks.LIGHT_CRYSTAL_BLOCK);
				return AIR;
			}
			if (dy >= 27 && dy <= 29 && ax == 0 && az == 0) return s(DarkBlocks.LIGHT_CRYSTAL_BLOCK);
			return dy >= 0 && dy <= 30 ? AIR : null;
		}
	};

	/** A Sötétség kincsesládája (sötét enchant-könyvek, ételek, kristályok). */
	static void vault(WorldGenLevel level, BoundingBox chunk, BlockPos pos, RandomSource random) {
		if (!chunk.isInside(pos)) return;
		level.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
		net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, random, pos, hu.kriwdi.herobrine.world.HeroFeature.loot("darkness_vault"));
	}

	public static void init() {
		MegaStructures.register("citadel", CITADEL);
		MegaStructures.register("giant_statue", STATUE);
		MegaStructures.register("great_bridge", BRIDGE);
		MegaStructures.register("ziggurat", ZIGGURAT);
	}

	private Blueprints() {
	}
}
