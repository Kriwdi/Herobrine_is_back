package hu.kriwdi.herobrine.world.feature.darkness;

import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * A Sötétség kapui. Az ősi kapu az End külső szigetein áll, zárt; a zárókőbe illesztett kulccsal nyílik (Null legyőzése után).
 * A kijárati kapuk a Sötétségben ritkák; mindig nyitva vannak, és vissza az Endbe vezetnek.
 */
public final class GateFeatures {

	/** A kapu kerete: 5 széles, 6 magas; belül 3x4-es nyílás. A zárókő az alsó közép. */
	static void gate(WorldGenLevel level, BlockPos base, boolean open, boolean keystone) {
		BlockState frame = s(DarkBlocks.ANCIENT_GATE_FRAME);
		for (int u = -2; u <= 2; u++) {
			for (int v = 0; v <= 5; v++) {
				BlockPos pos = base.east(u).above(v);
				boolean edge = Math.abs(u) == 2 || v == 0 || v == 5;
				if (edge) {
					set(level, pos, keystone && u == 0 && v == 0 ? s(DarkBlocks.GATE_KEYSTONE) : frame);
				} else {
					set(level, pos, open ? s(DarkBlocks.DARKNESS_PORTAL) : s(Blocks.AIR));
				}
			}
		}
		// Csúcsdísz és oldalsó szarvak
		set(level, base.above(6), s(DarkBlocks.CHISELED_GLOOMSTONE));
		set(level, base.east(-3).above(5), frame);
		set(level, base.east(3).above(5), frame);
		set(level, base.east(-3).above(6), s(DarkBlocks.POLISHED_GLOOMSTONE));
		set(level, base.east(3).above(6), s(DarkBlocks.POLISHED_GLOOMSTONE));
		hanging(level, base.east(-1).above(4).north(1));
		hanging(level, base.east(1).above(4).north(1));
		hanging(level, base.east(-1).above(4).south(1));
		hanging(level, base.east(1).above(4).south(1));
	}

