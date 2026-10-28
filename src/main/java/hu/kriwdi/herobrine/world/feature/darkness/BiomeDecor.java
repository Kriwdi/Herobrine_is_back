package hu.kriwdi.herobrine.world.feature.darkness;

import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.world.Build;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * A Sötétség II. biomjainak terepformái és díszei (chunkonként egyszer futnak).
 * Ezekből jön a változatos terep: tüskék és lebegő szigetek, szakadékok, a fekete óceán, csontmezők és romok.
 */
public final class BiomeDecor {

	static int top(WorldGenLevel level, int x, int z) {
		return DarknessTerrain.surfaceY(level, x, z);
	}

	static boolean solidGround(WorldGenLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return !state.isAir() && state.getFluidState().isEmpty();
	}

	/** Ércek a homálykőben: éjkő (mélyen, ritkán), hamuszén (gyakori), szívkő (főleg a mocsárban). */
	public static class Ores extends DarknessTerrain.Decor {
		private final float heartstone;

		public Ores(float heartstone) {
			this.heartstone = heartstone;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int i = 0; i < 10; i++) vein(level, cx, cz, random, -40, 140, 4 + random.nextInt(8), s(DarkBlocks.ASHCOAL_ORE));
			if (random.nextFloat() < 0.55F) vein(level, cx, cz, random, -44, 16, 1 + random.nextInt(3), s(DarkBlocks.NIGHTSTONE_ORE));
			if (random.nextFloat() < heartstone) {
				for (int i = 0; i < 2; i++) vein(level, cx, cz, random, 0, 90, 2 + random.nextInt(4), s(DarkBlocks.HEARTSTONE_ORE));
			}
			return true;
		}

