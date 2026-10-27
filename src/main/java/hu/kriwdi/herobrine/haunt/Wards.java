package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.block.WardTorchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

/**
 * Őrző fáklyák lekérdezése.
 */
public final class Wards {

	public static boolean isWarded(ServerLevel level, BlockPos pos) {
		return level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.WARD_POI), pos, WardTorchBlock.RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent();
	}

	private Wards() {
	}
}