	private static void hanging(WorldGenLevel level, BlockPos pos) {
		if (level.getBlockState(pos.above()).isAir()) return;
		set(level, pos, DarkBlocks.ANCIENT_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	/** Kör alakú, lépcsőzetes emelvény. */
	static void dais(WorldGenLevel level, BlockPos c, int radius, RandomSource random, BlockState ground) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (!Build.inCircle(dx, dz, radius + 0.5)) continue;
				BlockPos pos = c.offset(dx, 0, dz);
				boolean rim = !Build.inCircle(dx, dz, radius - 0.5);
				boolean inner = Build.inCircle(dx, dz, radius - 2.5);
				BlockState top = rim ? s(DarkBlocks.POLISHED_GLOOMSTONE)
						: (dx + dz) % 4 == 0 && !inner ? s(DarkBlocks.CHISELED_GLOOMSTONE)
						: Build.mix(random, s(DarkBlocks.GLOOMSTONE_BRICKS), 6, s(DarkBlocks.COBBLED_GLOOMSTONE), 1);
				set(level, pos, top);
				foundation(level, pos.below(), ground);
				clear(level, pos.above(), pos.above(8));
			}
		}
	}

	/** Oszlop a tetején ősi lámpással. */
	static void pillar(WorldGenLevel level, BlockPos foot, int height, boolean crystal) {
		for (int h = 0; h < height; h++) {
			set(level, foot.above(h), h == height - 1 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.POLISHED_GLOOMSTONE));
		}
		set(level, foot.above(height), crystal ? s(DarkBlocks.LIGHT_CRYSTAL_BLOCK) : s(DarkBlocks.ANCIENT_LANTERN));
	}

	public static class AncientGate extends HeroFeature {
		@Override
		protected boolean ignoresSpawnDistance() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int ground = endGround(level, origin.getX(), origin.getZ(), surface(level, origin.getX(), origin.getZ()));
			if (ground < 0) return false;
			for (int dx = -6; dx <= 6; dx += 6) {
				for (int dz = -6; dz <= 6; dz += 6) {
					if (endGround(level, origin.getX() + dx, origin.getZ() + dz, ground + 4) < ground - 4) return false;
				}
			}
			BlockPos c = new BlockPos(origin.getX(), ground, origin.getZ());
			dais(level, c, 6, random, s(Blocks.END_STONE));
			gate(level, c.above(), false, true);
			// Lépcsőzetes szárnyfalak a keret két oldalán (a keret maga érintetlen marad)
			for (int side = -1; side <= 1; side += 2) {
				Direction in = side > 0 ? Direction.WEST : Direction.EAST;
				for (int v = 0; v <= 4; v++) set(level, c.offset(side * 3, 1 + v, 0), v == 0 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : s(DarkBlocks.GLOOMSTONE_BRICKS));
				for (int v = 0; v <= 2; v++) set(level, c.offset(side * 4, 1 + v, 0), s(DarkBlocks.GLOOMSTONE_BRICKS));
				set(level, c.offset(side * 4, 4, 0), Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, false));
				set(level, c.offset(side * 5, 1, 0), Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, false));
				for (int dz = -1; dz <= 1; dz += 2) {
					set(level, c.offset(side * 3, 1, dz), Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, dz > 0 ? Direction.NORTH : Direction.SOUTH, false));
				}
			}
			for (int[] p : new int[][]{{-5, -2}, {5, -2}, {-5, 2}, {5, 2}}) {
				BlockPos foot = c.offset(p[0], 1, p[1]);
				pillar(level, foot, 3 + random.nextInt(2), false);
				for (Direction d : Direction.Plane.HORIZONTAL) {
					if (level.getBlockState(foot.relative(d)).isAir()) set(level, foot.relative(d), Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, d.getOpposite(), false));
				}
			}
			// Lépcső fel a kapuhoz mindkét oldalról
			for (int dz : new int[]{-3, 3}) {
				for (int u = -1; u <= 1; u++) set(level, c.offset(u, 1, dz), Build.slab(net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_SLAB, false));
			}
			return true;
		}
	}

	public static class ExitGate extends HeroFeature {
		@Override
		protected boolean ignoresSpawnDistance() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int y = surface(level, origin.getX(), origin.getZ());
			if (y < -40) return false;
			BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
			dais(level, c, 7, random, s(DarkBlocks.GLOOMSTONE));
			// Második, kisebb szint
			for (int dx = -4; dx <= 4; dx++) {
				for (int dz = -4; dz <= 4; dz++) {
					if (Build.inCircle(dx, dz, 4.5)) set(level, c.offset(dx, 1, dz), Build.inCircle(dx, dz, 3.5) ? s(DarkBlocks.GLOOMSTONE_BRICKS) : s(DarkBlocks.POLISHED_GLOOMSTONE));
				}
			}
			gate(level, c.above(2), true, false);
			// Négy fénykristály-obeliszk: messziről látszó jelzőfény a ködben
			for (int[] p : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
				pillar(level, c.offset(p[0] * 5 / 6, 1, p[1] * 5 / 6), 6 + random.nextInt(3), true);
			}
			for (int[] p : new int[][]{{-3, 0}, {3, 0}}) {
				set(level, c.offset(p[0], 2, p[1] - 2), s(DarkBlocks.CRYSTAL_LAMP));
				set(level, c.offset(p[0], 2, p[1] + 2), s(DarkBlocks.CRYSTAL_LAMP));
			}
			return true;
		}
	}

	/** Az End-sziget felszíne (end kő) az adott oszlopban, vagy -1, ha alatta csak az üresség van. */
	static int endGround(WorldGenLevel level, int x, int z, int fromY) {
		for (int y = fromY; y > fromY - 24; y--) {
			if (level.getBlockState(new BlockPos(x, y, z)).is(Blocks.END_STONE)) return y;
		}
		return -1;
	}

	private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
		Build.set(level, pos, state);
	}

	private static void clear(WorldGenLevel level, BlockPos from, BlockPos to) {
		Build.clear(level, from, to);
	}

	private static void foundation(WorldGenLevel level, BlockPos top, BlockState state) {
		Build.foundation(level, top, state);
	}

	private GateFeatures() {
	}
}
