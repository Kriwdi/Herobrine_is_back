package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Torz falu: első ránézésre kis tanya, négy házzal és egy kúttal. Közelebbről minden kicsit rossz:
 * a kút száraz és fekete, a házak ferdék, az ablakok vörösek, és a lakók szeme fehér.
 */
public class TwistedVillageFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		int y = surface(level, origin.getX(), origin.getZ());
		BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
		if (!flatEnough(level, c, 12, 4)) return false;
		// Utak: halványszürke kavics kereszt
		for (int i = -13; i <= 13; i++) {
			for (int w = -1; w <= 1; w++) {
				path(level, c.offset(i, 0, w), random);
				path(level, c.offset(w, 0, i), random);
			}
		}
		// Száraz, fekete kút
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos p = c.offset(dx, 0, dz);
				boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				if (rim) {
					set(level, p, Build.mix(random, s(Blocks.MOSSY_COBBLESTONE), 2, s(Blocks.COBBLESTONE), 3, s(Blocks.BLACKSTONE), 1));
					set(level, p.below(), s(Blocks.COBBLESTONE));
				} else {
					for (int d = 0; d < 6; d++) set(level, p.below(d), s(Blocks.AIR));
					set(level, p.below(6), hu.kriwdi.herobrine.world.Build.id("black_concrete"));
				}
			}
		}
		for (int[] k : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
			set(level, c.offset(k[0], 1, k[1]), s(Blocks.DARK_OAK_FENCE));
			set(level, c.offset(k[0], 2, k[1]), s(Blocks.DARK_OAK_FENCE));
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) set(level, c.offset(dx, 3, dz), Build.slab(Blocks.DARK_OAK_SLAB, false));
		}
		set(level, c.above(2), Build.lantern(true, true));
		// Négy ferde ház
		int house = 0;
		for (int[] q : new int[][]{{-9, -9}, {9, -9}, {-9, 9}, {9, 9}}) {
			Direction door = q[1] < 0 ? Direction.SOUTH : Direction.NORTH;
			house(level, c.offset(q[0], 0, q[1]), door, random, house++);
		}
		spawn(level, ModEntities.TWISTED_VILLAGER, c.offset(3, 1, 3), random);
		return true;
	}

	private void path(WorldGenLevel level, BlockPos top, RandomSource random) {
		int y = surface(level, top.getX(), top.getZ()) - 1;
		BlockPos p = new BlockPos(top.getX(), y, top.getZ());
		set(level, p, Build.mix(random, s(Blocks.GRAVEL), 3, hu.kriwdi.herobrine.world.Build.id("light_gray_concrete_powder"), 2, s(Blocks.COARSE_DIRT), 1));
	}

	private void house(WorldGenLevel level, BlockPos center, Direction door, RandomSource random, int index) {
		int y = surface(level, center.getX(), center.getZ());
		BlockPos base = new BlockPos(center.getX(), y, center.getZ());
		hu.kriwdi.herobrine.world.Cottages.build(level, base, door, random, hu.kriwdi.herobrine.world.Cottages.Style.TWISTED, loot("village"), 0.5F);
		spawn(level, ModEntities.TWISTED_VILLAGER, base.above(), random);
	}
}
