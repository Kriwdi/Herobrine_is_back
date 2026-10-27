package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Temető: kerítéssel körbevett sírkert sírkövekkel és sírfeliratokkal, középen kripta.
 * A kripta alatti teremben árnyék-spawner, láda, és egy erős őrző (hóhér vagy lovag).
 * Elveszett lelkek bolyonganak a sírok között.
 */
public class GraveyardFeature extends HeroFeature {
	private static final int R = 11;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, center, R, 4)) {
			return false;
		}
		int y = center.getY();
		// Talaj és kerítés
		for (int dx = -R; dx <= R; dx++) {
			for (int dz = -R; dz <= R; dz++) {
				int x = center.getX() + dx, z = center.getZ() + dz;
				BlockPos ground = new BlockPos(x, y - 1, z);
				foundation(level, ground, Blocks.DIRT.defaultBlockState());
				float roll = random.nextFloat();
				set(level, ground, roll < 0.35F ? Blocks.PODZOL.defaultBlockState()
						: roll < 0.6F ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
				clear(level, ground.above(), ground.above(5));
				boolean edge = Math.abs(dx) == R || Math.abs(dz) == R;
				if (edge && !(dz == R && Math.abs(dx) <= 1)) {
					set(level, ground.above(), Blocks.DARK_OAK_FENCE.defaultBlockState());
				} else if (!edge && random.nextFloat() < 0.04F) {
					set(level, ground.above(), Blocks.DEAD_BUSH.defaultBlockState());
				}
			}
		}
		// Sírok sorokban, a kriptát kihagyva
		int graveIndex = 0;
		for (int gx = -8; gx <= 8; gx += 4) {
			for (int gz = -8; gz <= 8; gz += 4) {
				if (Math.abs(gx) <= 4 && Math.abs(gz) <= 4) continue;
				if (random.nextFloat() < 0.2F) continue;
				grave(level, center.offset(gx, 0, gz), random, graveIndex++);
			}
		}
		crypt(level, center, random);
		for (int i = 0; i < 2 + random.nextInt(2); i++) {
			BlockPos pos = center.offset(random.nextInt(15) - 7, 1, random.nextInt(15) - 7);
			if (level.isEmptyBlock(pos)) spawn(level, ModEntities.LOST_SOUL, pos, random);
		}
		return true;
	}

	private void grave(WorldGenLevel level, BlockPos base, RandomSource random, int index) {
		// Sírdomb (2 blokk) és sírkő mögötte
		set(level, base.below(), Blocks.SOUL_SOIL.defaultBlockState());
		set(level, base.below().south(), Blocks.COARSE_DIRT.defaultBlockState());
		BlockPos stone = base.north();
		BlockState headstone = random.nextFloat() < 0.5F ? Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState()
				: Blocks.STONE_BRICK_WALL.defaultBlockState();
		set(level, stone, headstone);
		if (random.nextFloat() < 0.35F) {
			set(level, stone.above(), Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + random.nextInt(3)));
		}
		if (random.nextFloat() < 0.6F) {
			wallSign(level, base, Direction.SOUTH, "epitaph.herobrine_visszateres." + random.nextInt(12));
		}
	}

	private void crypt(WorldGenLevel level, BlockPos center, RandomSource random) {
		BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
		// Kripta épülete 5x5
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				for (int h = 0; h < 4; h++) {
					BlockPos pos = center.offset(dx, h, dz);
					if (h == 3) {
						set(level, pos, Blocks.STONE_BRICK_SLAB.defaultBlockState());
					} else if (wall) {
						float roll = random.nextFloat();
						set(level, pos, roll < 0.25F ? mossy : roll < 0.4F ? cracked : bricks);
					}
				}
				set(level, center.offset(dx, -1, dz), Blocks.POLISHED_ANDESITE.defaultBlockState());
			}
		}
		// Bejárat rácsos kapuval (délre)
		set(level, center.offset(0, 0, 2), Blocks.AIR.defaultBlockState());
		set(level, center.offset(0, 1, 2), Blocks.IRON_BARS.defaultBlockState());
		wallTorch(level, center.offset(0, 1, -1), Direction.SOUTH);
		// Lejárat
		int depth = 7;
		for (int d = 1; d <= depth; d++) {
			set(level, center.offset(0, -d, 0), Blocks.LADDER.defaultBlockState()
					.setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
			set(level, center.offset(0, -d, -1), bricks);
		}
		set(level, center.below(), Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
		// Földalatti terem 9x9
		BlockPos room = center.below(depth);
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				for (int dy = -1; dy <= 4; dy++) {
					BlockPos pos = room.offset(dx, dy, dz);
					boolean shell = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -1 || dy == 4;
					if (shell) {
						float roll = random.nextFloat();
						set(level, pos, roll < 0.25F ? mossy : roll < 0.4F ? cracked : bricks);
					} else if (!(dx == 0 && dz == 0)) {
						set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		// Létra újra végig (a terem mennyezete felülírta), mögötte tartófal
		for (int d = 1; d <= depth; d++) {
			set(level, center.offset(0, -d, -1), bricks);
			set(level, center.offset(0, -d, 0), Blocks.LADDER.defaultBlockState()
					.setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
		}
		// Koporsók, spawner, láda
		for (int sx = -1; sx <= 1; sx += 2) {
			set(level, room.offset(sx * 3, 0, -2), Blocks.DARK_OAK_SLAB.defaultBlockState());
			set(level, room.offset(sx * 3, 0, -1), Blocks.DARK_OAK_SLAB.defaultBlockState());
		}
		spawner(level, room.offset(0, 0, 3), ModEntities.SHADE, random);
		chest(level, room.offset(-3, 0, 3), Direction.NORTH, loot("crypt"), random, 1.0F);
		chest(level, room.offset(3, 0, 3), Direction.NORTH, loot("crypt"), random, 0.4F);
		wallTorch(level, room.offset(-3, 2, 0), Direction.EAST);
		wallTorch(level, room.offset(3, 2, 0), Direction.WEST);
		if (random.nextFloat() < 0.35F) {
			spawn(level, ModEntities.EXECUTIONER, room.offset(2, 0, 1), random);
		} else {
			spawn(level, ModEntities.KNIGHT, room.offset(2, 0, 1), random);
		}
	}
}
