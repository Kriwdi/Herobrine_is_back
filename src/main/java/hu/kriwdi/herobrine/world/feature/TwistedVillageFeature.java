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
		int lean = index % 2 == 0 ? 1 : -1;
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				set(level, base.offset(dx, -1, dz), s(Blocks.COBBLESTONE));
				foundation(level, base.offset(dx, -2, dz), s(Blocks.COBBLESTONE));
				for (int h = 0; h <= 4; h++) {
					// Felfelé haladva egy blokkal elcsúszik: ferde ház
					int shift = h >= 3 ? lean : 0;
					BlockPos p = base.offset(dx + shift, h, dz);
					boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
					boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
					BlockState state;
					if (h == 4) state = Build.slab(Blocks.DARK_OAK_SLAB, false);
					else if (corner) state = s(Blocks.STRIPPED_BIRCH_LOG);
					else if (wall) state = h == 1 && (dx == 0 || dz == 0) ? hu.kriwdi.herobrine.world.Build.id("red_stained_glass_pane") : s(Blocks.BIRCH_PLANKS);
					else state = h == 0 ? s(Blocks.AIR) : s(Blocks.AIR);
					set(level, p, state);
				}
			}
		}
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) set(level, base.offset(dx, -1, dz), Math.abs(dx) < 3 && Math.abs(dz) < 3 ? s(Blocks.SPRUCE_PLANKS) : s(Blocks.COBBLESTONE));
		}
		// Ajtó (nyitva hagyva) az út felé
		BlockPos doorPos = base.relative(door, 3);
		set(level, doorPos, s(Blocks.DARK_OAK_DOOR).setValue(DoorBlock.FACING, door.getOpposite()).setValue(DoorBlock.OPEN, true)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		set(level, doorPos.above(), s(Blocks.DARK_OAK_DOOR).setValue(DoorBlock.FACING, door.getOpposite()).setValue(DoorBlock.OPEN, true)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		set(level, doorPos.above(2), s(Blocks.BIRCH_PLANKS));
		Build.bed(level, base.offset(-1, 0, door == Direction.SOUTH ? -2 : 2), door == Direction.SOUTH ? Direction.EAST : Direction.WEST, "white");
		set(level, base.offset(2, 0, door == Direction.SOUTH ? -2 : 2), s(Blocks.CRAFTING_TABLE));
		if (random.nextBoolean()) chest(level, base.offset(2, 0, 0), door.getOpposite(), loot("village"), random, 0.4F);
		set(level, base.offset(0, 3, 0), Build.lantern(true, true));
		spawn(level, ModEntities.TWISTED_VILLAGER, base.offset(0, 0, 0), random);
	}
}
