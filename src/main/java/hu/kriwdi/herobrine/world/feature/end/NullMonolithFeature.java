package hu.kriwdi.herobrine.world.feature.end;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Null-monolit (End): fekete-obszidián oszlop a szigeten, derekán "halott pixel" sávval (magenta-fekete),
 * körülötte a levegőben lebegő törmelék, a tövében végrúd-kör. Alatta rejtett kamra Hiba-spawnerrel és ládával.
 */
public class NullMonolithFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		int ground = EndFeatures.endGround(level, origin.getX(), origin.getZ(), surface(level, origin.getX(), origin.getZ()));
		if (ground < 0) return false;
		BlockPos base = new BlockPos(origin.getX(), ground + 1, origin.getZ());
		for (int dx = -3; dx <= 3; dx += 3) {
			for (int dz = -3; dz <= 3; dz += 3) {
				if (EndFeatures.endGround(level, base.getX() + dx, base.getZ() + dz, base.getY() + 2) < base.getY() - 3) return false;
			}
		}
		int height = 14 + random.nextInt(7);
		// Talapzat: end kőtégla korong
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				if (!Build.inCircle(dx, dz, 4)) continue;
				BlockPos pos = base.offset(dx, -1, dz);
				foundation(level, pos, s(Blocks.END_STONE));
				set(level, pos, Build.mix(random, s(Blocks.END_STONE_BRICKS), 4, s(Blocks.END_STONE), 1, s(Blocks.OBSIDIAN), 1));
				clear(level, pos.above(), pos.above(height + 4));
			}
		}
		// A monolit 3x3, felfelé keskenyedő csúccsal
		for (int h = 0; h < height; h++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean band = h >= height / 2 - 1 && h <= height / 2 + 1;
					set(level, base.offset(dx, h, dz), band ? EndFeatures.checker(dx + h, dz) : EndFeatures.glitchStone(random));
				}
			}
		}
		set(level, base.above(height), s(Blocks.CRYING_OBSIDIAN));
		set(level, base.above(height + 1), s(Blocks.END_ROD));
		// Végrúd-kör a tövében
		for (int i = 0; i < 12; i++) {
			double angle = i * Math.PI * 2 / 12;
			BlockPos rod = base.offset((int) Math.round(Math.cos(angle) * 3.5), 0, (int) Math.round(Math.sin(angle) * 3.5));
			if (level.isEmptyBlock(rod)) set(level, rod, s(Blocks.END_ROD));
		}
		// Lebegő törmelék
		for (int i = 0; i < 9; i++) {
			BlockPos debris = base.offset(random.nextInt(11) - 5, 4 + random.nextInt(height), random.nextInt(11) - 5);
			if (Math.abs(debris.getX() - base.getX()) <= 1 && Math.abs(debris.getZ() - base.getZ()) <= 1) continue;
			set(level, debris, random.nextBoolean() ? EndFeatures.checker(i, 0) : Build.mix(random, s(Blocks.PURPUR_BLOCK), 2, s(Blocks.END_STONE), 2, s(Blocks.OBSIDIAN), 1));
		}
		// Rejtett kamra alatta: Hiba-spawner és láda
		BlockPos room = base.below(5);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = -1; dy <= 3; dy++) {
					boolean shell = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == -1 || dy == 3;
					set(level, room.offset(dx, dy, dz), shell ? EndFeatures.glitchStone(random) : s(Blocks.AIR));
				}
			}
		}
		spawner(level, room, ModEntities.GLITCH, random);
		chest(level, room.offset(1, 0, 1), Direction.WEST, loot("end_ruin"), random, 0.2F);
		set(level, room.offset(-1, 2, -1), s(Blocks.END_ROD));
		return true;
	}
}
