package hu.kriwdi.herobrine.world.feature.biome;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/** A biomok talaj- és növényzet-featurei (chunkonként, a chunk saját oszlopain dolgoznak). */
public final class BiomeTerrain {

	/** Fehér erdő: a talaj kifehéredik (kalcit, hó, fehér betonpor), lomb és fű nincs. */
	public static class WhiteGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					int top = surface(level, x, z);
					int ground = top;
					for (int y = top + 2; y > top - 30; y--) {
						BlockPos pos = new BlockPos(x, y, z);
						BlockState state = level.getBlockState(pos);
						if ((state.is(BlockTags.LEAVES) && !state.is(hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LEAVES)) || state.is(Blocks.VINE)) {
							set(level, pos, s(Blocks.AIR));
							continue;
						}
						if (state.is(hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LEAVES)) continue;
						if (Build.solid(level, pos) && !state.is(BlockTags.LOGS)) {
							ground = y;
							break;
						}
					}
					BlockPos floor = new BlockPos(x, ground, z);
					BlockState floorState = level.getBlockState(floor);
					boolean soil = floorState.is(Blocks.GRASS_BLOCK) || floorState.is(Blocks.DIRT) || floorState.is(Blocks.COARSE_DIRT)
							|| floorState.is(Blocks.PODZOL) || floorState.is(Blocks.ROOTED_DIRT) || floorState.is(Blocks.MOSS_BLOCK);
					if (!soil || !level.getFluidState(floor.above()).isEmpty()) continue;
					set(level, floor, Build.mix(random, s(Blocks.CALCITE), 3, Build.id("white_concrete_powder"), 4, s(Blocks.SNOW_BLOCK), 3, s(Blocks.DIORITE), 1));
					BlockPos above = floor.above();
					BlockState plant = level.getBlockState(above);
					if (!plant.isAir() && !Build.solid(level, above) && !plant.is(BlockTags.LOGS)) set(level, above, s(Blocks.AIR));
					if (level.isEmptyBlock(above)) {
						float roll = random.nextFloat();
						if (roll < 0.15F) set(level, above, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + random.nextInt(2)));
						else if (roll < 0.17F) set(level, above, random.nextBoolean() ? s(Blocks.LILY_OF_THE_VALLEY) : s(Blocks.WHITE_TULIP));
						else if (roll < 0.185F) set(level, above, s(Blocks.DEAD_BUSH));
					}
				}
			}
			return true;
		}
	}

	/** Fehér erdő: sápadt, levél nélküli nyírfa- és csontfák. */
	public static class WhiteTrees extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			int count = 2 + random.nextInt(3);
			for (int i = 0; i < count; i++) {
				int x = cx + 2 + random.nextInt(12), z = cz + 2 + random.nextInt(12);
				int y = surface(level, x, z);
				BlockPos base = new BlockPos(x, y, z);
				BlockState below = level.getBlockState(base.below());
				if (!level.isEmptyBlock(base) || !Build.solid(level, base.below()) || below.is(BlockTags.LOGS) || !level.getFluidState(base.below()).isEmpty()) continue;
				if (random.nextFloat() < 0.5F) {
					NewBiomes.whiteTree(level, base, random);
					continue;
				}
				int height = 6 + random.nextInt(6);
				boolean bone = random.nextFloat() < 0.35F;
				BlockState trunk = bone ? Build.axis(Blocks.BONE_BLOCK, Direction.Axis.Y) : Build.axis(Blocks.BIRCH_LOG, Direction.Axis.Y);
				BlockState wood = bone ? s(Blocks.BONE_BLOCK) : s(Blocks.BIRCH_WOOD);
				for (int h = 0; h < height; h++) set(level, base.above(h), trunk);
				for (Direction dir : Direction.Plane.HORIZONTAL) {
					if (random.nextFloat() < 0.3F) continue;
					BlockPos branch = base.above(height - 2 - random.nextInt(3));
					int length = 1 + random.nextInt(2);
					for (int k = 0; k < length; k++) {
						branch = branch.relative(dir);
						if (random.nextBoolean()) branch = branch.above();
						set(level, branch, wood);
					}
					if (random.nextFloat() < 0.2F) set(level, branch.below(), s(Blocks.COBWEB));
				}
				set(level, base.above(height), wood);
			}
			return true;
		}
	}

	/** Hamupuszta: a padló szürke hamuvá (tufa, sima bazalt, szürke betonpor) válik, csontfák nőnek. */
	public static class AshGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					boolean air = false;
					for (int y = 122; y > 31; y--) {
						BlockPos pos = new BlockPos(x, y, z);
						BlockState state = level.getBlockState(pos);
						if (state.isAir()) {
							air = true;
							continue;
						}
						if (air && (state.is(Blocks.NETHERRACK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.GRAVEL))) {
							set(level, pos, Build.mix(random, s(Blocks.TUFF), 3, Build.id("gray_concrete_powder"), 4, s(Blocks.SMOOTH_BASALT), 2, s(Blocks.BLACKSTONE), 1));
							if (random.nextFloat() < 0.5F) set(level, pos.below(), Build.mix(random, s(Blocks.TUFF), 1, s(Blocks.BASALT), 1));
							if (random.nextFloat() < 0.012F && level.isEmptyBlock(pos.above())) set(level, pos.above(), s(Blocks.SOUL_FIRE));
						}
						air = false;
					}
				}
			}
			int trees = random.nextInt(3);
			for (int i = 0; i < trees; i++) {
				int x = cx + 2 + random.nextInt(12), z = cz + 2 + random.nextInt(12);
				for (int y = 110; y > 32; y--) {
					BlockPos base = new BlockPos(x, y, z);
					if (level.isEmptyBlock(base) && level.isEmptyBlock(base.above()) && Build.solid(level, base.below()) && level.getFluidState(base.below()).isEmpty()) {
						boneTree(level, base, random);
						break;
					}
				}
			}
			return true;
		}

		private static void boneTree(WorldGenLevel level, BlockPos base, RandomSource random) {
			int height = 4 + random.nextInt(4);
			for (int h = 0; h < height; h++) {
				if (!level.isEmptyBlock(base.above(h))) return;
			}
			for (int h = 0; h < height; h++) set(level, base.above(h), Build.axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				if (random.nextFloat() < 0.35F) continue;
				BlockPos b = base.above(height - 1 - random.nextInt(2));
				for (int k = 0; k < 1 + random.nextInt(2); k++) {
					b = b.relative(dir);
					if (random.nextBoolean()) b = b.above();
					if (level.isEmptyBlock(b)) set(level, b, Build.axis(Blocks.BONE_BLOCK, dir.getAxis()));
				}
				if (random.nextFloat() < 0.3F && level.isEmptyBlock(b.below())) set(level, b.below(), Build.lantern(true, true));
			}
			if (random.nextFloat() < 0.3F) set(level, base.above(height), Build.skull(false, random.nextInt(16)));
		}
	}

	/** Null-puszta: a felszín "hibás" lesz (obszidián, fekete beton, síró obszidián foltok), glitch-oszlopok és lebegő kockák. */
	public static class NullGround extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}

		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			boolean any = false;
			for (int dx = 0; dx < 16; dx++) {
				for (int dz = 0; dz < 16; dz++) {
					int x = cx + dx, z = cz + dz;
					int top = surface(level, x, z) - 1;
					BlockPos pos = new BlockPos(x, top, z);
					if (!level.getBlockState(pos).is(Blocks.END_STONE)) continue;
					any = true;
					float roll = random.nextFloat();
					if (roll < 0.10F) set(level, pos, s(Blocks.OBSIDIAN));
					else if (roll < 0.22F) set(level, pos, Build.id("black_concrete"));
					else if (roll < 0.24F) set(level, pos, s(Blocks.CRYING_OBSIDIAN));
					else if (roll < 0.30F) set(level, pos, s(Blocks.END_STONE_BRICKS));
					if (random.nextFloat() < 0.004F) set(level, pos.above(), s(Blocks.END_ROD));
				}
			}
			if (!any) return false;
			if (random.nextFloat() < 0.35F) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = surface(level, x, z);
				int h = 2 + random.nextInt(5);
				for (int i = 0; i < h; i++) set(level, new BlockPos(x, y + i, z), (i % 2 == 0) ? Build.id("magenta_concrete") : Build.id("black_concrete"));
			}
			if (random.nextFloat() < 0.25F) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = surface(level, x, z) + 4 + random.nextInt(6);
				set(level, new BlockPos(x, y, z), random.nextBoolean() ? Build.id("black_concrete") : Build.id("magenta_concrete"));
			}
			return true;
		}
	}

	private BiomeTerrain() {
	}
}
