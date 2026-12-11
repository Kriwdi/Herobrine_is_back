package hu.kriwdi.herobrine.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.function.Supplier;

/**
 * Építészeti eszköztár a struktúrákhoz, egy elforgatható helyi koordináta-rendszerben (Frame):
 * x = jobbra, y = fel, z = előre (a bejárat felé). Ívek, nyeregtetők, oszlopok fejezettel, támpillérek,
 * ablakkeretek spalettával, gúla- és kúpos tornyok, kupolák. A lépcsők iránya is a helyi rendszerben értendő.
 */
public final class Shapes {

	/** Helyi irányok. */
	public enum L { FRONT, BACK, LEFT, RIGHT }

	public static final class Frame {
		public final WorldGenLevel level;
		public final BlockPos origin;
		public final Direction front, right;
		public final RandomSource random;
		/** Amivel a "kiürítés" tölt (víz alatt víz). */
		public BlockState empty = Blocks.AIR.defaultBlockState();

		public Frame(WorldGenLevel level, BlockPos origin, Direction front, RandomSource random) {
			this.level = level;
			this.origin = origin;
			this.front = front;
			this.right = front.getCounterClockWise();
			this.random = random;
		}

		public BlockPos at(int x, int y, int z) {
			return origin.relative(right, x).relative(front, z).above(y);
		}

		public Direction dir(L l) {
			return switch (l) {
				case FRONT -> front;
				case BACK -> front.getOpposite();
				case RIGHT -> right;
				case LEFT -> right.getOpposite();
			};
		}

		public void set(int x, int y, int z, BlockState state) {
			Build.set(level, at(x, y, z), state);
		}

		public BlockState get(int x, int y, int z) {
			return level.getBlockState(at(x, y, z));
		}

		public boolean air(int x, int y, int z) {
			return level.isEmptyBlock(at(x, y, z));
		}

