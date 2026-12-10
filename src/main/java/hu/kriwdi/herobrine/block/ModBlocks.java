package hu.kriwdi.herobrine.block;

import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.Function;

public final class ModBlocks {
	public static final Block WARD_TORCH = register("ward_torch", WardTorchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)
					.lightLevel(state -> 15 - state.getValue(WardTorchBlock.AGE)));
	public static final Block SOUL_WARD_TORCH = register("soul_ward_torch", WardTorchBlock::soul, BlockBehaviour.Properties.ofFullCopy(Blocks.SOUL_TORCH)
					.lightLevel(state -> 12 - state.getValue(WardTorchBlock.AGE)));
	public static final Block NIGHTSTONE_WARD_TORCH = register("nightstone_ward_torch", WardTorchBlock::nightstone, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)
					.lightLevel(state -> 14));

	/** Herobrine-relikvia: dekorációs blokk, csak a bossból esik. */
	public static final Block HEROBRINE_RELIC = register("herobrine_relic", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).lightLevel(state -> 7));

	/** A szentség köve: a templom oltárának szíve. Törhetetlen, nem esik le, nem szerezhető meg. */
	public static final Block HEROBRINE_HEAD = register("herobrine_head", HerobrineHeadBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_SKULL).lightLevel(state -> 6));
	// --- Ércek és nyersanyag-blokkok ---
	public static final Block SHADOWITE_ORE = register("shadowite_ore", p -> new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), p),
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(5.5F, 6.0F));
	public static final Block SHADOWITE_BLOCK = register("shadowite_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK));
	public static final Block SOUL_CRYSTAL_ORE = register("soul_crystal_ore", p -> new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(2, 5), p),
			BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_QUARTZ_ORE).lightLevel(state -> 5));
	public static final Block SOUL_CRYSTAL_BLOCK = register("soul_crystal_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).lightLevel(state -> 10));
	public static final Block NULL_SHARD_ORE = register("null_shard_ore", p -> new net.minecraft.world.level.block.DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(4, 8), p),
			BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).strength(4.0F, 9.0F).requiresCorrectToolForDrops());
	public static final Block BLESSED_CANDLE = register("blessed_candle", BlessedCandleBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.CANDLE).lightLevel(state -> 12).noOcclusion());
	public static final Block RITUAL_TABLE = register("ritual_table", RitualTableBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE).lightLevel(state -> 7).noOcclusion());
	public static final Block HEROBRINE_STATUE = register("herobrine_statue", HerobrineStatueBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion());
	public static final Block HEROBRINE_FIGURE = register("herobrine_figure", HerobrineFigureBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(1.0F).noOcclusion());
	public static final Block HAUNTED_MIRROR = register("haunted_mirror", HauntedMirrorBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).strength(1.5F).noOcclusion());
	public static final Block SALT_LINE = register("salt_line", SaltLineBlock::new,
			BlockBehaviour.Properties.of().strength(0.0F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.POPPED).sound(net.minecraft.world.level.block.SoundType.SAND));
	public static final Block NULLITE_ORE = register("nullite_ore", Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.ANCIENT_DEBRIS).strength(35.0F, 1200.0F).lightLevel(state -> 1));
	public static final Block NULLITE_BLOCK = register("nullite_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK));
	public static final Block SHADOW_CHEST = register("shadow_chest", ShadowChestBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.ENDER_CHEST).strength(22.5F, 1200.0F).lightLevel(state -> 3).noOcclusion());
	public static final net.minecraft.world.level.block.entity.BlockEntityType<ShadowChestBlockEntity> SHADOW_CHEST_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, HerobrineMod.id("shadow_chest"),
			new net.minecraft.world.level.block.entity.BlockEntityType<>(ShadowChestBlockEntity::new, java.util.Set.of(SHADOW_CHEST)));
	public static final Block HEROBRINE_TROPHY = register("herobrine_trophy", TrophyBlock::herobrine, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE).noOcclusion().lightLevel(state -> 5));
	public static final Block NULL_TROPHY = register("null_trophy", TrophyBlock::nullBoss, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE).noOcclusion().lightLevel(state -> 5));
	public static final Block DARKNESS_TROPHY = register("darkness_trophy", TrophyBlock::darkness, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE).noOcclusion().lightLevel(state -> 5));
	public static final Block SANCTITY_STONE = register("sanctity_stone", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).lightLevel(state -> 12).noLootTable());

	public static final ResourceKey<PoiType> SANCTITY_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("sanctity_stone"));

	public static final ResourceKey<PoiType> CANDLE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("blessed_candle"));
	public static final ResourceKey<PoiType> STATUE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("herobrine_statue"));

	public static final ResourceKey<PoiType> WARD_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("ward_torch"));
	public static final ResourceKey<PoiType> SOUL_WARD_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("soul_ward_torch"));
	public static final ResourceKey<PoiType> NIGHTSTONE_WARD_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HerobrineMod.id("nightstone_ward_torch"));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, HerobrineMod.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
		// POI: a világ gyorsan meg tudja mondani, van-e őrző fáklya a közelben (mentéskor is megmarad).
		PoiHelper.register(HerobrineMod.id("ward_torch"), 0, 1, WARD_TORCH);
		PoiHelper.register(HerobrineMod.id("soul_ward_torch"), 0, 1, SOUL_WARD_TORCH);
		PoiHelper.register(HerobrineMod.id("nightstone_ward_torch"), 0, 1, NIGHTSTONE_WARD_TORCH);
		PoiHelper.register(HerobrineMod.id("sanctity_stone"), 0, 1, SANCTITY_STONE);
		PoiHelper.register(HerobrineMod.id("blessed_candle"), 0, 1, BLESSED_CANDLE);
		PoiHelper.register(HerobrineMod.id("herobrine_statue"), 0, 1, HEROBRINE_STATUE);
	}

	private ModBlocks() {
	}
}
