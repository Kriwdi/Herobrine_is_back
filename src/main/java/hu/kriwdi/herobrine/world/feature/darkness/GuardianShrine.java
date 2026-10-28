package hu.kriwdi.herobrine.world.feature.darkness;

import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Egy biom-őrző szentélye: kör alakú aréna oszlopokkal, középen az oltáron az őrző pecsétje.
 * Aki a pecsét közelébe lép, felébreszti az őrzőt. A díszítés a biomhoz igazodik.
 */
public class GuardianShrine extends HeroFeature {
	private final String kind;
	private final BlockState floor, accent, pillar;

	public GuardianShrine(String kind, BlockState floor, BlockState accent, BlockState pillar) {
		this.kind = kind;
		this.floor = floor;
		this.accent = accent;
		this.pillar = pillar;
	}

	@Override
	protected boolean ignoresSpawnDistance() {
		return true;
	}

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		int y = surface(level, origin.getX(), origin.getZ());
		if (y < -40) return false;
		BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
		int r = 13;
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (!Build.inCircle(dx, dz, r + 0.5)) continue;
				BlockPos p = c.offset(dx, -1, dz);
				boolean ring = !Build.inCircle(dx, dz, r - 1.5);
				boolean inner = Build.inCircle(dx, dz, 4.5);
				set(level, p, ring ? accent : inner ? s(DarkBlocks.CHISELED_GLOOMSTONE) : (dx + dz) % 5 == 0 ? accent : floor);
				Build.foundation(level, p.below(), s(DarkBlocks.GLOOMSTONE));
				clear(level, p.above(), p.above(14));
			}
		}
		// Oszlopkör ősi lámpásokkal
		for (int k = 0; k < 8; k++) {
			double a = k * Math.PI / 4;
			BlockPos base = c.offset((int) Math.round(Math.cos(a) * 10), 0, (int) Math.round(Math.sin(a) * 10));
			int h = 6 + (k % 2) * 3;
			for (int i = 0; i < h; i++) set(level, base.above(i), i == h - 1 ? s(DarkBlocks.CHISELED_GLOOMSTONE) : pillar);
			set(level, base.above(h), DarkBlocks.ANCIENT_LANTERN.defaultBlockState());
		}
		// Lépcsős oltár, a tetején a pecsét
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				set(level, c.offset(dx, 0, dz), Math.abs(dx) == 2 || Math.abs(dz) == 2 ? s(DarkBlocks.POLISHED_GLOOMSTONE) : accent);
				if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) set(level, c.offset(dx, 1, dz), s(DarkBlocks.GLOOMSTONE_BRICKS));
			}
		}
		set(level, c.above(2), s(DarkBlocks.GUARDIAN_SEAL));
		for (int[] q : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
			set(level, c.offset(q[0], 2, q[1]), DarkBlocks.ANCIENT_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
		}
		return true;
	}

	public String kind() {
		return kind;
	}
}
