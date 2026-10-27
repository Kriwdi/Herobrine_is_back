package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Herobrine-falu: kihalt, romos házak egy aranyozott kút körül.
 * A lakói Herobrine hívei.
 */
public class VillageFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, center, 12, 4)) {
			return false;
		}
		well(level, center, random);
		paths(level, center, random);

		Direction[] dirs = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
		int houses = 3 + random.nextInt(2);
		int chests = 0;
		for (int i = 0; i < houses; i++) {
			Direction dir = dirs[i];
			Direction side = dir.getClockWise();
			int offset = random.nextInt(5) - 2;
			BlockPos houseCenter = center.relative(dir, 10).relative(side, offset);
			boolean chest = chests < 2 && random.nextFloat() < 0.6F;
			if (house(level, houseCenter, dir.getOpposite(), random, chest)) {
				if (chest) chests++;
			}
		}
		// Lámpaoszlopok: kerítés redstone fáklyával
		for (int i = 0; i < 4; i++) {
			int x = center.getX() + random.nextInt(17) - 8;
			int z = center.getZ() + random.nextInt(17) - 8;
			if (Math.abs(x - center.getX()) <= 3 && Math.abs(z - center.getZ()) <= 3) continue;
			BlockPos post = new BlockPos(x, surface(level, x, z), z);
			if (!level.isEmptyBlock(post)) continue;
			set(level, post, Blocks.DARK_OAK_FENCE.defaultBlockState());
			set(level, post.above(), Blocks.DARK_OAK_FENCE.defaultBlockState());
			redstoneTorch(level, post.above(2));
		}
		cultists(level, center, 3 + random.nextInt(3), 7, random);
		sign(level, center.offset(3, 0, 3), 6, "sign.herobrine_visszateres.village.1", "sign.herobrine_visszateres.village.2");
		return true;
	}

	private void well(WorldGenLevel level, BlockPos center, RandomSource random) {
		BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos pos = center.offset(dx, -1, dz);
				boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
				foundation(level, pos.below(), bricks);
				clear(level, pos.above(), pos.above(4));
				if (rim) {
					set(level, pos, bricks);
					set(level, pos.above(), corner ? Blocks.GOLD_BLOCK.defaultBlockState() : pick(random, bricks, mossy, 0.4F));
				} else {
					set(level, pos, Blocks.WATER.defaultBlockState());
				}
			}
		}
		// Középen netherrack oszlop örök tűzzel
		set(level, center.below(), Blocks.NETHERRACK.defaultBlockState());
		set(level, center, Blocks.NETHERRACK.defaultBlockState());
		fire(level, center.above());
		// Sarokoszlopok és tető
		for (int sx = -2; sx <= 2; sx += 4) {
			for (int sz = -2; sz <= 2; sz += 4) {
				set(level, center.offset(sx, 1, sz), Blocks.DARK_OAK_FENCE.defaultBlockState());
				set(level, center.offset(sx, 2, sz), Blocks.DARK_OAK_FENCE.defaultBlockState());
			}
		}
		BlockState slab = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (random.nextFloat() < 0.75F) {
					set(level, center.offset(dx, 3, dz), slab);
				}
			}
		}
	}

	private void paths(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			for (int i = 3; i <= 8; i++) {
				BlockPos column = center.relative(dir, i);
				int y = surface(level, column.getX(), column.getZ()) - 1;
				BlockPos ground = new BlockPos(column.getX(), y, column.getZ());
				if (!level.getFluidState(ground).isEmpty()) continue;
				set(level, ground, random.nextFloat() < 0.6F ? Blocks.GRAVEL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
			}
		}
	}

	/** Romos ház 5x5 alapon. Az ajtónyílás a kút felé néz. */
	private boolean house(WorldGenLevel level, BlockPos houseCenter, Direction doorSide, RandomSource random, boolean withChest) {
		int y = surface(level, houseCenter.getX(), houseCenter.getZ());
		BlockPos base = new BlockPos(houseCenter.getX(), y, houseCenter.getZ());
		if (!level.getFluidState(base.below()).isEmpty()) {
			return false;
		}
		BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
		BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
		BlockState planks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();
		int wallHeight = 3;

		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos floor = base.offset(dx, -1, dz);
				foundation(level, floor, pick(random, cobble, mossy, 0.3F));
				clear(level, floor.above(), floor.above(wallHeight + 2));
				boolean edgeX = Math.abs(dx) == 2, edgeZ = Math.abs(dz) == 2;
				if (!edgeX && !edgeZ) continue;
				for (int h = 0; h < wallHeight; h++) {
					BlockPos pos = floor.above(h + 1);
					if (edgeX && edgeZ) {
						set(level, pos, log);
					} else if (random.nextFloat() < 0.18F && h > 0) {
						// lyukak a falon (romos)
						continue;
					} else {
						set(level, pos, h == 0 ? pick(random, cobble, mossy, 0.3F) : planks);
					}
				}
			}
		}
		// Ajtónyílás
		BlockPos door = base.relative(doorSide, 2);
		clear(level, door, door.above());
		// Félig beszakadt tető
		BlockState slab = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (random.nextFloat() < 0.6F) {
					set(level, base.offset(dx, wallHeight, dz), slab);
				}
			}
		}
		// Berendezés
		wallTorch(level, base.relative(doorSide.getOpposite(), 1).above(1), doorSide);
		if (random.nextBoolean()) {
			set(level, base.offset(1, 2, 1), Blocks.COBWEB.defaultBlockState());
		}
		if (random.nextFloat() < 0.4F) {
			set(level, base.offset(-1, 0, -1), Blocks.SKELETON_SKULL.defaultBlockState());
		}
		if (withChest) {
			BlockPos chestPos = base.relative(doorSide.getOpposite(), 1).relative(doorSide.getClockWise(), 1);
			chest(level, chestPos, doorSide, loot("village"), random, 0.8F);
		}
		return true;
	}
}
