package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lélekbörtön (Nether): feketekő épület rácsos cellákkal, bennük elveszett lelkek.
 * Herobrine lovagjai őrzik.
 */
public class SoulPrisonFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = netherFloor(level, origin, 7);
		if (base == null) {
			return false;
		}
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState bars = Blocks.IRON_BARS.defaultBlockState();
		int r = 5, height = 5;
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				BlockPos floor = base.offset(dx, -1, dz);
				foundation(level, floor, Blocks.BLACKSTONE.defaultBlockState());
				set(level, floor, Blocks.SOUL_SOIL.defaultBlockState());
				boolean wall = Math.abs(dx) == r || Math.abs(dz) == r;
				for (int h = 0; h <= height; h++) {
					BlockPos pos = base.offset(dx, h, dz);
					if (h == height) {
						set(level, pos, bricks);
					} else if (wall) {
						set(level, pos, random.nextFloat() < 0.2F ? cracked : bricks);
					} else {
						set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		// Bejárat
		set(level, base.offset(0, 0, r), Blocks.AIR.defaultBlockState());
		set(level, base.offset(0, 1, r), Blocks.AIR.defaultBlockState());
		// Négy cella a sarkokban, rácsokkal
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				for (int h = 0; h < height; h++) {
					for (int k = 2; k <= 4; k++) {
						set(level, base.offset(sx * 2, h, sz * k), bars);
						set(level, base.offset(sx * k, h, sz * 2), bars);
					}
				}
				spawn(level, ModEntities.LOST_SOUL, base.offset(sx * 3, 1, sz * 3), random);
			}
		}
		// Középen lélek-lámpás, láda, őrök
		set(level, base.above(height - 1), Blocks.SOUL_LANTERN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
		chest(level, base.offset(0, 0, -1), Direction.SOUTH, loot("prison"), random, 0.6F);
		spawn(level, ModEntities.KNIGHT, base.offset(1, 0, 1), random);
		if (random.nextBoolean()) {
			spawn(level, ModEntities.KNIGHT, base.offset(-1, 0, 2), random);
		}
		return true;
	}
}
