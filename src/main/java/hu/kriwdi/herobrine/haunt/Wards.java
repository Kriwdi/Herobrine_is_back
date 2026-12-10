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

	/** A templom szent körzete (ennyi blokk a szentség kövétől). */
	public static final int SACRED_RADIUS = 48;

	/** Herobrine temploma közelében: itt nem bánthat, és a düh csillapodik. */
	public static boolean isSacred(ServerLevel level, BlockPos pos) {
		return level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.SANCTITY_POI), pos, SACRED_RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent();
	}

	/** Őrző fáklya, áldott gyertya vagy templom közelében Herobrine nem jelenhet meg. */
	public static boolean isWarded(ServerLevel level, BlockPos pos) {
		return isSacred(level, pos) || hu.kriwdi.herobrine.item.SoulLightLanternItem.protects(level, pos) || level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.CANDLE_POI), pos, hu.kriwdi.herobrine.block.BlessedCandleBlock.RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent() || level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.WARD_POI), pos, WardTorchBlock.RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent() || level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.SOUL_WARD_POI), pos, WardTorchBlock.SOUL_RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent() || level.getPoiManager()
				.getInRange(holder -> holder.is(ModBlocks.NIGHTSTONE_WARD_POI), pos, WardTorchBlock.NIGHTSTONE_RADIUS, PoiManager.Occupancy.ANY)
				.findAny()
				.isPresent() || CandleCircles.protects(level, pos);
	}

	private Wards() {
	}
}