		private static void vein(WorldGenLevel level, int cx, int cz, RandomSource random, int minY, int maxY, int size, BlockState ore) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(cx + random.nextInt(16), minY + random.nextInt(maxY - minY), cz + random.nextInt(16));
			for (int i = 0; i < size; i++) {
				if (level.getBlockState(pos).is(DarkBlocks.GLOOMSTONE)) Build.set(level, pos, ore);
				pos.move(Direction.getRandom(random));
			}
		}
	}

	/** Szemek mezeje: szemes talajfoltok, szemszárak, ritkán egy földből kinövő óriási szem. */
	public static class FieldOfEyes extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int i = 0; i < 3; i++) {
				int x = cx + random.nextInt(16), z = cz + random.nextInt(16), r = 2 + random.nextInt(3);
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						if (!Build.inCircle(dx, dz, r) || random.nextFloat() < 0.3F) continue;
						int y = top(level, x + dx, z + dz) - 1;
						BlockPos p = new BlockPos(x + dx, y, z + dz);
						if (level.getBlockState(p).is(DarkBlocks.ASHEN_SOIL)) Build.set(level, p, s(DarkBlocks.EYED_SOIL));
					}
				}
			}
			for (int i = 0; i < 8; i++) {
				int x = cx + random.nextInt(16), z = cz + random.nextInt(16), y = top(level, x, z);
				BlockPos p = new BlockPos(x, y, z);
				if (DarknessTerrain.ground(level.getBlockState(p.below())) || level.getBlockState(p.below()).is(DarkBlocks.EYED_SOIL)) {
					if (level.getBlockState(p).isAir()) Build.set(level, p, s(DarkBlocks.EYE_STALK));
				}
			}
			if (random.nextFloat() < 0.06F) {
				int x = cx + 8, z = cz + 8, y = top(level, x, z);
				BlockPos c = new BlockPos(x, y + 1, z);
				int r = 3;
				for (int dx = -r; dx <= r; dx++) {
					for (int dy = -r; dy <= r; dy++) {
						for (int dz = -r; dz <= r; dz++) {
							if (dx * dx + dy * dy + dz * dz > r * r + 1) continue;
							boolean front = dz <= -r + 1 && Math.abs(dx) <= 1 && Math.abs(dy) <= 1;
							Build.set(level, c.offset(dx, dy, dz), front ? s(DarkBlocks.GIANT_EYE) : s(DarkBlocks.VEIN_BLOCK));
						}
					}
				}
			}
			return true;
		}
	}

	/** Obszidián tüskék / üveghegyek: hatalmas tüskék üvegcsúccsal, és a magasban lebegő szilánk-szigetek. */
	public static class GlassSpikes extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			if (random.nextFloat() < 0.45F) {
				int x = cx + 4 + random.nextInt(8), z = cz + 4 + random.nextInt(8), y = top(level, x, z);
				int height = 14 + random.nextInt(22), radius = 2 + random.nextInt(3);
				for (int h = -3; h < height; h++) {
					float t = Math.max(0, h) / (float) height;
					double r = radius * (1.0 - t) + 0.4;
					int lean = (int) (t * t * 3);
					for (int dx = -radius - 1; dx <= radius + 1; dx++) {
						for (int dz = -radius - 1; dz <= radius + 1; dz++) {
							if (dx * dx + dz * dz > r * r) continue;
							boolean glass = t > 0.72F || (dx + dz + h) % 7 == 0;
							Build.set(level, new BlockPos(x + dx + lean, y + h, z + dz), glass ? s(DarkBlocks.NIGHT_GLASS) : s(DarkBlocks.UMBRAL_OBSIDIAN));
						}
					}
				}
			}
			if (random.nextFloat() < 0.12F) {
				int x = cx + 8, z = cz + 8, y = top(level, x, z) + 18 + random.nextInt(24);
				int r = 3 + random.nextInt(3);
				for (int dy = 0; dy <= r + 2; dy++) {
					double rr = r * (1.0 - dy / (double) (r + 3));
					for (int dx = -r; dx <= r; dx++) {
						for (int dz = -r; dz <= r; dz++) {
							if (dx * dx + dz * dz > rr * rr) continue;
							BlockState block = dy == 0 ? s(DarkBlocks.ASHEN_SOIL) : dy < 2 ? s(DarkBlocks.GLOOMSTONE)
									: random.nextFloat() < 0.2F ? s(DarkBlocks.NIGHT_GLASS) : s(DarkBlocks.UMBRAL_OBSIDIAN);
							Build.set(level, new BlockPos(x + dx, y - dy, z + dz), block);
						}
					}
				}
				if (random.nextBoolean()) Build.set(level, new BlockPos(x, y + 1, z), s(DarkBlocks.GLOWCAP));
			}
			return true;
		}
	}

	/** Szívdobogás-mocsár: sár, sekély fekete tócsák, élő erek a talajon. */
	public static class HeartbeatSwamp extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int i = 0; i < 2; i++) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10), r = 2 + random.nextInt(3);
				int y = top(level, x, z) - 1;
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						if (!Build.inCircle(dx, dz, r)) continue;
						BlockPos p = new BlockPos(x + dx, y, z + dz);
						if (top(level, x + dx, z + dz) - 1 != y || !solidGround(level, p.below())) continue;
						Build.set(level, p, s(Blocks.WATER));
						Build.set(level, p.below(), s(DarkBlocks.MIRE_MUD));
					}
				}
			}
			// Erek: kanyargó vonalak a talajon
			int x = cx + random.nextInt(16), z = cz + random.nextInt(16);
			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			for (int i = 0; i < 18; i++) {
				int y = top(level, x, z) - 1;
				BlockPos p = new BlockPos(x, y, z);
				if (level.getBlockState(p).is(DarkBlocks.MIRE_MUD) || DarknessTerrain.ground(level.getBlockState(p))) Build.set(level, p, s(DarkBlocks.VEIN_BLOCK));
				if (random.nextInt(4) == 0) dir = random.nextBoolean() ? dir.getClockWise() : dir.getCounterClockWise();
				x += dir.getStepX();
				z += dir.getStepZ();
			}
			if (random.nextFloat() < 0.5F) DarknessTerrain.glowcaps(level, cx + 8, cz + 8, random, 2);
			return true;
		}
	}

	/** Elfeledett romváros: leomlott falak, oszlopok, ősi lámpások, törmelék. */
	public static class RuinCity extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			// Kövezett utak a chunk közepén
			for (int i = 0; i < 16; i++) {
				for (int k = 7; k <= 8; k++) {
					for (BlockPos p : new BlockPos[]{new BlockPos(cx + i, 0, cz + k), new BlockPos(cx + k, 0, cz + i)}) {
						int y = top(level, p.getX(), p.getZ()) - 1;
						BlockPos g = new BlockPos(p.getX(), y, p.getZ());
						if (DarknessTerrain.ground(level.getBlockState(g))) Build.set(level, g, random.nextFloat() < 0.25F ? s(DarkBlocks.CRACKED_GLOOMSTONE_BRICKS) : s(DarkBlocks.POLISHED_GLOOMSTONE));
					}
				}
			}
			if (random.nextFloat() < 0.7F) {
				int x0 = cx + 1 + random.nextInt(4), z0 = cz + 1 + random.nextInt(4), w = 5 + random.nextInt(4), d = 5 + random.nextInt(4);
				int y = top(level, x0 + w / 2, z0 + d / 2);
				for (int dx = 0; dx < w; dx++) {
					for (int dz = 0; dz < d; dz++) {
						boolean wall = dx == 0 || dz == 0 || dx == w - 1 || dz == d - 1;
						Build.set(level, new BlockPos(x0 + dx, y - 1, z0 + dz), s(DarkBlocks.GLOOMSTONE_BRICKS));
						if (!wall) continue;
						int h = 1 + random.nextInt(5);
						if (dx == w / 2 && dz == 0) h = 0;
						for (int k = 0; k < h; k++) {
							Build.set(level, new BlockPos(x0 + dx, y + k, z0 + dz), random.nextFloat() < 0.3F ? s(DarkBlocks.CRACKED_GLOOMSTONE_BRICKS) : s(DarkBlocks.GLOOMSTONE_BRICKS));
						}
					}
				}
			}
			if (random.nextFloat() < 0.5F) {
				int x = cx + 10 + random.nextInt(5), z = cz + 10 + random.nextInt(5), y = top(level, x, z);
				int h = 3 + random.nextInt(4);
				for (int k = 0; k < h; k++) Build.set(level, new BlockPos(x, y + k, z), k == h - 1 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE));
				Build.set(level, new BlockPos(x, y + h, z), s(DarkBlocks.ANCIENT_LANTERN));
			}
			return true;
		}
	}

	/** Csontsivatag: csonthomok, óriási bordakosarak és csonttüskék. */
	public static class BoneDesert extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			BlockState bone = s(DarkBlocks.ANCIENT_BONE_BLOCK);
			if (random.nextFloat() < 0.14F) {
				// Bordakosár: ívek egy gerinc mentén
				int x = cx + 8, z = cz + 2, y = top(level, x, z + 6);
				for (int i = 0; i < 12; i++) {
					Build.set(level, new BlockPos(x, y + 5, z + i), bone.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
					if (i % 2 == 0 && i > 1 && i < 11) {
						for (int a = 0; a <= 10; a++) {
							double ang = Math.PI * a / 10.0;
							int dx = (int) Math.round(Math.cos(ang) * 4), dy = (int) Math.round(Math.sin(ang) * 5);
							Build.set(level, new BlockPos(x + dx, y + dy, z + i), bone);
						}
					}
				}
			}
			for (int i = 0; i < 3; i++) {
				if (random.nextFloat() > 0.4F) continue;
				int x = cx + random.nextInt(16), z = cz + random.nextInt(16), y = top(level, x, z);
				int h = 2 + random.nextInt(5);
				for (int k = 0; k < h; k++) Build.set(level, new BlockPos(x, y + k, z), bone);
			}
			return true;
		}
	}

	/** Fekete óceán: a mélyedések megtelnek fekete vízzel; az alja mélységi homok. */
	public static class BlackOcean extends DarknessTerrain.Decor {
		public static final int SEA = 40;

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz, y = top(level, x, z);
					if (y > SEA) continue;
					Build.set(level, new BlockPos(x, y - 1, z), s(DarkBlocks.ABYSSAL_SAND));
					for (int k = y; k <= SEA; k++) {
						BlockPos p = new BlockPos(x, k, z);
						if (level.getBlockState(p).isAir()) Build.set(level, p, s(Blocks.WATER));
					}
				}
			}
			return true;
		}
	}

	/** Csend zóna: szürke, halott kő, mély szakadékok és mozdulatlan, emberforma szobrok. */
	public static class SilenceZone extends DarknessTerrain.Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			if (random.nextFloat() < 0.12F) {
				// Szakadék: keskeny, mély repedés a chunkon át
				boolean alongX = random.nextBoolean();
				int offset = 5 + random.nextInt(6);
				for (int i = 0; i < 16; i++) {
					int x = alongX ? cx + i : cx + offset, z = alongX ? cz + offset : cz + i;
					int width = 1 + (int) (Math.sin(i * 0.5) + 1.2);
					int y = top(level, x, z);
					for (int w = -width; w <= width; w++) {
						int xx = alongX ? x : x + w, zz = alongX ? z + w : z;
						for (int k = y + 2; k > -36; k--) Build.set(level, new BlockPos(xx, k, zz), s(Blocks.AIR));
					}
				}
			}
			if (random.nextFloat() < 0.2F) {
				int x = cx + 4 + random.nextInt(8), z = cz + 4 + random.nextInt(8), y = top(level, x, z);
				BlockPos b = new BlockPos(x, y, z);
				Build.set(level, b, s(DarkBlocks.SILENT_STONE));
				Build.set(level, b.above(), s(DarkBlocks.SILENT_STONE));
				Build.set(level, b.above(2), s(DarkBlocks.POLISHED_GLOOMSTONE));
				Build.set(level, b.above(3), s(DarkBlocks.CHISELED_GLOOMSTONE));
				Build.set(level, b.above(2).east(), s(DarkBlocks.SILENT_STONE));
				Build.set(level, b.above(2).west(), s(DarkBlocks.SILENT_STONE));
			}
			return true;
		}
	}

	private BiomeDecor() {
	}
}
