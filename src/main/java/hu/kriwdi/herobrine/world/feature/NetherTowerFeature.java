package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Herobrine tornya a Netherben: üreges feketekő torony, hívekkel és értékes ládával.
 * (Későbbi szakaszban itt lehet ritkán megtalálni a boss arénához vezető térképet.)
 */
public class NetherTowerFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = netherFloor(level, origin, 10);
		if (base == null) {
			return false;
		}
		int height = 10;
		while (height < 18 && level.isEmptyBlock(base.above(height + 2))) {
			height++;
		}
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
		BlockState netherBricks = Blocks.NETHER_BRICKS.defaultBlockState();
		Direction doorSide = Direction.Plane.HORIZONTAL.getRandomDirection(random);

		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				BlockPos floor = base.offset(dx, -1, dz);
				foundation(level, floor, netherBricks);
				boolean wallX = Math.abs(dx) == 3, wallZ = Math.abs(dz) == 3;
				for (int h = 0; h < height; h++) {
					BlockPos pos = base.offset(dx, h, dz);
					if (wallX && wallZ) {
						set(level, pos, netherBricks);
					} else if (wallX || wallZ) {
						boolean window = h % 5 == 3 && (dx == 0 || dz == 0);
						if (window) {
							set(level, pos, Blocks.IRON_BARS.defaultBlockState());
						} else {
							float roll = random.nextFloat();
							set(level, pos, roll < 0.2F ? cracked : roll < 0.25F ? gilded : bricks);
						}
					} else {
						set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
				// Belső padló
				if (!wallX && !wallZ) {
					set(level, floor, Blocks.SOUL_SOIL.defaultBlockState());
				}
			}
		}
		// Közbülső emelet
		int mid = height / 2;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (dx == 2 && dz == 2) continue; // lyuk a lépcsőnek
				set(level, base.offset(dx, mid, dz), bricks);
			}
		}
		for (int h = 0; h < mid; h++) {
			set(level, base.offset(2, h, 2), Blocks.IRON_CHAIN.defaultBlockState());
		}
		// Bejárat
		BlockPos door = base.relative(doorSide, 3);
		clear(level, door, door.above());
		// Tető: oromzat, arany sarkok, középen tűz
		BlockPos roof = base.above(height);
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				set(level, roof.offset(dx, -1, dz), bricks);
				if ((Math.abs(dx) == 3 || Math.abs(dz) == 3) && (dx + dz) % 2 == 0) {
					set(level, roof.offset(dx, 0, dz), bricks);
				}
			}
		}
		for (int sx = -3; sx <= 3; sx += 6) {
			for (int sz = -3; sz <= 3; sz += 6) {
				set(level, roof.offset(sx, 0, sz), Blocks.GOLD_BLOCK.defaultBlockState());
				redstoneTorch(level, roof.offset(sx, 1, sz));
			}
		}
		set(level, roof.below(), Blocks.NETHERRACK.defaultBlockState());
		fire(level, roof);
		// Lélektűz lent
		set(level, base.offset(-2, -1, -2), Blocks.SOUL_SOIL.defaultBlockState());
		set(level, base.offset(-2, 0, -2), Blocks.SOUL_FIRE.defaultBlockState());

		chest(level, base.offset(0, 0, 0).relative(doorSide.getOpposite(), 2), doorSide, loot("nether_tower"), random, 0.7F);
		if (random.nextBoolean()) {
			chest(level, base.offset(-1, mid + 1, 1), Direction.EAST, loot("nether_tower"), random, 0.3F);
		}
		cultists(level, base, 2 + random.nextInt(3), 2, random);
		return true;
	}
}
