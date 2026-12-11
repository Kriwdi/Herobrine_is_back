package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain;
import hu.kriwdi.herobrine.world.feature.biome.NewBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Fehér erdő: egy kerek folt, ahol minden fáról lehullott a lomb, a talaj kifehéredett (fehér betonpor,
 * kalcitfoltok, hófúvások), fehér fák és kopár fehér facsonkok állnak. Középen egy halott tó kvarc obeliszkkel.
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
					if ((state.is(BlockTags.LEAVES) && !state.is(hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LEAVES)) || state.is(Blocks.VINE)) set(level, pos, s(Blocks.AIR));
				}
				// Ugyanaz az anyag és átmenet, mint a biom talajában; a folt széle zajjal szaggatottan fakul ki
				double edge = Math.max(0, (dist - (R - 5)) / 5.0);
				double t = Math.max(BiomeTerrain.whiteness(level, x, top, z), 1.0 - edge * 0.75 + (BiomeTerrain.noise(x, z, 5.0, 41) - 0.5) * 0.3);
				BiomeTerrain.whiteColumn(level, new BlockPos(x, ground, z), t, random);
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
		// 3) Fehér fák: bent lombos példányok, kifelé kopár csonkok (ugyanabból a fából)
		int trees = 9 + random.nextInt(5);
		for (int i = 0; i < trees; i++) {
			double angle = random.nextDouble() * Math.PI * 2;
			double dist = 5 + random.nextDouble() * (R - 7);
			int x = c.getX() + (int) Math.round(Math.cos(angle) * dist);
			int z = c.getZ() + (int) Math.round(Math.sin(angle) * dist);
			int y = groundY(level, x, z, surface(level, x, z)) + 1;
			BlockPos base = new BlockPos(x, y, z);
			if (!level.isEmptyBlock(base) && !level.getBlockState(base).is(Blocks.SNOW)) continue;
			if (dist < R - 5 && random.nextFloat() < 0.6F) NewBiomes.whiteTree(level, base, random);
			else BiomeTerrain.whiteSnag(level, base, random);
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
}
