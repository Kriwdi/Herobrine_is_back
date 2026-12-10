package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.world.feature.LabyrinthFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A változó útvesztő: amíg valaki bent jár, 1-2 percenként új elrendezést vesz fel. A játékosok közelében
 * (6 blokkon belül) a falak csak kinyílhatnak, bezárulni nem tudnak, így senki nem ragad be. Távolabb mély
 * kőcsikorgás jelzi, hogy valami megmozdult.
 */
public final class Labyrinths {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Labyrinths::reset);
	}

	private static final String ID = HerobrineMod.MOD_ID + ":labyrinth";
	private static final Map<BlockPos, Long> NEXT_SHIFT = new HashMap<>();

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 20) return;
		ServerLevel level = server.overworld();
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		long now = server.getTickCount();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			for (Structure structure : level.structureManager().getAllStructuresAt(player.blockPosition()).keySet()) {
				var key = registry.getKey(structure);
				if (key == null || !ID.equals(key.toString())) continue;
				var start = level.structureManager().getStructureAt(player.blockPosition(), structure);
				if (!start.isValid()) continue;
				BlockPos center = findCenter(level, start.getBoundingBox());
				if (center == null) continue;
				Long next = NEXT_SHIFT.get(center);
				if (next == null) {
					NEXT_SHIFT.put(center, now + 20L * (60 + level.getRandom().nextInt(60)));
				} else if (now >= next) {
					shift(level, center, level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(center.getX(), center.getY(), center.getZ()) < 40 * 40));
					NEXT_SHIFT.put(center, now + 20L * (60 + level.getRandom().nextInt(60)));
				}
			}
		}
	}

	/** A közép jelölője: vésett mélypala a láda alatt. */
	private static BlockPos findCenter(ServerLevel level, BoundingBox box) {
		int cx = (box.minX() + box.maxX()) / 2, cz = (box.minZ() + box.maxZ()) / 2;
		for (int y = box.minY(); y <= box.maxY(); y++) {
			BlockPos pos = new BlockPos(cx, y, cz);
			if (level.getBlockState(pos).is(Blocks.CHISELED_DEEPSLATE) && level.getBlockState(pos.above()).is(Blocks.CHEST)) return pos.above();
		}
		return null;
	}

	private static void shift(ServerLevel level, BlockPos center, List<ServerPlayer> inside) {
		RandomSource random = level.getRandom();
		boolean[][][] open = LabyrinthFeature.maze(random.nextLong());
		BlockPos corner = LabyrinthFeature.corner(center);
		int changed = 0;
		for (int axis = 0; axis < 2; axis++) {
			for (int i = 0; i < LabyrinthFeature.CELLS; i++) {
				for (int j = 0; j < LabyrinthFeature.CELLS; j++) {
					if (axis == 0 && i >= LabyrinthFeature.CELLS - 1 || axis == 1 && j >= LabyrinthFeature.CELLS - 1) continue;
					int x = axis == 0 ? (i + 1) * 3 : i * 3 + 1;
					int z = axis == 0 ? j * 3 + 1 : (j + 1) * 3;
					BlockPos sample = corner.offset(x, 0, z);
					boolean isOpen = level.getBlockState(sample).isAir();
					boolean wantOpen = open[axis][i][j];
					if (isOpen == wantOpen) continue;
					boolean nearPlayer = false;
					for (ServerPlayer p : inside) if (p.blockPosition().distSqr(sample) < 36) nearPlayer = true;
					if (!wantOpen && nearPlayer) continue; // a közelben nem zárul be semmi
					LabyrinthFeature.wall(level, corner, axis, i, j, wantOpen, random, Block.UPDATE_ALL);
					changed++;
				}
			}
		}
		if (changed > 0) {
			for (ServerPlayer p : inside) {
				WorldUtil.playTo(p, net.minecraft.sounds.SoundEvents.GRINDSTONE_USE, 0.6F, 0.4F);
				WorldUtil.playTo(p, ModSounds.RUMBLE, 0.8F, 0.7F);
			}
		}
	}

	public static void reset() {
		NEXT_SHIFT.clear();
	}

	private Labyrinths() {
	}
}
