package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Védett zónák: ágyak, ládák, kemencék és hasonlók, valamint a
 * játékosok újraéledési pontjai körül Herobrine nem változtat a világon.
 */
public final class Protection {

	public static boolean isProtected(ServerLevel level, BlockPos pos) {
		int radius = Math.max(0, HerobrineConfig.get().protectedRadius);
		if (radius == 0) {
			return false;
		}
		long radiusSq = (long) radius * radius;

		for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
			ServerPlayer.RespawnConfig respawn = player.getRespawnConfig();
			if (respawn != null && respawn.respawnData().dimension() == level.dimension()
					&& respawn.respawnData().pos().distSqr(pos) <= radiusSq) {
				return true;
			}
		}

		int minCx = (pos.getX() - radius) >> 4;
		int maxCx = (pos.getX() + radius) >> 4;
		int minCz = (pos.getZ() - radius) >> 4;
		int maxCz = (pos.getZ() + radius) >> 4;
		for (int cx = minCx; cx <= maxCx; cx++) {
			for (int cz = minCz; cz <= maxCz; cz++) {
				if (!level.hasChunk(cx, cz)) {
					continue;
				}
				LevelChunk chunk = level.getChunk(cx, cz);
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (isPlayerBlock(be) && be.getBlockPos().distSqr(pos) <= radiusSq) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean isPlayerBlock(BlockEntity be) {
		return be instanceof BaseContainerBlockEntity
				|| be.getBlockState().getBlock() instanceof net.minecraft.world.level.block.BedBlock
				|| be instanceof EnchantingTableBlockEntity
				|| be instanceof LecternBlockEntity
				|| be instanceof JukeboxBlockEntity
				|| be instanceof BeaconBlockEntity
				|| be instanceof CampfireBlockEntity;
	}

	private Protection() {
	}
}
