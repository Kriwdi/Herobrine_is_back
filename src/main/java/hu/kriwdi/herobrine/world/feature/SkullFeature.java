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
						// Összefüggő, kifakult foltok (nem blokkonkénti szórás) és a koponyavarrat a tetőn
						double patch = hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain.noise(pos.getX() + pos.getY() * 3, pos.getZ() - pos.getY() * 2, 4.0, 7);
						boolean suture = dy > 4 && dz < 4 && Math.abs(dx - (int) Math.round(Math.sin(dz * 0.9) * 1.2)) == 0;
						set(level, pos, suture ? Blocks.SMOOTH_BASALT.defaultBlockState() : patch > 0.74 ? calcite : bone);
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
		// Szemöldökív: a szemgödrök fölött előreugró csontperem, a pofacsont a gödrök alatt
		for (int dx = -7; dx <= 7; dx++) {
			if (Math.abs(dx) < 1) continue;
			int zf = surfaceZ(center, dx, 4);
			if (zf > 0) set(level, center.offset(dx, 4, zf + 1), hu.kriwdi.herobrine.world.Build.stair(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH, true));
			int zc = surfaceZ(center, dx, -2);
			if (Math.abs(dx) >= 3 && Math.abs(dx) <= 7 && zc > 0) set(level, center.offset(dx, -2, zc + 1), hu.kriwdi.herobrine.world.Build.stair(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH, false));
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
		embellish(level, c, center, random);
		return true;
	}

	/** Szarvak a koponya tetején, csontcsillár a kupola alatt, koponyahalom a kincs körül. */
	private void embellish(WorldGenLevel level, BlockPos c, BlockPos center, RandomSource random) {
		// Görbe szarvak (feketekő-bazalt), kifelé és felfelé hajlanak
		for (int side = -1; side <= 1; side += 2) {
			BlockPos horn = center.offset(side * 6, 5, -2);
			for (int i = 0; i < 7; i++) {
				BlockPos pos = horn.offset(side * (i / 2), i, i > 4 ? -(i - 4) : 0);
				set(level, pos, i < 3 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState()
						: i < 6 ? hu.kriwdi.herobrine.world.Build.axis(Blocks.BASALT, net.minecraft.core.Direction.Axis.Y)
						: Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
				if (i < 4) set(level, pos.relative(side > 0 ? Direction.EAST : Direction.WEST), Blocks.BLACKSTONE.defaultBlockState());
			}
		}
		// Csontcsillár: lánc a kupola tetejéről, csontkereszt, a végein lélek-lámpások
		BlockPos hang = center.above(5);
		for (int i = 0; i < 3; i++) set(level, hang.below(i), Compat.CHAIN);
		BlockPos hub = hang.below(3);
		set(level, hub, Blocks.BONE_BLOCK.defaultBlockState());
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			set(level, hub.relative(dir), hu.kriwdi.herobrine.world.Build.axis(Blocks.BONE_BLOCK, dir.getAxis()));
			set(level, hub.relative(dir, 2).below(), hu.kriwdi.herobrine.world.Build.lantern(true, true));
			set(level, hub.relative(dir, 2), hu.kriwdi.herobrine.world.Build.axis(Blocks.BONE_BLOCK, dir.getAxis()));
		}
		set(level, hub.below(), hu.kriwdi.herobrine.world.Build.skull(true, 0));
		// Koponyahalom a főláda körül
		BlockPos treasure = c.offset(0, 0, -7);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos pos = treasure.offset(dx, 0, dz);
				if ((dx == 0 && dz == 0) || !level.isEmptyBlock(pos)) continue;
				if (random.nextFloat() < 0.6F) set(level, pos, hu.kriwdi.herobrine.world.Build.skull(random.nextFloat() < 0.15F, random.nextInt(16)));
			}
		}
		set(level, treasure.above(), hu.kriwdi.herobrine.world.Build.candles("red", 3, true));
	}

	/** A héj legelső (legdélibb) z-je az adott (dx, dy) oszlopban, vagy -1. */
	private static int surfaceZ(BlockPos center, int dx, int dy) {
		for (int dz = 11; dz >= 0; dz--) {
			double e = (dx * dx) / (RX * RX) + (dy * dy) / (RY * RY) + (dz * dz) / (RZ * RZ);
			if (e <= 1.0) return dz;
		}
		return -1;
	}
}
