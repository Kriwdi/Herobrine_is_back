package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Magányos sír: kis dombon álló kőkereszt, rozsdás vasrácsos kerítéssel, hervadt koszorúval,
 * gyertyákkal és egy lámpással. A sírhalom alatt korhadt koporsó, benne néha egy láda.
 */
public class CrossFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 4, 2)) {
			return false;
		}
		Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Direction side = front.getClockWise();
		boolean dark = random.nextFloat() < 0.35F;
		BlockState stone = dark ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(Blocks.STONE_BRICKS);
		Block stairs = dark ? Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
		BlockState wall = dark ? s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) : s(Blocks.STONE_BRICK_WALL);

		// 1) Domb: középen magasabb, a szélén lankás
		for (int a = -4; a <= 4; a++) {
			for (int b = -1; b <= 5; b++) {
				BlockPos column = base.relative(side, a).relative(front, b);
				int y = surface(level, column.getX(), column.getZ());
				BlockPos ground = new BlockPos(column.getX(), y - 1, column.getZ());
				if (!level.getFluidState(ground).isEmpty()) continue;
				set(level, ground, Build.deadGround(random));
				clear(level, ground.above(), ground.above(5));
			}
		}

		// 2) Sírhalom előtte (1x3) és a sírlap
		for (int b = 1; b <= 3; b++) {
			BlockPos mound = base.relative(front, b);
			set(level, mound.below(), s(Blocks.ROOTED_DIRT));
			set(level, mound, b == 1 ? Build.slab(dark ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB, false) : s(Blocks.MOSS_CARPET));
		}

		// A sírhalom kőszegélye
		for (int b = 1; b <= 3; b++) {
			for (int k = -1; k <= 1; k += 2) {
				BlockPos edge = base.relative(front, b).relative(side, k);
				set(level, edge, Build.slab(dark ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.MOSSY_STONE_BRICK_SLAB, false));
			}
		}
		// 3) A kereszt: talapzat lépcsőkkel, magas szár, karok lépcső-végekkel
		Build.foundation(level, base.below(), stone);
		set(level, base, s(dark ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.CHISELED_STONE_BRICKS));
		set(level, base.relative(side), Build.stair(stairs, side.getOpposite(), false));
		set(level, base.relative(side.getOpposite()), Build.stair(stairs, side, false));
		set(level, base.relative(front.getOpposite()), Build.stair(stairs, front, false));
		int height = 5 + random.nextInt(2);
		for (int h = 1; h <= height; h++) {
			set(level, base.above(h), h == height - 2 ? s(Blocks.CRYING_OBSIDIAN) : stone);
		}
		BlockPos arms = base.above(height - 2);
		set(level, arms.relative(side), stone);
		set(level, arms.relative(side.getOpposite()), stone);
		set(level, arms.relative(side, 2), Build.stair(stairs, side.getOpposite(), false));
		set(level, arms.relative(side.getOpposite(), 2), Build.stair(stairs, side, false));
		set(level, base.above(height + 1), wall);
		// Kelta gyűrű a karok kereszteződése körül, és egy második, alacsonyabb talapzatfok
		for (int k = -1; k <= 1; k += 2) {
			Direction toShaft = k > 0 ? side.getOpposite() : side;
			set(level, arms.relative(side, k).above(), Build.stair(stairs, toShaft, false));
			set(level, arms.relative(side, k).below(), Build.stair(stairs, toShaft, true));
		}
		set(level, arms.relative(front), s(dark ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.CHISELED_STONE_BRICKS));
		set(level, arms.relative(front.getOpposite()), s(dark ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.CHISELED_STONE_BRICKS));
		for (int a = -1; a <= 1; a += 2) {
			set(level, base.relative(side, a).relative(front.getOpposite()), Build.stair(stairs, front, false));
			set(level, base.relative(side, a * 2), Build.slab(dark ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB, false));
		}
		redstoneTorch(level, base.above(height + 2));
		redstoneTorch(level, arms.relative(side).above());
		redstoneTorch(level, arms.relative(side.getOpposite()).above());

		// 4) Hervadt koszorú a kereszt előtt: halott bokrok és egy szál fonnyadt rózsa
		set(level, base.relative(front).above(), s(Blocks.POTTED_DEAD_BUSH));
		if (random.nextBoolean()) set(level, base.relative(front, 3).relative(side, 2), s(Blocks.POTTED_WITHER_ROSE));

		// 5) Gyertyák és koponya a talapzatnál
		set(level, base.relative(side).relative(front), Build.candles("white", 1 + random.nextInt(3), true));
		set(level, base.relative(side.getOpposite()).relative(front), Build.candles("black", 1 + random.nextInt(3), random.nextBoolean()));
		if (random.nextFloat() < 0.5F) {
			set(level, base.relative(front, 4).relative(side, 2), Build.skull(false, random.nextInt(16)));
		}

		// 6) Rozsdás vasrács kerítés, itt-ott kidőlve, sarkokban kőoszlop
		for (int a = -3; a <= 3; a++) {
			for (int b = -1; b <= 5; b++) {
				boolean edge = Math.abs(a) == 3 || b == -1 || b == 5;
				if (!edge) continue;
				BlockPos pos = base.relative(side, a).relative(front, b);
				int y = surface(level, pos.getX(), pos.getZ());
				pos = new BlockPos(pos.getX(), y, pos.getZ());
				boolean corner = Math.abs(a) == 3 && (b == -1 || b == 5);
				if (corner) {
					set(level, pos, wall);
					set(level, pos.above(), wall);
					if (random.nextFloat() < 0.5F) set(level, pos.above(2), Build.lantern(random.nextBoolean(), false));
				} else if (b == 5 && a == 0) {
					set(level, pos, Build.facing(Blocks.DARK_OAK_FENCE_GATE, front).setValue(net.minecraft.world.level.block.FenceGateBlock.OPEN, random.nextBoolean()));
					continue; // bejárat
				} else if (random.nextFloat() < 0.8F) {
					set(level, pos, s(Blocks.IRON_BARS));
				}
			}
		}

		// 7) Lámpás-oszlop a bejáratnál
		BlockPos post = base.relative(front, 6).relative(side, 1);
		int py = surface(level, post.getX(), post.getZ());
		post = new BlockPos(post.getX(), py, post.getZ());
		set(level, post, s(Blocks.DARK_OAK_FENCE));
		set(level, post.above(), s(Blocks.DARK_OAK_FENCE));
		set(level, post.above(2), s(Blocks.DARK_OAK_FENCE));
		set(level, post.above(2).relative(side.getOpposite()), s(Blocks.DARK_OAK_FENCE));
		set(level, post.above(1).relative(side.getOpposite()), Build.lantern(false, true));

		// 8) A koporsó a sírhalom alatt
		BlockPos coffin = base.relative(front, 1).below(3);
		for (int b = 0; b < 3; b++) {
			BlockPos pos = coffin.relative(front, b);
			set(level, pos.below(), s(Blocks.SPRUCE_PLANKS));
			set(level, pos, s(Blocks.AIR));
			set(level, pos.relative(side), s(Blocks.SPRUCE_PLANKS));
			set(level, pos.relative(side.getOpposite()), s(Blocks.SPRUCE_PLANKS));
			set(level, pos.above(), s(Blocks.SPRUCE_PLANKS));
		}
		set(level, coffin.relative(front.getOpposite()), s(Blocks.SPRUCE_PLANKS));
		set(level, coffin.relative(front, 3), s(Blocks.SPRUCE_PLANKS));
		set(level, coffin, Build.skull(false, front.get2DDataValue() * 4));
		set(level, coffin.relative(front), s(Blocks.BONE_BLOCK));
		if (random.nextFloat() < 0.4F) {
			chest(level, coffin.relative(front, 2), front.getOpposite(), loot("shrine"), random, 0.7F);
		}

		int rotation = front.get2DDataValue() * 4;
		sign(level, base.relative(front, 4), rotation, "sign.herobrine.grave.1", "sign.herobrine.grave.2", "sign.herobrine.grave.3");
		if (Compat.CHAIN != null && random.nextFloat() < 0.4F) {
			// lánc a kereszt karján, ami valaha tartott valamit
			set(level, arms.relative(side, 2).below(), Compat.CHAIN);
		}
		return true;
	}
}
