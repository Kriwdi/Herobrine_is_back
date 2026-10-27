package hu.kriwdi.herobrine.world.feature.end;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Törött chunk (End): egy kiszakított, lebegő darab a felszíni világból — kő és ércek, föld, fű, egy fa, egy kis tó,
 * egy félig összedőlt fészer ládával. Az oldalai néhol "hiányzó textúrák" (magenta-fekete), egyes oszlopai hiányoznak.
 */
public class BrokenChunkFeature extends HeroFeature {
	private static final int H = 4;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		int top = surface(level, origin.getX(), origin.getZ());
		int ground = EndFeatures.endGround(level, origin.getX(), origin.getZ(), top);
		int y = (ground < 0 ? Math.max(top, 60) : ground) + 10 + random.nextInt(8);
		BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
		for (int dx = -H; dx <= H; dx++) {
			for (int dz = -H; dz <= H; dz++) {
				boolean edge = Math.abs(dx) == H || Math.abs(dz) == H;
				// hiányzó oszlopok (lyukak a darabban)
				if (edge && random.nextFloat() < 0.12F) continue;
				for (int dy = -8; dy <= 0; dy++) {
					BlockPos pos = c.offset(dx, dy, dz);
					BlockState state;
					if (dy == 0) state = s(Blocks.GRASS_BLOCK);
					else if (dy >= -2) state = s(Blocks.DIRT);
					else state = Build.mix(random, s(Blocks.STONE), 12, s(Blocks.COAL_ORE), 1, s(Blocks.IRON_ORE), 1, s(Blocks.GRAVEL), 1, s(Blocks.ANDESITE), 1);
					// az alja szabálytalan, mintha kitépték volna
					if (dy < -5 && random.nextFloat() < 0.25F * (-5 - dy)) continue;
					boolean side = edge || dy == -8;
					if (side && random.nextFloat() < 0.15F) state = EndFeatures.checker(dx + dz, dy);
					set(level, pos, state);
				}
				clear(level, c.offset(dx, 1, dz), c.offset(dx, 8, dz));
			}
		}
		// Kis tó
		for (int dx = 1; dx <= 2; dx++) {
			for (int dz = 1; dz <= 2; dz++) set(level, c.offset(dx, 0, dz), s(Blocks.WATER));
		}
		// Fa
		BlockPos tree = c.offset(-2, 1, -2);
		for (int h = 0; h < 4; h++) set(level, tree.above(h), Build.axis(Blocks.OAK_LOG, Direction.Axis.Y));
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = 2; dy <= 4; dy++) {
					if (Math.abs(dx) + Math.abs(dz) + (dy == 4 ? 2 : 0) > 3) continue;
					BlockPos leaf = tree.offset(dx, dy, dz);
					if (level.isEmptyBlock(leaf) && Math.abs(leaf.getX() - c.getX()) <= H && Math.abs(leaf.getZ() - c.getZ()) <= H) {
						set(level, leaf, s(Blocks.OAK_LEAVES).setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
					}
				}
			}
		}
		// Félig összedőlt fészer ládával
		BlockPos shed = c.offset(2, 1, -2);
		for (int h = 0; h < 3; h++) set(level, shed.above(h), Build.axis(Blocks.OAK_LOG, Direction.Axis.Y));
		set(level, shed.west(), s(Blocks.OAK_PLANKS));
		set(level, shed.west().above(), s(Blocks.OAK_PLANKS));
		set(level, shed.south(), s(Blocks.OAK_PLANKS));
		set(level, shed.above(3), Build.slab(Blocks.OAK_SLAB, false));
		set(level, shed.west().above(2), Build.slab(Blocks.OAK_SLAB, false));
		chest(level, shed.west().south(), Direction.SOUTH, loot("camp"), random, 0.3F);
		set(level, c.offset(0, 1, 2), s(Blocks.TORCH));
		set(level, c.offset(-1, 1, 1), random.nextBoolean() ? s(Blocks.POPPY) : s(Blocks.DANDELION));
		return true;
	}
}
