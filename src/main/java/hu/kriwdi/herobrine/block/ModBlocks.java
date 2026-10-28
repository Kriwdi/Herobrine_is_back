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
	// --- Ércek és nyersanyag-blokkok ---
	public static final Block SHADOWITE_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("shadowite_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(5.5F, 6.0F)));
	public static final Block SHADOWITE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("shadowite_block"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)));
	public static final Block SOUL_CRYSTAL_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("soul_crystal_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(2, 5), BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_QUARTZ_ORE).lightLevel(state -> 5)));
	public static final Block SOUL_CRYSTAL_BLOCK = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("soul_crystal_block"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).lightLevel(state -> 10)));
	public static final Block NULL_SHARD_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("null_shard_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).strength(4.0F, 9.0F).requiresCorrectToolForDrops()));
	public static final Block BLESSED_CANDLE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("blessed_candle"),
			new BlessedCandleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CANDLE).lightLevel(state -> 12).noOcclusion()));
	public static final Block RITUAL_TABLE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("ritual_table"),
			new RitualTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE).lightLevel(state -> 7).noOcclusion()));
	public static final Block HEROBRINE_STATUE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("herobrine_statue"),
			new HerobrineStatueBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()));
	// --- Ércek és nyersanyag-blokkok ---
	public static final Block SHADOWITE_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("shadowite_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(5.5F, 6.0F)));
	public static final Block SHADOWITE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("shadowite_block"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)));
	public static final Block SOUL_CRYSTAL_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("soul_crystal_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(2, 5), BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_QUARTZ_ORE).lightLevel(state -> 5)));
	public static final Block SOUL_CRYSTAL_BLOCK = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("soul_crystal_block"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).lightLevel(state -> 10)));
	public static final Block NULL_SHARD_ORE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("null_shard_ore"),
			new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).strength(4.0F, 9.0F).requiresCorrectToolForDrops()));
	public static final Block SANCTITY_STONE = Registry.register(BuiltInRegistries.BLOCK, HerobrineMod.id("sanctity_stone"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).lightLevel(state -> 12).noLootTable()));

	public static final ResourceKey<PoiType> SANCTITY_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("sanctity_stone"));

	public static final ResourceKey<PoiType> CANDLE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("blessed_candle"));
	public static final ResourceKey<PoiType> STATUE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("herobrine_statue"));

	public static final ResourceKey<PoiType> WARD_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("ward_torch"));

	public static void init() {
		// POI: a világ gyorsan meg tudja mondani, van-e őrző fáklya a közelben (mentéskor is megmarad).
		PointOfInterestHelper.register(HerobrineMod.id("ward_torch"), 0, 1, WARD_TORCH);
		PointOfInterestHelper.register(HerobrineMod.id("sanctity_stone"), 0, 1, SANCTITY_STONE);
		PointOfInterestHelper.register(HerobrineMod.id("blessed_candle"), 0, 1, BLESSED_CANDLE);
		PointOfInterestHelper.register(HerobrineMod.id("herobrine_statue"), 0, 1, HEROBRINE_STATUE);
	}

	private ModBlocks() {
	}
}
