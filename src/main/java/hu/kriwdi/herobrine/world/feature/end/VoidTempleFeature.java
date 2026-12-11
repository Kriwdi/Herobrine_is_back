package hu.kriwdi.herobrine.world.feature.end;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes.Frame;
import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Az Üresség temploma (End): a sziget közepén átütött lyuk az ürességbe, körülötte end kőtégla gyűrű.
 * A lyuk fölött fejjel lefelé lógó purpur-obszidián piramis-templom lebeg; egy keskeny híd vezet be.
 * Bent végrúd-fények, fekete zászlók, egy Null-őrszem és egy láda.
 */
public class VoidTempleFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		int ground = EndFeatures.endGround(level, origin.getX(), origin.getZ(), surface(level, origin.getX(), origin.getZ()));
		if (ground < 0) return false;
		for (int dx = -7; dx <= 7; dx += 7) {
			for (int dz = -7; dz <= 7; dz += 7) {
				if (EndFeatures.endGround(level, origin.getX() + dx, origin.getZ() + dz, ground + 3) < ground - 3) return false;
			}
		}
		BlockPos c = new BlockPos(origin.getX(), ground, origin.getZ());
		// Gyűrű és a lyuk az ürességbe
		for (int dx = -8; dx <= 8; dx++) {
			for (int dz = -8; dz <= 8; dz++) {
				if (!Build.inCircle(dx, dz, 8)) continue;
				BlockPos pos = c.offset(dx, 0, dz);
				if (Build.inCircle(dx, dz, 2.5)) {
					for (int d = 0; d < 48; d++) set(level, pos.below(d), s(Blocks.AIR));
				} else {
					set(level, pos, Build.inCircle(dx, dz, 3.5) ? s(Blocks.OBSIDIAN) : Build.mix(random, s(Blocks.END_STONE_BRICKS), 4, s(Blocks.PURPUR_BLOCK), 1));
					clear(level, pos.above(), pos.above(12));
				}
			}
		}
		// Fordított piramis a lyuk fölött (a csúcsa lefelé néz)
		BlockPos top = c.above(10);
		for (int layer = 0; layer <= 4; layer++) {
			int r = 5 - layer;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					boolean rim = Math.abs(dx) == r || Math.abs(dz) == r;
					BlockPos pos = top.offset(dx, -layer, dz);
					set(level, pos, rim ? (layer % 2 == 0 ? s(Blocks.PURPUR_BLOCK) : s(Blocks.OBSIDIAN)) : s(Blocks.PURPUR_PILLAR));
				}
			}
		}
		set(level, top.below(5), s(Blocks.CRYING_OBSIDIAN));
		set(level, top.below(6), s(Blocks.END_ROD).setValue(net.minecraft.world.level.block.EndRodBlock.FACING, Direction.DOWN));
		// A templom terme a piramis tetején: falak, tető, végrúd-fények
		for (int dx = -5; dx <= 5; dx++) {
			for (int dz = -5; dz <= 5; dz++) {
				boolean wall = Math.abs(dx) == 5 || Math.abs(dz) == 5;
				for (int h = 1; h <= 5; h++) {
					BlockPos pos = top.offset(dx, h, dz);
					if (h == 5) set(level, pos, wall ? s(Blocks.PURPUR_SLAB) : s(Blocks.PURPUR_BLOCK));
					else if (wall) set(level, pos, (dx + dz + h) % 5 == 0 ? EndFeatures.checker(dx, h) : EndFeatures.glitchStone(random));
					else set(level, pos, s(Blocks.AIR));
				}
			}
		}
		// Építészet: sarokpillérek, csúcsíves ablakok lila üveggel, lépcsős gúlatető végrúd-csúccsal, csúcsíves kapu
		Frame f = new Frame(level, top, Direction.SOUTH, random);
		for (int sx = -1; sx <= 1; sx += 2)
			for (int sz = -1; sz <= 1; sz += 2) f.fill(sx * 5, 1, sz * 5, sx * 5, 5, sz * 5, s(Blocks.PURPUR_PILLAR));
		f.hipRoof(-6, 6, -6, 6, 5, Blocks.PURPUR_STAIRS, s(Blocks.PURPUR_BLOCK));
		f.set(0, 12, 0, s(Blocks.CRYING_OBSIDIAN));
		f.set(0, 13, 0, s(Blocks.END_ROD));
		for (int sx = -1; sx <= 1; sx += 2)
			for (int sz = -1; sz <= 1; sz += 2) f.set(sx * 6, 6, sz * 6, s(Blocks.END_ROD));
		for (int z = -2; z <= 2; z += 4) {
			for (int sx = -1; sx <= 1; sx += 2) {
				f.set(sx * 5, 2, z, Build.id("purple_stained_glass"));
				f.set(sx * 5, 3, z, Build.id("purple_stained_glass"));
				f.set(sx * 5, 4, z, s(Blocks.OBSIDIAN));
				f.set(sx * 6, 1, z, f.stair(Blocks.PURPUR_STAIRS, sx > 0 ? L.LEFT : L.RIGHT, true));
			}
		}
		f.arch(-1, 1, 1, 5, 3, Blocks.PURPUR_STAIRS, s(Blocks.CRYING_OBSIDIAN), true);
		for (int sx = -2; sx <= 2; sx += 4) {
			f.fill(sx, 1, 6, sx, 4, 6, s(Blocks.PURPUR_PILLAR));
			f.set(sx, 5, 6, s(Blocks.END_ROD));
		}
		for (int i = -3; i <= 3; i += 3) {
			set(level, top.offset(i, 4, -3), s(Blocks.END_ROD).setValue(net.minecraft.world.level.block.EndRodBlock.FACING, Direction.DOWN));
			set(level, top.offset(i, 4, 3), s(Blocks.END_ROD).setValue(net.minecraft.world.level.block.EndRodBlock.FACING, Direction.DOWN));
		}
		set(level, top.offset(0, 2, -4), Build.wallBanner("black", Direction.SOUTH));
		set(level, top.offset(-2, 2, -4), Build.wallBanner("purple", Direction.SOUTH));
		set(level, top.offset(2, 2, -4), Build.wallBanner("purple", Direction.SOUTH));
		chest(level, top.offset(0, 1, -3), Direction.SOUTH, loot("end_ruin"), random, 0.3F);
		// Bejárat délen, onnan egyenes, lebegő lépcső le a gyűrűig (soronként egy fok)
		for (int h = 1; h <= 3; h++) set(level, top.offset(0, h, 5), s(Blocks.AIR));
		for (int i = 1; i <= 10; i++) {
			BlockPos step = top.offset(0, 1 - i, 5 + i);
			set(level, step, Build.stair(Blocks.PURPUR_STAIRS, Direction.NORTH, false));
			set(level, step.east(), s(Blocks.PURPUR_SLAB));
			set(level, step.west(), s(Blocks.PURPUR_SLAB));
			clear(level, step.above(), step.above(3));
		}
		spawn(level, ModEntities.NULL_SENTINEL, top.offset(0, 1, 1), random);
		return true;
	}
}
