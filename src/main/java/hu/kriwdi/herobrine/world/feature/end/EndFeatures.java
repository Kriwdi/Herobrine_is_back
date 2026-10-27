package hu.kriwdi.herobrine.world.feature.end;

import hu.kriwdi.herobrine.world.Build;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Közös segédek a Null-stílusú End-struktúrákhoz: "hiányzó textúra" sakktábla, End-talaj keresés. */
final class EndFeatures {
	static BlockState checker(int a, int b) {
		return (a + b) % 2 == 0 ? Build.id("magenta_concrete") : Build.id("black_concrete");
	}

	/** Az End-sziget felszíne (end kő) az adott oszlopban, vagy -1, ha alatta csak az üresség van. */
	static int endGround(WorldGenLevel level, int x, int z, int fromY) {
		for (int y = fromY; y > fromY - 24; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			if (level.getBlockState(pos).is(Blocks.END_STONE)) return y;
		}
		return -1;
	}

	static BlockState glitchStone(RandomSource random) {
		return Build.mix(random, Build.id("black_concrete"), 5, Build.s(Blocks.OBSIDIAN), 3, Build.s(Blocks.CRYING_OBSIDIAN), 1,
				Build.id("purple_concrete"), 1);
	}

	private EndFeatures() {
	}
}
