package hu.kriwdi.herobrine.world.feature;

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

/**
 * Fehér erdő: egy kerek folt, ahol minden fáról lehullott a lomb, a talaj kifehéredett (kalcit, hó,
 * fehér betonpor), és sápadt, levél nélküli nyírfa-csontvázak állnak. Középen egy halott tó kvarc obeliszkkel.
 * Állatok nem élnek itt: a fehér betonporon álló állatok eltűnnek (lásd {@link hu.kriwdi.herobrine.haunt.WhiteForest}).
 */
public class WhiteForestFeature extends HeroFeature {
	private static final int R = 15;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!level.getFluidState(c.below()).isEmpty()) {
			return false;
		}
		// 1) A lomb eltűnik, a talaj kifehéredik
		for (int dx = -R; dx <= R; dx++) {
			for (int dz = -R; dz <= R; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > R) continue;
				int x = c.getX() + dx, z = c.getZ() + dz;
				int top = surface(level, x, z);
				int ground = groundY(level, x, z, top);
				for (int y = top + 2; y > ground; y--) {
					BlockPos pos = new BlockPos(x, y, z);
					BlockState state = level.getBlockState(pos);
					if (state.is(BlockTags.LEAVES) || state.is(Blocks.VINE)) set(level, pos, s(Blocks.AIR));
				}
				BlockPos floor = new BlockPos(x, ground, z);
				BlockState floorState = level.getBlockState(floor);
				// A "dirt" tag 26.x-ben már nem tartalmazza a füvet, ezért kézi lista (mindkét verzión ugyanúgy működik)
				boolean soil = floorState.is(Blocks.GRASS_BLOCK) || floorState.is(Blocks.DIRT) || floorState.is(Blocks.COARSE_DIRT)
						|| floorState.is(Blocks.PODZOL) || floorState.is(Blocks.ROOTED_DIRT) || floorState.is(Blocks.MYCELIUM)
						|| floorState.is(Blocks.MOSS_BLOCK) || floorState.is(Blocks.SAND) || floorState.is(Blocks.GRAVEL);
				if (!soil || !level.getFluidState(floor.above()).isEmpty()) continue;
				// A széleken elmosódik
				if (dist > R - 3 && random.nextFloat() < (dist - (R - 3)) / 3.0) continue;
				set(level, floor, Build.mix(random, s(Blocks.CALCITE), 3, Build.id("white_concrete_powder"), 4, s(Blocks.SNOW_BLOCK), 2,
						s(Blocks.DIORITE), 1));
				BlockPos above = floor.above();
				BlockState plant = level.getBlockState(above);
				if (!plant.isAir() && !Build.solid(level, above) && !plant.is(BlockTags.LOGS)) set(level, above, s(Blocks.AIR));
				float roll = random.nextFloat();
				if (level.isEmptyBlock(above)) {
					if (roll < 0.18F) {
						set(level, above, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + random.nextInt(2)));
					} else if (roll < 0.21F) {
						set(level, above, random.nextBoolean() ? s(Blocks.LILY_OF_THE_VALLEY) : s(Blocks.WHITE_TULIP));
					} else if (roll < 0.23F) {
						set(level, above, s(Blocks.DEAD_BUSH));
					}
				}
			}
		}
		// 2) Halott tó kvarc obeliszkkel középen
		int cy = groundY(level, c.getX(), c.getZ(), surface(level, c.getX(), c.getZ()));
		BlockPos pond = new BlockPos(c.getX(), cy, c.getZ());
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				if (!Build.inCircle(dx, dz, 3)) continue;
				BlockPos pos = pond.offset(dx, 0, dz);
				boolean rim = !Build.inCircle(dx, dz, 2);
				clear(level, pos.above(), pos.above(3));
				set(level, pos.below(), s(Blocks.CALCITE));
				set(level, pos, rim ? s(Blocks.CALCITE) : s(Blocks.WATER));
			}
		}
		set(level, pond, s(Blocks.QUARTZ_BRICKS));
		for (int h = 1; h <= 5; h++) set(level, pond.above(h), h == 5 ? s(Blocks.CHISELED_QUARTZ_BLOCK) : s(Blocks.QUARTZ_PILLAR));
		set(level, pond.above(6), s(Blocks.END_ROD));
		// 3) Sápadt fák (levél nélkül)
		int trees = 9 + random.nextInt(5);
		for (int i = 0; i < trees; i++) {
			double angle = random.nextDouble() * Math.PI * 2;
			double dist = 5 + random.nextDouble() * (R - 7);
			int x = c.getX() + (int) Math.round(Math.cos(angle) * dist);
			int z = c.getZ() + (int) Math.round(Math.sin(angle) * dist);
			int y = groundY(level, x, z, surface(level, x, z)) + 1;
			paleTree(level, new BlockPos(x, y, z), random);
		}
		return true;
	}

	/** A legfelső szilárd, nem fa és nem lomb blokk. */
	private int groundY(WorldGenLevel level, int x, int z, int top) {
		for (int y = top; y > top - 40; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			BlockState state = level.getBlockState(pos);
			if (Build.solid(level, pos) && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES)) return y;
		}
		return top - 1;
	}

	private void paleTree(WorldGenLevel level, BlockPos base, RandomSource random) {
		if (!level.isEmptyBlock(base) && !level.getBlockState(base).is(Blocks.SNOW)) return;
		int height = 6 + random.nextInt(6);
		// Fehér nyírfakéreg, vagy csont: a fák csontvázai
		boolean bone = random.nextFloat() < 0.35F;
		BlockState trunk = bone ? Build.axis(Blocks.BONE_BLOCK, Direction.Axis.Y) : Build.axis(Blocks.BIRCH_LOG, Direction.Axis.Y);
		BlockState wood = bone ? s(Blocks.BONE_BLOCK) : s(Blocks.BIRCH_WOOD);
		for (int h = 0; h < height; h++) set(level, base.above(h), trunk);
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.3F) continue;
			BlockPos branch = base.above(height - 2 - random.nextInt(3));
			int length = 1 + random.nextInt(3);
			for (int i = 0; i < length; i++) {
				branch = branch.relative(dir);
				if (random.nextBoolean()) branch = branch.above();
				set(level, branch, wood);
			}
			if (random.nextFloat() < 0.25F) set(level, branch.below(), s(Blocks.COBWEB));
		}
		set(level, base.above(height), wood);
		if (random.nextFloat() < 0.15F) set(level, base.above(height + 1), Build.skull(false, random.nextInt(16)));
	}
}
