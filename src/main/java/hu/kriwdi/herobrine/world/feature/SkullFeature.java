package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A Koponya (Netherben): hatalmas csontkoponya izzó szemgödrökkel. Nyitott állkapcsán át lehet bejutni;
 * odabent kisebb kincsek vannak, de aki onnan lop, azt Herobrine különösen megharagszik rá.
 */
public class SkullFeature extends HeroFeature {
	private static final double RX = 9.0, RY = 8.0, RZ = 9.5;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = netherFloor(level, origin, 17);
		if (c == null) return false;
		BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
		BlockState calcite = Blocks.CALCITE.defaultBlockState();
		BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		// Facing: a koponya mindig délnek (z+) néz
		BlockPos center = c.above(9);

		// Koponyakupola: ellipszoid héj, belül üres
		for (int dx = -10; dx <= 10; dx++) {
			for (int dy = -9; dy <= 9; dy++) {
				for (int dz = -11; dz <= 11; dz++) {
					double e = (dx * dx) / (RX * RX) + (dy * dy) / (RY * RY) + (dz * dz) / (RZ * RZ);
					BlockPos pos = center.offset(dx, dy, dz);
					if (pos.getY() < c.getY()) continue;
					if (e <= 1.0 && e >= 0.72) {
						float roll = random.nextFloat();
						set(level, pos, roll < 0.12F ? calcite : roll < 0.16F ? quartz : bone);
					} else if (e < 0.72) {
						set(level, pos, air);
					}
				}
			}
		}
		// Padló és alap
		for (int dx = -9; dx <= 9; dx++) {
			for (int dz = -10; dz <= 10; dz++) {
				double e = (dx * dx) / (RX * RX) + (dz * dz) / (RZ * RZ);
				if (e > 1.0) continue;
				BlockPos floor = c.offset(dx, -1, dz);
				set(level, floor, random.nextFloat() < 0.6F ? Blocks.SOUL_SOIL.defaultBlockState() : Blocks.SOUL_SAND.defaultBlockState());
				foundation(level, floor.below(), Blocks.BLACKSTONE.defaultBlockState());
			}
		}
		// Szemgödrök: lyuk a héjon, mögöttük izzó fény
		for (int side = -1; side <= 1; side += 2) {
			BlockPos eye = center.offset(side * 4, 1, 0);
			for (int dx = -3; dx <= 3; dx++) {
				for (int dy = -3; dy <= 3; dy++) {
					if (dx * dx + dy * dy > 6) continue;
					for (int dz = 5; dz <= 11; dz++) {
						BlockPos pos = eye.offset(dx, dy, dz);
						double e = Math.pow(pos.getX() - center.getX(), 2) / (RX * RX) + Math.pow(pos.getY() - center.getY(), 2) / (RY * RY)
								+ Math.pow(pos.getZ() - center.getZ(), 2) / (RZ * RZ);
						if (e >= 0.72) set(level, pos, air);
					}
				}
			}
			// izzó szemek a gödrök mélyén
			BlockPos glow = eye.offset(0, 0, 6);
			set(level, glow, Blocks.SHROOMLIGHT.defaultBlockState());
			set(level, glow.offset(side, 0, 0), Blocks.MAGMA_BLOCK.defaultBlockState());
			set(level, glow.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
			set(level, glow.north(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
		}
		// Orrüreg
		for (int dy = 0; dy <= 2; dy++) {
			for (int dx = -(2 - dy); dx <= 2 - dy; dx++) {
				for (int dz = 6; dz <= 11; dz++) {
					BlockPos pos = center.offset(dx, -2 - dy + 2, dz).below(dy == 0 ? 0 : 0);
					if (pos.getY() > center.getY() - 1) continue;
					double e = Math.pow(dx, 2) / (RX * RX) + Math.pow(pos.getY() - center.getY(), 2) / (RY * RY) + Math.pow(dz, 2) / (RZ * RZ);
					if (e >= 0.72) set(level, pos, air);
				}
			}
		}
		// Felső fogsor és nyitott száj (bejárat)
		int mouthY = c.getY() + 1;
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = 6; dz <= 11; dz++) {
				for (int dy = 0; dy <= 2; dy++) {
					BlockPos pos = new BlockPos(c.getX() + dx, mouthY + dy, c.getZ() + dz);
					if (Math.abs(dx) <= 2 && dy <= 1) set(level, pos, air);
				}
			}
			BlockPos tooth = new BlockPos(c.getX() + dx, mouthY + 2, c.getZ() + 9);
			if (dx % 2 == 0) set(level, tooth, quartz);
		}
		// Alsó állkapocs kinyúlva, fogakkal
		BlockState pillar = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
		for (int dx = -5; dx <= 5; dx++) {
			for (int dz = 7; dz <= 13; dz++) {
				if (Math.abs(dx) == 5 && dz > 11) continue;
				set(level, new BlockPos(c.getX() + dx, c.getY() - 1, c.getZ() + dz), pillar);
				foundation(level, new BlockPos(c.getX() + dx, c.getY() - 2, c.getZ() + dz), Blocks.BLACKSTONE.defaultBlockState());
			}
			if (dx % 2 != 0 && Math.abs(dx) <= 4) {
				set(level, new BlockPos(c.getX() + dx, c.getY(), c.getZ() + 12), quartz);
			}
		}
		// Bent: lélektűz, csontok, pókháló, kincsek, őrök
		for (int side = -1; side <= 1; side += 2) {
			BlockPos brazier = c.offset(side * 5, 0, -2);
			set(level, brazier, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
			set(level, brazier.above(), Blocks.SOUL_SOIL.defaultBlockState());
			set(level, brazier.above(2), Blocks.SOUL_FIRE.defaultBlockState());
		}
		for (int i = 0; i < 10; i++) {
			BlockPos pos = c.offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6);
			if (level.isEmptyBlock(pos)) set(level, pos, random.nextBoolean() ? Blocks.BONE_BLOCK.defaultBlockState() : Blocks.COBWEB.defaultBlockState());
		}
		for (int i = 0; i < 6; i++) {
			BlockPos pos = center.offset(random.nextInt(11) - 5, random.nextInt(4) + 2, random.nextInt(11) - 5);
			if (level.isEmptyBlock(pos)) set(level, pos, Blocks.COBWEB.defaultBlockState());
		}
		chest(level, c.offset(0, 0, -7), Direction.SOUTH, loot("skull"), random, 0.4F);
		chest(level, c.offset(-6, 0, 2), Direction.EAST, loot("skull"), random, 0.2F);
		if (random.nextBoolean()) chest(level, c.offset(6, 0, 2), Direction.WEST, loot("skull"), random, 0.2F);
		set(level, c.offset(0, 0, -5), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 0));
		spawner(level, c.offset(0, 0, 0), Compat.vanillaEntity("wither_skeleton"), random);
		spawn(level, ModEntities.CULTIST, c.offset(-3, 0, 4), random);
		spawn(level, ModEntities.ASH_CRAWLER, c.offset(3, 0, -3), random);
		return true;
	}
}
