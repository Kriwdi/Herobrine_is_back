package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Az álomvilág új helyszínei: a fehér labirintus és a hurok-szoba. */
final class DreamRooms {
	static final int LOOP_HALF = 4;
	private static final int CELLS = 8, UNIT = 2, WALL_H = 4;
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private DreamRooms() {
	}

	private static void load(ServerLevel level, BlockPos from, BlockPos to) {
		for (int cx = Math.min(from.getX(), to.getX()) >> 4; cx <= Math.max(from.getX(), to.getX()) >> 4; cx++) {
			for (int cz = Math.min(from.getZ(), to.getZ()) >> 4; cz <= Math.max(from.getZ(), to.getZ()) >> 4; cz++) level.getChunk(cx, cz);
		}
	}

	// ---------------- Labirintus ----------------

	/** Felépíti a labirintust; visszaadja: [kezdőpont, kijárat, közép]. */
	static BlockPos[] maze(ServerLevel level, BlockPos origin, RandomSource random) {
		int grid = CELLS * 2 + 1, size = grid * UNIT;
		load(level, origin, origin.offset(size, 0, size));
		boolean[][] open = new boolean[grid][grid];
		// Iteratív mélységi bejárás.
		ArrayDeque<int[]> stack = new ArrayDeque<>();
		boolean[][] seen = new boolean[CELLS][CELLS];
		stack.push(new int[]{0, 0});
		seen[0][0] = true;
		open[1][1] = true;
		int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		while (!stack.isEmpty()) {
			int[] cur = stack.peek();
			List<int[]> next = new ArrayList<>();
			for (int[] d : dirs) {
				int nx = cur[0] + d[0], nz = cur[1] + d[1];
				if (nx >= 0 && nz >= 0 && nx < CELLS && nz < CELLS && !seen[nx][nz]) next.add(new int[]{nx, nz, d[0], d[1]});
			}
			if (next.isEmpty()) {
				stack.pop();
				continue;
			}
			int[] n = next.get(random.nextInt(next.size()));
			seen[n[0]][n[1]] = true;
			open[cur[0] * 2 + 1 + n[2]][cur[1] * 2 + 1 + n[3]] = true;
			open[n[0] * 2 + 1][n[1] * 2 + 1] = true;
			stack.push(new int[]{n[0], n[1]});
		}
		// A legtávolabbi cella lesz a kijárat.
		int[][] dist = new int[grid][grid];
		for (int[] row : dist) java.util.Arrays.fill(row, -1);
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		queue.add(new int[]{1, 1});
		dist[1][1] = 0;
		int[] far = {1, 1};
		while (!queue.isEmpty()) {
			int[] c = queue.poll();
			if (dist[c[0]][c[1]] > dist[far[0]][far[1]]) far = c;
			for (int[] d : dirs) {
				int nx = c[0] + d[0], nz = c[1] + d[1];
				if (nx > 0 && nz > 0 && nx < grid && nz < grid && open[nx][nz] && dist[nx][nz] < 0) {
					dist[nx][nz] = dist[c[0]][c[1]] + 1;
					queue.add(new int[]{nx, nz});
				}
			}
		}
		BlockState floor = Blocks.SMOOTH_QUARTZ.defaultBlockState(), wall = Build.id("white_concrete"), air = Blocks.AIR.defaultBlockState();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int gx = 0; gx < grid; gx++) {
			for (int gz = 0; gz < grid; gz++) {
				for (int ux = 0; ux < UNIT; ux++) {
					for (int uz = 0; uz < UNIT; uz++) {
						int x = origin.getX() + gx * UNIT + ux, z = origin.getZ() + gz * UNIT + uz;
						p.set(x, origin.getY() - 1, z);
						level.setBlock(p, floor, FLAGS);
						for (int y = 0; y < WALL_H + 3; y++) {
							p.set(x, origin.getY() + y, z);
							level.setBlock(p, !open[gx][gz] && y < WALL_H ? wall : air, FLAGS);
						}
					}
				}
			}
		}
		BlockPos start = cell(origin, 1, 1);
		BlockPos exit = cell(origin, far[0], far[1]);
		level.setBlock(exit.below(), Build.id("black_concrete"), FLAGS);
		for (int y = WALL_H; y < WALL_H + 22; y++) level.setBlock(exit.above(y), Blocks.END_ROD.defaultBlockState(), FLAGS);
		int mid = CELLS / 2 * 2 + 1;
		return new BlockPos[]{start, exit, cell(origin, mid, mid)};
	}

	private static BlockPos cell(BlockPos origin, int gx, int gz) {
		return origin.offset(gx * UNIT, 0, gz * UNIT);
	}

	// ---------------- Hurok-szoba ----------------

	/** A szoba a kör számának megfelelő állapotban: minden körben valami más. */
	static void loopRoom(ServerLevel level, BlockPos c, int loop) {
		int h = LOOP_HALF;
		load(level, c.offset(-h - 2, 0, -h - 7), c.offset(h + 2, 0, h + 7));
		BlockState wall = Build.id("white_concrete"), air = Blocks.AIR.defaultBlockState();
		BlockState plank = Blocks.OAK_PLANKS.defaultBlockState(), black = Build.id("black_concrete");
		for (int dx = -h - 1; dx <= h + 1; dx++) {
			for (int dz = -h - 1; dz <= h + 1; dz++) {
				boolean edge = Math.abs(dx) == h + 1 || Math.abs(dz) == h + 1;
				long r = (long) (dx * 31 + dz * 17 + loop * 101) * 0x9E3779B97F4A7C15L;
				boolean stain = loop >= 2 && ((r >>> 40) & 7) < loop - 1;
				level.setBlock(c.offset(dx, -1, dz), loop >= 2 && stain ? Blocks.CALCITE.defaultBlockState() : plank, FLAGS);
				level.setBlock(c.offset(dx, 5, dz), wall, FLAGS);
				for (int y = 0; y < 5; y++) {
					level.setBlock(c.offset(dx, y, dz), edge ? (stain && y > 1 ? black : wall) : air, FLAGS);
				}
			}
		}
		// Ajtó északon és a folyosó, ami "visszavezet".
		for (int y = 0; y < 2; y++) level.setBlock(c.offset(0, y, -h - 1), air, FLAGS);
		for (int dz = h + 2; dz <= h + 6; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				level.setBlock(c.offset(dx, -1, -dz), plank, FLAGS);
				for (int y = 0; y < 4; y++) level.setBlock(c.offset(dx, y, -dz), dx == 0 && y < 2 ? air : wall, FLAGS);
			}
		}
		// Bútor: ágy, asztal, láda; körről körre változik.
		Direction bedDir = loop >= 3 ? Direction.SOUTH : Direction.NORTH;
		if (loop != 2) {
			BlockPos foot = c.offset(-h + 1, 0, 1);
			BlockState bed = Build.id("red_bed").setValue(HorizontalDirectionalBlock.FACING, bedDir);
			BlockPos head = foot.relative(bedDir);
			level.setBlock(foot, bed.setValue(BedBlock.PART, BedPart.FOOT), FLAGS);
			level.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD), FLAGS);
		}
		level.setBlock(c.offset(h - 1, 0, -h + 1), Blocks.CRAFTING_TABLE.defaultBlockState(), FLAGS);
		if (loop >= 2) level.setBlock(c.offset(h - 1, 0, h - 1), Blocks.CHEST.defaultBlockState(), FLAGS);
		BlockPos sign = c.offset(h, 1, 0);
		level.setBlock(sign, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST), FLAGS);
		Compat.writeSign(level, sign, new Component[]{Component.literal(""),
				Component.translatable("dream.herobrine.loop_sign." + Math.min(loop, 4)), Component.literal(""), Component.literal("")});
	}

	/** A harmadik kör után a szoba másik oldalán, a hátad mögött kinyílik a kijárat. */
	static BlockPos loopExit(ServerLevel level, BlockPos c) {
		int h = LOOP_HALF;
		BlockState air = Blocks.AIR.defaultBlockState(), black = Build.id("black_concrete");
		for (int y = 0; y < 2; y++) level.setBlock(c.offset(0, y, h + 1), air, FLAGS);
		for (int dz = h + 2; dz <= h + 4; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				level.setBlock(c.offset(dx, -1, dz), black, FLAGS);
				for (int y = 0; y < 4; y++) level.setBlock(c.offset(dx, y, dz), dx == 0 && y < 2 ? air : black, FLAGS);
			}
		}
		BlockPos exit = c.offset(0, 0, h + 4);
		for (int y = 4; y < 20; y++) level.setBlock(exit.above(y), Blocks.END_ROD.defaultBlockState(), FLAGS);
		return exit;
	}
}
