package hu.kriwdi.herobrine.block;

import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final Block WARD_TORCH = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("ward_torch"),
			new WardTorchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)
					.lightLevel(state -> 15 - state.getValue(WardTorchBlock.AGE))));

	/** Herobrine-relikvia: dekorációs blokk, csak a bossból esik. */
	public static final Block HEROBRINE_RELIC = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("herobrine_relic"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).lightLevel(state -> 7)));

	/** A szentség köve: a templom oltárának szíve. Törhetetlen, nem esik le, nem szerezhető meg. */
	public static final Block HEROBRINE_HEAD = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("herobrine_head"),
			new HerobrineHeadBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_SKULL).lightLevel(state -> 6)));
	public static final Block SANCTITY_STONE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("sanctity_stone"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).lightLevel(state -> 12).noLootTable()));

	public static final ResourceKey<PoiType> SANCTITY_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("sanctity_stone"));

	public static final ResourceKey<PoiType> WARD_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("ward_torch"));

	public static void init() {
		// POI: a világ gyorsan meg tudja mondani, van-e őrző fáklya a közelben (mentéskor is megmarad).
		PointOfInterestHelper.register(HerobrineMod.id("ward_torch"), 0, 1, WARD_TORCH);
		PointOfInterestHelper.register(HerobrineMod.id("sanctity_stone"), 0, 1, SANCTITY_STONE);
	}

	private ModBlocks() {
	}
}
