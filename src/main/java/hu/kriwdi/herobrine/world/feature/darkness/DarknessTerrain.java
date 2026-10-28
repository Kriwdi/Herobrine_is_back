package hu.kriwdi.herobrine.world.feature.darkness;

import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * A Sötétség biomjainak növényzete és díszei (chunkonként egyszer fut).
 */
public final class DarknessTerrain {

	static boolean ground(BlockState state) {
		return state.is(DarkBlocks.ASHEN_SOIL) || state.is(DarkBlocks.GLOOM_DIRT) || state.is(DarkBlocks.GLOOMSTONE);
	}

	/** A felszín az oszlopban (az első levegő), ha alatta Sötétség-talaj van; különben -1. */
	static int top(WorldGenLevel level, int x, int z) {
		int y = surfaceY(level, x, z);
		BlockPos below = new BlockPos(x, y - 1, z);
		return ground(level.getBlockState(below)) && level.getBlockState(below.above()).isAir() ? y : -999;
	}

	static int surfaceY(WorldGenLevel level, int x, int z) {
		return level.getHeight(level instanceof net.minecraft.server.level.WorldGenRegion
				? net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG : net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
	}

	/** Mohafolt: alkonymoha-szőnyeg a talajon. */
	static void moss(WorldGenLevel level, int cx, int cz, RandomSource random, int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (!Build.inCircle(dx, dz, radius) || random.nextFloat() < 0.35F) continue;
				int y = top(level, cx + dx, cz + dz);
				if (y > -999) Build.set(level, new BlockPos(cx + dx, y, cz + dz), s(DarkBlocks.DUSK_MOSS));
			}
		}
	}

	static void glowcaps(WorldGenLevel level, int cx, int cz, RandomSource random, int count) {
		for (int i = 0; i < count; i++) {
			int x = cx + random.nextInt(5) - 2, z = cz + random.nextInt(5) - 2;
			int y = top(level, x, z);
			if (y > -999) Build.set(level, new BlockPos(x, y, z), s(DarkBlocks.GLOWCAP));
		}
	}

	/** Fénykristály a barlangok falában és mennyezetén. */
	static void crystals(WorldGenLevel level, int chunkX, int chunkZ, RandomSource random, int columns) {
		for (int i = 0; i < columns; i++) {
			int x = chunkX + random.nextInt(16), z = chunkZ + random.nextInt(16);
			int start = surfaceY(level, x, z) - 6;
			boolean wasAir = false;
			for (int y = start; y > -40; y--) {
				BlockPos pos = new BlockPos(x, y, z);
				BlockState state = level.getBlockState(pos);
				boolean air = state.isAir();
				if (wasAir != air && random.nextFloat() < 0.22F) {
					BlockPos stone = air ? pos.above() : pos;
					if (level.getBlockState(stone).is(DarkBlocks.GLOOMSTONE)) {
						Build.set(level, stone, s(DarkBlocks.LIGHT_CRYSTAL_ORE));
						if (random.nextBoolean()) {
							BlockPos next = stone.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
							if (level.getBlockState(next).is(DarkBlocks.GLOOMSTONE)) Build.set(level, next, s(DarkBlocks.LIGHT_CRYSTAL_ORE));
						}
					}
				}
				wasAir = air;
			}
		}
	}

	/** Csavarodott árnyfa: görbe törzs, sűrű sötét lombcsomók, néha fénygomba a tövénél. */
	static void shadowTree(WorldGenLevel level, BlockPos base, RandomSource random, boolean dead) {
		int height = 6 + random.nextInt(5);
		BlockPos.MutableBlockPos pos = base.mutable();
		Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		BlockState log = DarkBlocks.SHADOW_LOG.defaultBlockState();
		for (int h = 0; h < height; h++) {
			Build.set(level, pos, log);
			if (h > 2 && random.nextFloat() < 0.3F) {
				pos.move(lean);
				Build.set(level, pos, log.setValue(RotatedPillarBlock.AXIS, lean.getAxis()));
			}
			pos.move(Direction.UP);
		}
		// Ágak
		int branches = 2 + random.nextInt(3);
		for (int b = 0; b < branches; b++) {
			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			BlockPos.MutableBlockPos branch = base.mutable().move(Direction.UP, height - 2 - random.nextInt(3));
			branch.set(pos.getX(), branch.getY(), pos.getZ());
			int length = 2 + random.nextInt(3);
			for (int i = 0; i < length; i++) {
				branch.move(dir);
				if (i == length - 1) branch.move(Direction.UP);
				Build.set(level, branch, log.setValue(RotatedPillarBlock.AXIS, i == length - 1 ? Direction.Axis.Y : dir.getAxis()));
			}
			if (!dead) blob(level, branch.immutable().above(), 2, random);
		}
		if (!dead) blob(level, pos.immutable(), 3, random);
		if (random.nextFloat() < 0.6F) glowcaps(level, base.getX(), base.getZ(), random, 1 + random.nextInt(3));
	}

	static void blob(WorldGenLevel level, BlockPos center, int radius, RandomSource random) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -1; dy <= radius - 1; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					double d = dx * dx + dy * dy * 2.0 + dz * dz;
					if (d > radius * radius + 0.5 || random.nextFloat() < 0.15F) continue;
					BlockPos pos = center.offset(dx, dy, dz);
					if (level.getBlockState(pos).isAir()) Build.set(level, pos, s(DarkBlocks.SHADOW_FOLIAGE));
				}
			}
		}
	}

	/** Hamuval borított kőhalom. */
	static void rubble(WorldGenLevel level, BlockPos base, RandomSource random) {
		int size = 1 + random.nextInt(2);
		for (int dx = -size; dx <= size; dx++) {
			for (int dz = -size; dz <= size; dz++) {
				for (int dy = 0; dy <= size; dy++) {
					if (dx * dx + dz * dz + dy * dy * 2 > size * size + 1 || random.nextFloat() < 0.2F) continue;
					Build.set(level, base.offset(dx, dy, dz), Build.mix(random, s(DarkBlocks.COBBLED_GLOOMSTONE), 3, s(DarkBlocks.GLOOMSTONE), 2));
				}
			}
		}
	}

	public abstract static class Decor extends HeroFeature {
		@Override
		protected boolean isTerrain() {
			return true;
		}
	}

	/** Hamusíkság: kopár, mohafoltok, kőhalmok, ritka elhalt fák. */
	public static class AshenPlain extends Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			crystals(level, cx, cz, random, 5);
			if (random.nextFloat() < 0.5F) moss(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10), random, 2 + random.nextInt(2));
			if (random.nextFloat() < 0.35F) glowcaps(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10), random, 2 + random.nextInt(3));
			if (random.nextFloat() < 0.25F) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = top(level, x, z);
				if (y > -999) rubble(level, new BlockPos(x, y, z), random);
			}
			if (random.nextFloat() < 0.12F) {
				int x = cx + 4 + random.nextInt(8), z = cz + 4 + random.nextInt(8);
				int y = top(level, x, z);
				if (y > -999) shadowTree(level, new BlockPos(x, y, z), random, true);
			}
			return true;
		}
	}

	/** Árnyfaerdő: sűrű, csavarodott fák, sok moha és fénygomba. */
	public static class ShadowForest extends Decor {
		@Override
		public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
			int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
			crystals(level, cx, cz, random, 4);
			moss(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10), random, 3 + random.nextInt(2));
			int trees = 2 + random.nextInt(3);
			for (int i = 0; i < trees; i++) {
				int x = cx + 3 + random.nextInt(10), z = cz + 3 + random.nextInt(10);
				int y = top(level, x, z);
				if (y > -999) shadowTree(level, new BlockPos(x, y, z), random, random.nextFloat() < 0.1F);
			}
			if (random.nextFloat() < 0.6F) glowcaps(level, cx + 3 + random.nextInt(10), cz + 3 + random.nextInt(10), random, 2 + random.nextInt(4));
			return true;
		}
	}

	private DarknessTerrain() {
	}
}
