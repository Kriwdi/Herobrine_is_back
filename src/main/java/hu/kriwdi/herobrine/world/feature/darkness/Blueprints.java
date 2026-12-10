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

	/** A trónterem fél-szélessége (a TheDarkness a kapu síkjától ennyivel északra keresi a közepét). */
	public static final int CITADEL_KEEP = 20;

	/**
	 * A Sötétség citadellája: külső várfal 12 toronnyal, mély várárok kőhíddal, belső fal 8 toronnyal,
	 * fedett gyalogút a belső fal és a donjon között, oszlopsoros díszút, romos házak a külső várudvaron,
	 * és a trónterem fölé magasodó központi torony.
	 */
	public static final MegaStructures.Blueprint CITADEL = new MegaStructures.Blueprint() {
		static final int R_OUT = 68, OUT_WALL = 26, MOAT_IN = 50, MOAT_OUT = 57, MOAT_DEPTH = 12;
		static final int R_IN = 46, IN_WALL = 32, KEEP_Z = -10, KEEP = CITADEL_KEEP, KEEP_H = 38, SPIRE = 5, SPIRE_TOP = 92;

		@Override
		public int radius() {
			return R_OUT + 8;
		}

		@Override
		public int down() {
			return MOAT_DEPTH + 2;
		}

		@Override
		public int up() {
			return SPIRE_TOP + 14;
		}

		@Override
		public BlockState foundation(int dx, int dz, long seed) {
			return dx * dx + dz * dz <= (R_OUT + 8) * (R_OUT + 8) ? s(DarkBlocks.GLOOMSTONE) : null;
		}

		/** Torony: kör alaprajz, ablakok, emeletek, kúpos sisak. */
		private BlockState tower(double tr, double radius, int dy, int height, int dx, int dz, long seed) {
			if (dy <= 0) return s(DarkBlocks.POLISHED_GLOOMSTONE);
			if (dy <= height) {
				if (tr > radius - 1.5) {
					if (dy % 8 == 4 && hash(dx, dy / 8, dz, seed) % 3 == 0) return s(DarkBlocks.NIGHT_GLASS);
					if (dy == height || dy == height - 1) return s(DarkBlocks.CHISELED_GLOOMSTONE);
					return brick(dx, dy, dz, seed);
				}
				if (dy % 10 == 0) return s(DarkBlocks.SHADOW_PLANKS);
				return AIR;
			}
			double cone = radius * (1.0 - (dy - height) / (radius * 2.2));
			if (tr <= cone) return dy == height + 1 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.UMBRAL_OBSIDIAN);
			return AIR;
		}

		@Override
		public BlockState at(int dx, int dy, int dz, long seed) {
			double r = Math.sqrt(dx * dx + dz * dz);
			if (r > R_OUT + 8) return null;
			boolean gateAxis = dz > 0 && Math.abs(dx) <= 3;
			// Külső tornyok (12)
			for (int k = 0; k < 12; k++) {
				double a = k * Math.PI / 6.0 + Math.PI / 12.0;
				int tx = (int) Math.round(Math.cos(a) * (R_OUT - 1)), tz = (int) Math.round(Math.sin(a) * (R_OUT - 1));
				double tr = Math.sqrt((dx - tx) * (dx - tx) + (dz - tz) * (dz - tz));
				if (tr <= 7.5) return dy < 0 ? s(DarkBlocks.GLOOMSTONE) : tower(tr, 7.5, dy, 40, dx, dz, seed);
			}
			// Belső tornyok (8)
			for (int k = 0; k < 8; k++) {
				double a = k * Math.PI / 4.0 + Math.PI / 8.0;
				int tx = (int) Math.round(Math.cos(a) * (R_IN - 1)), tz = (int) Math.round(Math.sin(a) * (R_IN - 1));
				double tr = Math.sqrt((dx - tx) * (dx - tx) + (dz - tz) * (dz - tz));
				if (tr <= 6.5) return dy < 0 ? s(DarkBlocks.GLOOMSTONE) : tower(tr, 6.5, dy, 48, dx, dz, seed);
			}
			// Kapubástyák a déli kapu két oldalán (külső és belső falon)
			for (int side = -1; side <= 1; side += 2) {
				for (int wallR : new int[]{R_OUT, R_IN}) {
					int bx = side * 7, bz = wallR - 1;
					if (Math.abs(dx - bx) <= 3 && Math.abs(dz - bz) <= 3) {
						if (dy < 0) return s(DarkBlocks.GLOOMSTONE);
						if (dy <= (wallR == R_OUT ? OUT_WALL : IN_WALL) + 6) return brick(dx, dy, dz, seed);
						if (dy == (wallR == R_OUT ? OUT_WALL : IN_WALL) + 7) return (dx + dz) % 2 == 0 ? brick(dx, dy, dz, seed) : AIR;
						return AIR;
					}
				}
			}
			// Külső fal (lőrésekkel, déli kapuval)
			if (r >= R_OUT - 3 && r <= R_OUT + 1) {
				if (dy < 0) return s(DarkBlocks.GLOOMSTONE);
				if (dy == 0) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (gateAxis && dy <= 11) return dy == 11 || (dy == 10 && Math.abs(dx) == 3) ? s(DarkBlocks.CHISELED_GLOOMSTONE) : AIR;
				if (dy <= OUT_WALL) return dy % 7 == 3 && hash(dx, dy, dz, seed) % 5 == 0 ? s(DarkBlocks.NIGHT_GLASS) : brick(dx, dy, dz, seed);
				if (dy == OUT_WALL + 1) return (int) (Math.atan2(dz, dx) * 60) % 2 == 0 ? brick(dx, dy, dz, seed) : AIR;
				return AIR;
			}
			if (r > R_OUT + 1) {
				// Külső lejtő a fal tövében
				if (dy < 0) return s(DarkBlocks.GLOOMSTONE);
				return dy == 0 ? (hash(dx, 0, dz, seed) % 4 == 0 ? s(DarkBlocks.ASHEN_SOIL) : s(DarkBlocks.GLOOMSTONE)) : null;
			}
			// Várárok kőhíddal
			if (r > MOAT_IN && r < MOAT_OUT) {
				if (gateAxis) {
					if (dy < 0) return dy >= -2 || (Math.abs(dx) <= 1 && (dz % 8 == 0)) ? brick(dx, dy, dz, seed) : AIR;
					if (dy == 0) return Math.abs(dx) <= 2 ? s(DarkBlocks.POLISHED_GLOOMSTONE) : brick(dx, dy, dz, seed);
					if (dy == 1 && Math.abs(dx) == 3) return s(DarkBlocks.GLOOMSTONE_BRICKS);
					return AIR;
				}
				if (dy <= -MOAT_DEPTH) return dy == -MOAT_DEPTH ? s(DarkBlocks.UMBRAL_OBSIDIAN) : s(DarkBlocks.GLOOMSTONE);
				if (dy <= 0) return AIR;
				return AIR;
			}
			if (dy < 0) return s(DarkBlocks.GLOOMSTONE);
			// Belső fal
			if (r >= R_IN - 3 && r <= R_IN + 1) {
				if (dy == 0) return s(DarkBlocks.POLISHED_GLOOMSTONE);
				if (gateAxis && dy <= 13) return dy == 13 || (dy == 12 && Math.abs(dx) == 3) ? s(DarkBlocks.CHISELED_GLOOMSTONE) : AIR;
				if (dy <= IN_WALL) return dy % 9 == 5 && hash(dx, dy, dz, seed) % 4 == 0 ? s(DarkBlocks.NIGHT_GLASS) : brick(dx, dy, dz, seed);
				if (dy == IN_WALL + 1) return (int) (Math.atan2(dz, dx) * 50) % 2 == 0 ? brick(dx, dy, dz, seed) : AIR;
				return AIR;
			}
			// Külső várudvar (a várárok és a külső fal között, és a várárok és a belső fal között): romos házak
			if (r > R_IN + 1) {
				if (dy == 0) return hash(dx, 0, dz, seed) % 6 == 0 ? s(DarkBlocks.ASHEN_SOIL) : brick(dx, 0, dz, seed);
				BlockState house = ruinHouse(dx, dy, dz, seed);
				if (house != null) return house;
				return dy <= OUT_WALL + 2 ? AIR : null;
			}
			// A donjon (trónterem) és a központi torony
			int kz = dz - KEEP_Z;
			if (Math.abs(dx) <= KEEP && Math.abs(kz) <= KEEP) {
				return keep(dx, dy, kz, dz, seed);
			}
			// Fedett gyalogutak a belső fal és a donjon között (a négy égtáj felé), boltívekkel
			int walkY = 24;
			boolean ns = Math.abs(dx) <= 2 && (kz < -KEEP || kz > KEEP);
			boolean ew = Math.abs(kz) <= 2 && Math.abs(dx) > KEEP;
			if ((ns || ew) && dy >= walkY - 1 && dy <= walkY + 3) {
				int across = ns ? Math.abs(dx) : Math.abs(kz);
				if (dy == walkY - 1) return brick(dx, dy, dz, seed);
				if (dy == walkY + 3) return across <= 1 ? s(DarkBlocks.GLOOMSTONE_BRICKS) : AIR;
				if (across == 2) return dy == walkY ? s(DarkBlocks.GLOOMSTONE_BRICKS) : (dy == walkY + 1 ? AIR : s(DarkBlocks.POLISHED_GLOOMSTONE));
				return AIR;
			}
			if (ns || ew) {
				int along = ns ? Math.abs(dz) : Math.abs(dx);
				// Ívpillérek 8 blokkonként a gyalogút alatt
				if (along % 8 == 0 && dy > 0 && dy < walkY - 1) {
					int across = ns ? Math.abs(dx) : Math.abs(kz);
					return across <= 1 ? s(DarkBlocks.POLISHED_GLOOMSTONE) : AIR;
				}
			}
			// Belső udvar: díszút a kapuhoz, oszlopsor fénykristályokkal
			if (dy == 0) {
				if (gateAxis) return s(DarkBlocks.CHISELED_GLOOMSTONE);
				return hash(dx, 0, dz, seed) % 9 == 0 ? s(DarkBlocks.ASHEN_SOIL) : brick(dx, 0, dz, seed);
			}
			if (dz > KEEP_Z + KEEP && Math.abs(dx) == 7 && dz % 6 == 0) {
				if (dy <= 8) return dy == 8 ? s(DarkBlocks.LIGHT_CRYSTAL_BLOCK) : s(DarkBlocks.POLISHED_GLOOMSTONE);
				return AIR;
			}
			return dy <= IN_WALL + 2 ? AIR : null;
		}

		private BlockState keep(int dx, int dy, int kz, int dz, long seed) {
			boolean wall = Math.abs(dx) >= KEEP - 1 || Math.abs(kz) >= KEEP - 1;
			if (dy <= 0) return (dx + kz) % 4 == 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE);
			// Központi torony a tető fölött
			if (dy > KEEP_H) {
				int ax = Math.abs(dx), az = Math.abs(kz);
				if (ax <= SPIRE && az <= SPIRE && dy <= SPIRE_TOP) {
					if (ax == SPIRE || az == SPIRE) {
						if (dy % 10 == 5 && (ax + az) % 3 == 0) return s(DarkBlocks.NIGHT_GLASS);
						return dy == SPIRE_TOP ? s(DarkBlocks.CHISELED_GLOOMSTONE) : brick(dx, dy, dz, seed);
					}
					return dy % 12 == 0 ? s(DarkBlocks.SHADOW_PLANKS) : AIR;
				}
				if (dy > SPIRE_TOP) {
					int h = dy - SPIRE_TOP;
					int w = SPIRE - h / 2;
					if (w >= 0 && ax <= w && az <= w) return h >= 11 ? s(DarkBlocks.LIGHT_CRYSTAL_BLOCK) : s(DarkBlocks.UMBRAL_OBSIDIAN);
					return dy <= SPIRE_TOP + 14 ? AIR : null;
				}
				// Tetőtüskék és sarok-fiatornyok
				boolean corner = ax >= KEEP - 2 && az >= KEEP - 2;
				if (corner && dy <= KEEP_H + 12) return dy >= KEEP_H + 10 ? s(DarkBlocks.UMBRAL_OBSIDIAN) : brick(dx, dy, dz, seed);
				if ((ax == KEEP && az % 8 == 0 || az == KEEP && ax % 8 == 0) && dy <= KEEP_H + 6) return s(DarkBlocks.UMBRAL_OBSIDIAN);
				return dy <= KEEP_H + 12 ? AIR : null;
			}
			if (dy == KEEP_H) return s(DarkBlocks.GLOOMSTONE_BRICKS);
			if (wall) {
				// A trónterem kapuja: lepecsételve (a nyolc őrző pecsétjével nyílik)
				if (kz >= KEEP - 1 && Math.abs(dx) <= 2 && dy <= 8) return s(DarkBlocks.THRONE_SEAL);
				// A gyalogutak bejáratai a donjon falán (24-es szinten)
				if (dy >= 24 && dy <= 26 && (Math.abs(dx) <= 1 || Math.abs(kz) <= 1)) return AIR;
				if (dy % 9 == 5 && Math.abs(dx + kz) % 6 == 3) return s(DarkBlocks.NIGHT_GLASS);
				return brick(dx, dy, dz, seed);
			}
			// Karzat a 24-es szinten körben
			if (dy == 23 && (Math.abs(dx) >= KEEP - 4 || Math.abs(kz) >= KEEP - 4)) return s(DarkBlocks.SHADOW_PLANKS);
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

		/** Romos házak a külső várudvaron: 7x7-es, félig leomlott falak, beszakadt tető. */
		private BlockState ruinHouse(int dx, int dy, int dz, long seed) {
			double r = Math.sqrt(dx * dx + dz * dz);
			if (r < MOAT_OUT + 1 || r > R_OUT - 5) return null;
			double ang = Math.atan2(dz, dx);
			int slot = (int) Math.floor((ang + Math.PI) / (Math.PI / 9));
			if (slot % 2 == 1 || Math.abs(Math.sin(ang)) > 0.95 && dz > 0) return null;
			double mid = -Math.PI + (slot + 0.5) * (Math.PI / 9);
			double cr = (MOAT_OUT + R_OUT - 5) / 2.0;
			int hx = (int) Math.round(Math.cos(mid) * cr), hz = (int) Math.round(Math.sin(mid) * cr);
			int lx = dx - hx, lz = dz - hz;
			if (Math.abs(lx) > 3 || Math.abs(lz) > 3) return null;
			int height = 4 + hash(hx, 0, hz, seed) % 3;
			boolean wall = Math.abs(lx) == 3 || Math.abs(lz) == 3;
			int decay = hash(dx, dy, dz, seed) % 10;
			if (dy > height) return null;
			if (dy == height) return !wall && decay < 4 ? s(DarkBlocks.SHADOW_PLANKS) : null;
			if (wall) {
				if (dy <= 2 && lz == 3 && lx == 0) return AIR;
				if (dy > 2 && decay < 3) return AIR;
				return dy == 2 && Math.abs(lx) == 1 ? s(DarkBlocks.NIGHT_GLASS) : brick(dx, dy, dz, seed);
			}
			return AIR;
		}

		@Override
		public void decorate(WorldGenLevel level, BlockPos origin, BoundingBox chunk, RandomSource random) {
			// Ősi lámpások az oszlopokon, a díszút mentén és a hídon
			for (int dx = -12; dx <= 12; dx += 8) {
				for (int kz = -12; kz <= 12; kz += 8) {
					lantern(level, chunk, origin.offset(dx, 9, KEEP_Z + kz).north(), true);
				}
			}
			vault(level, chunk, origin.offset(-4, 1, KEEP_Z + KEEP + 3), random);
			vault(level, chunk, origin.offset(4, 1, KEEP_Z + KEEP + 3), random);
			for (int z = KEEP_Z + KEEP + 4; z <= R_IN - 4; z += 6) {
				lantern(level, chunk, origin.offset(-4, 1, z), false);
				lantern(level, chunk, origin.offset(4, 1, z), false);
			}
			for (int z = MOAT_IN + 1; z < MOAT_OUT; z += 3) {
				lantern(level, chunk, origin.offset(-3, 2, z), false);
				lantern(level, chunk, origin.offset(3, 2, z), false);
			}
			// Kincseskamrák a belső tornyok aljában és a központi torony csúcsán
			for (int k = 0; k < 8; k += 2) {
				double a = k * Math.PI / 4.0 + Math.PI / 8.0;
				vault(level, chunk, origin.offset((int) Math.round(Math.cos(a) * (R_IN - 1)), 1, (int) Math.round(Math.sin(a) * (R_IN - 1))), random);
			}
			vault(level, chunk, origin.offset(0, SPIRE_TOP - 11, KEEP_Z), random);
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
