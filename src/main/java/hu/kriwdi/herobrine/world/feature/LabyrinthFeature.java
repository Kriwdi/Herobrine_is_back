package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Az útvesztő: 10×10 cellás földalatti labirintus mélypalából, középen kincses kamrával. A falai nem állandóak:
 * amíg valaki bent jár, időnként átrendeződnek (lásd haunt.Labyrinths). Egy létrás akna vezet le a felszínről.
 * A közép padlójában vésett mélypala jelöli a helyét (ebből találja meg futás közben az átrendező).
 */
public class LabyrinthFeature extends HeroFeature {
	public static final int CELLS = 10;
	public static final int SIZE = CELLS * 3 + 1;
	public static final int HEIGHT = 3;

	/** Labirintus: open[0][i][j] = kelet felé nyitott, open[1][i][j] = dél felé nyitott. Mindig összefüggő. */
	public static boolean[][][] maze(long seed) {
		RandomSource random = RandomSource.create(seed);
		boolean[][][] open = new boolean[2][CELLS][CELLS];
		boolean[][] visited = new boolean[CELLS][CELLS];
		Deque<int[]> stack = new ArrayDeque<>();
		stack.push(new int[]{0, 0});
		visited[0][0] = true;
		int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		while (!stack.isEmpty()) {
			int[] cur = stack.peek();
			int[] order = {0, 1, 2, 3};
			for (int i = 3; i > 0; i--) {
				int j = random.nextInt(i + 1), t = order[i];
				order[i] = order[j];
				order[j] = t;
			}
			boolean moved = false;
			for (int o : order) {
				int nx = cur[0] + dirs[o][0], nz = cur[1] + dirs[o][1];
				if (nx < 0 || nz < 0 || nx >= CELLS || nz >= CELLS || visited[nx][nz]) continue;
				if (dirs[o][0] == 1) open[0][cur[0]][cur[1]] = true;
				else if (dirs[o][0] == -1) open[0][nx][nz] = true;
				else if (dirs[o][1] == 1) open[1][cur[0]][cur[1]] = true;
				else open[1][nx][nz] = true;
				visited[nx][nz] = true;
				stack.push(new int[]{nx, nz});
				moved = true;
				break;
			}
			if (!moved) stack.pop();
		}
		// Néhány extra nyílás: több út, kevesebb zsákutca.
		for (int k = 0; k < 12; k++) open[random.nextInt(2)][random.nextInt(CELLS - 1)][random.nextInt(CELLS - 1)] = true;
		// A középső 2×2 kamra mindig nyitott.
		int m = CELLS / 2 - 1;
		open[0][m][m] = open[0][m][m + 1] = open[1][m][m] = open[1][m + 1][m] = true;
		return open;
	}

	/** A sarok (0,0 cella bal-felső fala) a középpontból. */
	public static BlockPos corner(BlockPos center) {
		return center.offset(-SIZE / 2, 0, -SIZE / 2);
	}

	/** Egy falszakasz minden blokkja (kelet/dél felé, az i,j cellától). */
	public static void wall(LevelAccessor level, BlockPos corner, int axis, int i, int j, boolean open, RandomSource random, int flags) {
		for (int t = 1; t <= 2; t++) {
			int x = axis == 0 ? (i + 1) * 3 : i * 3 + t;
			int z = axis == 0 ? j * 3 + t : (j + 1) * 3;
			for (int h = 0; h < HEIGHT; h++) {
				BlockPos pos = corner.offset(x, h, z);
				BlockState state = open ? Blocks.AIR.defaultBlockState() : wallBlock(random);
				level.setBlock(pos, state, flags);
			}
		}
	}

	public static BlockState wallBlock(RandomSource random) {
		return Build.mix(random, s(Blocks.DEEPSLATE_BRICKS), 6, s(Blocks.CRACKED_DEEPSLATE_BRICKS), 2, s(Blocks.DEEPSLATE_TILES), 2,
				s(Blocks.POLISHED_DEEPSLATE), 1);
	}

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos corner = corner(origin);
		// Kivájás, padló, mennyezet, külső fal, oszlopok
		for (int x = 0; x < SIZE; x++) {
			for (int z = 0; z < SIZE; z++) {
				BlockPos col = corner.offset(x, 0, z);
				set(level, col.below(), Build.mix(random, s(Blocks.DEEPSLATE_TILES), 4, s(Blocks.COBBLED_DEEPSLATE), 2, s(Blocks.CRACKED_DEEPSLATE_TILES), 1));
				set(level, col.above(HEIGHT), s(Blocks.DEEPSLATE_BRICKS));
				boolean outer = x == 0 || z == 0 || x == SIZE - 1 || z == SIZE - 1;
				boolean pillar = x % 3 == 0 && z % 3 == 0;
				for (int h = 0; h < HEIGHT; h++) {
					set(level, col.above(h), outer || pillar ? wallBlock(random) : s(Blocks.AIR));
				}
			}
		}
		boolean[][][] open = maze(random.nextLong());
		for (int i = 0; i < CELLS; i++) {
			for (int j = 0; j < CELLS; j++) {
				if (i < CELLS - 1) wall(level, corner, 0, i, j, open[0][i][j], random, Block.UPDATE_CLIENTS);
				if (j < CELLS - 1) wall(level, corner, 1, i, j, open[1][i][j], random, Block.UPDATE_CLIENTS);
				// Halvány lélek-lámpások, ritkán
				if (random.nextFloat() < 0.12F) {
					set(level, corner.offset(i * 3 + 1 + random.nextInt(2), HEIGHT - 1, j * 3 + 1 + random.nextInt(2)),
							Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
				} else if (random.nextFloat() < 0.08F) {
					set(level, corner.offset(i * 3 + 1, 0, j * 3 + 1), random.nextBoolean() ? s(Blocks.COBWEB) : Build.skull(false, random.nextInt(16)));
				}
			}
		}
		// A középső kamra: jelölő, láda, gyertyák
		set(level, origin.below(), s(Blocks.CHISELED_DEEPSLATE));
		chest(level, origin, Direction.NORTH, loot("chamber"), random, 0.6F);
		set(level, origin.offset(1, 0, 1), Build.id("black_candle").setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3)
				.setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
		// Akna a felszínre a (0,0) cellából, létrával
		BlockPos shaft = corner.offset(1, 0, 1);
		for (int h = 0; h < 90; h++) {
			BlockPos pos = shaft.above(HEIGHT + h);
			if (h > 2 && level.canSeeSkyFromBelowWater(pos) && level.getBlockState(pos).isAir()) break;
			set(level, pos, s(Blocks.AIR));
			set(level, pos.offset(-1, 0, 0), s(Blocks.DEEPSLATE_BRICKS));
			set(level, pos.offset(1, 0, 0), s(Blocks.DEEPSLATE_BRICKS));
			set(level, pos.offset(0, 0, -1), s(Blocks.DEEPSLATE_BRICKS));
			set(level, pos.offset(0, 0, 1), s(Blocks.DEEPSLATE_BRICKS));
			set(level, pos, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
		}
		for (int h = 0; h < HEIGHT; h++) set(level, shaft.above(h), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
		return true;
	}
}