		public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
			for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
				for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
					for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, state);
		}

		public void fill(int x0, int y0, int z0, int x1, int y1, int z1, Supplier<BlockState> state) {
			for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
				for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
					for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, state.get());
		}

		public void clear(int x0, int y0, int z0, int x1, int y1, int z1) {
			fill(x0, y0, z0, x1, y1, z1, empty);
		}

		/** Üreges doboz falai (padló és plafon nélkül). */
		public void walls(int x0, int y0, int z0, int x1, int y1, int z1, Supplier<BlockState> state) {
			for (int y = y0; y <= y1; y++) {
				for (int x = x0; x <= x1; x++) {
					set(x, y, z0, state.get());
					set(x, y, z1, state.get());
				}
				for (int z = z0; z <= z1; z++) {
					set(x0, y, z, state.get());
					set(x1, y, z, state.get());
				}
			}
		}

		/** Alapozás: minden oszlopot lefelé tölt a szilárd talajig. */
		public void foundation(int x0, int z0, int x1, int z1, int y, Supplier<BlockState> state) {
			for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
				for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) Build.foundation(level, at(x, y, z), state.get());
		}

		public BlockState stair(Block block, L facing, boolean top) {
			return block.defaultBlockState().setValue(StairBlock.FACING, dir(facing)).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
		}

		public BlockState facing(Block block, L facing) {
			return Build.facing(block, dir(facing));
		}

		public BlockState log(Block block, char axis) {
			Direction.Axis a = axis == 'y' ? Direction.Axis.Y : axis == 'x' ? right.getAxis() : front.getAxis();
			return block.defaultBlockState().setValue(BlockStateProperties.AXIS, a);
		}

		// ---------------- Építészeti elemek ----------------

		/**
		 * Nyeregtető a (x0..x1, z0..z1) téglalap fölé, y magasságban kezdve. A gerinc a z tengely mentén fut
		 * (alongZ) vagy az x mentén. A lépcsők kifelé lejtenek; az oromfalakat a gable állapottal tölti ki.
		 * Kiugró eresz: overhang blokk minden oldalon.
		 */
		public int gableRoof(int x0, int x1, int z0, int z1, int y, boolean alongZ, Block stairs, Block slab, BlockState gable, int overhang) {
			int a0 = alongZ ? x0 : z0, a1 = alongZ ? x1 : z1;   // a lejtés tengelye
			int b0 = (alongZ ? z0 : x0) - overhang, b1 = (alongZ ? z1 : x1) + overhang;
			int width = a1 - a0;
			int h = 0;
			for (int i = 0; ; i++) {
				int lo = a0 - overhang + i, hi = a1 + overhang - i;
				if (lo > hi) break;
				h = i;
				for (int b = b0; b <= b1; b++) {
					if (lo == hi) {
						setRoof(alongZ, lo, y + i, b, slab == null ? stairs.defaultBlockState() : Build.slab(slab, false), true);
					} else {
						setRoof(alongZ, lo, y + i, b, stair(stairs, alongZ ? L.RIGHT : L.FRONT, false), false);
						setRoof(alongZ, hi, y + i, b, stair(stairs, alongZ ? L.LEFT : L.BACK, false), false);
						// Alá upside-down lépcső a szebb ereszért (csak a túlnyúló részen).
						if (i == 0 && overhang > 0) {
							setRoof(alongZ, lo, y - 1 + i, b, air(alongZ, lo, y - 1, b) ? stair(stairs, alongZ ? L.LEFT : L.BACK, true) : null, false);
							setRoof(alongZ, hi, y - 1 + i, b, air(alongZ, hi, y - 1, b) ? stair(stairs, alongZ ? L.RIGHT : L.FRONT, true) : null, false);
						}
					}
				}
				// Oromfal a két végén (a falsíkban, nem a túlnyúlásban).
				if (gable != null) {
					for (int a = lo + 1; a <= hi - 1; a++) {
						if (a < a0 || a > a1) continue;
						setRoof(alongZ, a, y + i, b0 + overhang, gable, false);
						setRoof(alongZ, a, y + i, b1 - overhang, gable, false);
					}
				}
				if (width < 0) break;
			}
			return y + h;
		}

		private boolean air(boolean alongZ, int a, int y, int b) {
			return alongZ ? air(a, y, b) : air(b, y, a);
		}

		private void setRoof(boolean alongZ, int a, int y, int b, BlockState state, boolean force) {
			if (state == null) return;
			if (alongZ) set(a, y, b, state);
			else set(b, y, a, state);
		}

		/** Gúlatető (négy oldalról lejt) a (x0..x1, z0..z1) fölé. */
		public void hipRoof(int x0, int x1, int z0, int z1, int y, Block stairs, BlockState cap) {
			int i = 0;
			while (x0 + i <= x1 - i && z0 + i <= z1 - i) {
				int ax = x0 + i, bx = x1 - i, az = z0 + i, bz = z1 - i;
				if (ax == bx || az == bz) {
					fill(ax, y + i, az, bx, y + i, bz, cap);
					break;
				}
				for (int x = ax; x <= bx; x++) {
					set(x, y + i, az, stair(stairs, L.FRONT, false));
					set(x, y + i, bz, stair(stairs, L.BACK, false));
				}
				for (int z = az + 1; z <= bz - 1; z++) {
					set(ax, y + i, z, stair(stairs, L.RIGHT, false));
					set(bx, y + i, z, stair(stairs, L.LEFT, false));
				}
				// sarkok: a következő lépcső belső sarokként jelenik meg; elég a sima lépcső
				i++;
			}
		}

		/** Kör alakú kúpos tetőt / tornysisakot épít (r sugárból 0-ra szűkül, slope blokkonként emelkedik). */
		public int cone(int cx, int y, int cz, double r, Block stairs, BlockState fill, double slope) {
			int top = y;
			for (int layer = 0; r - layer / slope > 0.4; layer++) {
				double rr = r - layer / slope;
				int ir = (int) Math.ceil(rr);
				for (int dx = -ir; dx <= ir; dx++)
					for (int dz = -ir; dz <= ir; dz++) {
						double d = Math.sqrt(dx * dx + dz * dz);
						if (d > rr + 0.3) continue;
						boolean edge = d > rr - 0.9;
						if (!edge) {
							set(cx + dx, y + layer, cz + dz, fill);
							continue;
						}
						L out = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? L.RIGHT : L.LEFT) : (dz > 0 ? L.FRONT : L.BACK);
						set(cx + dx, y + layer, cz + dz, stair(stairs, opposite(out), false));
					}
				top = y + layer;
			}
			return top;
		}

		/** Félgömb kupola. */
		public void dome(int cx, int y, int cz, int r, Supplier<BlockState> shell, boolean hollow) {
			for (int dx = -r; dx <= r; dx++)
				for (int dy = 0; dy <= r; dy++)
					for (int dz = -r; dz <= r; dz++) {
						double d = Math.sqrt(dx * dx + dy * dy * 1.0 + dz * dz);
						if (d <= r + 0.5 && (!hollow || d >= r - 0.6)) set(cx + dx, y + dy, cz + dz, shell.get());
						else if (hollow && d < r - 0.6) set(cx + dx, y + dy, cz + dz, empty);
					}
		}

		/**
		 * Csúcsíves (gótikus) vagy köríves nyílás az x0..x1 szélességű falnyílás tetején, a z síkban.
		 * A nyílás alját (y..y+h-1) kiüríti, fölötte fordított lépcsőkkel szűkíti, a zárókő külön blokk.
		 */
		public void arch(int x0, int x1, int y, int z, int h, Block stairs, BlockState keystone, boolean pointed) {
			for (int x = x0; x <= x1; x++)
				for (int yy = y; yy < y + h; yy++) set(x, yy, z, empty);
			int half = (x1 - x0) / 2;
			int steps = pointed ? Math.max(1, half) : Math.max(1, half - 1);
			for (int i = 0; i < steps; i++) {
				int yy = y + h + i;
				int l = x0 + i, r = x1 - i;
				if (l >= r) break;
				set(l, yy - 1, z, stair(stairs, L.LEFT, true));
				set(r, yy - 1, z, stair(stairs, L.RIGHT, true));
				for (int x = l + 1; x <= r - 1; x++) set(x, yy - 1, z, empty);
			}
			if (keystone != null) set((x0 + x1) / 2, y + h - 1 + steps, z, keystone);
		}

		/** Oszlop lábazattal és fejezettel (a fejezet fordított lépcsőkből áll, minden irányba). */
		public void column(int x, int y, int z, int h, BlockState base, Supplier<BlockState> shaft, Block capitalStairs) {
			set(x, y, z, base);
			for (int i = 1; i < h; i++) set(x, y + i, z, shaft.get());
			if (capitalStairs != null) {
				for (L l : L.values()) {
					int[] o = offset(l);
					if (air(x + o[0], y + h - 1, z + o[1])) set(x + o[0], y + h - 1, z + o[1], stair(capitalStairs, opposite(l), true));
					if (air(x + o[0], y, z + o[1])) set(x + o[0], y, z + o[1], stair(capitalStairs, opposite(l), false));
				}
			}
		}

		/** Lépcsőzetes támpillér a fal (x,z) pontjához, out irányba kifelé. */
		public void buttress(int x, int y, int z, L out, int h, Supplier<BlockState> body, Block stairs) {
			int[] o = offset(out);
			for (int i = 0; i < h; i++) set(x + o[0], y + i, z + o[1], body.get());
			set(x + o[0], y + h, z + o[1], stair(stairs, opposite(out), false));
			for (int i = 0; i < h / 2; i++) set(x + o[0] * 2, y + i, z + o[1] * 2, body.get());
			set(x + o[0] * 2, y + h / 2, z + o[1] * 2, stair(stairs, opposite(out), false));
		}

		/**
		 * Ablak a falban (x,y,z), kifelé out irányba: üveg vagy rács, alatta párkány (lépcső), két oldalán
		 * nyitott spaletta (csapóajtó). Ha tall: kétblokkos.
		 */
		public void window(int x, int y, int z, L out, boolean tall, BlockState pane, Block sill, Block shutter) {
			set(x, y, z, pane);
			if (tall) set(x, y + 1, z, pane);
			int[] o = offset(out);
			if (sill != null && air(x + o[0], y - 1, z + o[1])) set(x + o[0], y - 1, z + o[1], stair(sill, opposite(out), true));
			if (shutter != null) {
				L side = (out == L.FRONT || out == L.BACK) ? L.RIGHT : L.FRONT;
				int[] s = offset(side);
				for (int k = -1; k <= 1; k += 2) {
					int sx = x + o[0] + s[0] * k, sz = z + o[1] + s[1] * k;
					for (int t = 0; t <= (tall ? 1 : 0); t++) {
						if (!air(sx, y + t, sz)) continue;
						BlockState trap = shutter.defaultBlockState()
								.setValue(BlockStateProperties.HORIZONTAL_FACING, dir(k > 0 ? side : opposite(side)))
								.setValue(BlockStateProperties.OPEN, true);
						set(sx, y + t, sz, trap);
					}
				}
			}
		}

		/** Gerendás favázas fal: oszlopok a végeken, vízszintes gerenda alul-felül, közte kitöltés. */
		public void timberWall(int x0, int x1, int y0, int y1, int z, Block log, Supplier<BlockState> infill, int postEvery) {
			for (int x = x0; x <= x1; x++)
				for (int y = y0; y <= y1; y++) {
					boolean post = x == x0 || x == x1 || (postEvery > 0 && (x - x0) % postEvery == 0);
					if (post) set(x, y, z, log(log, 'y'));
					else if (y == y0 || y == y1) set(x, y, z, log(log, 'x'));
					else set(x, y, z, infill.get());
				}
		}

		public void timberWallZ(int z0, int z1, int y0, int y1, int x, Block log, Supplier<BlockState> infill, int postEvery) {
			for (int z = z0; z <= z1; z++)
				for (int y = y0; y <= y1; y++) {
					boolean post = z == z0 || z == z1 || (postEvery > 0 && (z - z0) % postEvery == 0);
					if (post) set(x, y, z, log(log, 'y'));
					else if (y == y0 || y == y1) set(x, y, z, log(log, 'z'));
					else set(x, y, z, infill.get());
				}
		}

		/** Gyűrű (kör kerülete) y szinten. */
		public void ring(int cx, int y, int cz, double r, Supplier<BlockState> state) {
			int ir = (int) Math.ceil(r);
			for (int dx = -ir; dx <= ir; dx++)
				for (int dz = -ir; dz <= ir; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d <= r + 0.5 && d > r - 0.5) set(cx + dx, y, cz + dz, state.get());
				}
		}

		/** Teli korong y szinten. */
		public void disc(int cx, int y, int cz, double r, Supplier<BlockState> state) {
			int ir = (int) Math.ceil(r);
			for (int dx = -ir; dx <= ir; dx++)
				for (int dz = -ir; dz <= ir; dz++)
					if (dx * dx + dz * dz <= r * r + r * 0.6) set(cx + dx, y, cz + dz, state.get());
		}

		public static int[] offset(L l) {
			return switch (l) {
				case FRONT -> new int[]{0, 1};
				case BACK -> new int[]{0, -1};
				case RIGHT -> new int[]{1, 0};
				case LEFT -> new int[]{-1, 0};
			};
		}

		public static L opposite(L l) {
			return switch (l) {
				case FRONT -> L.BACK;
				case BACK -> L.FRONT;
				case RIGHT -> L.LEFT;
				case LEFT -> L.RIGHT;
			};
		}

		public int rotation16(L facing) {
			return dir(facing).get2DDataValue() * 4;
		}
	}

	public static BlockState slabTop(Block slab) {
		return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
	}

	public static BlockState slabBottom(Block slab) {
		return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
	}

	private Shapes() {
	}
}
