package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A Sötétség dimenzió saját blokkjai és tárgyai. A dimenzió csak ezekből épül fel.
 */
public final class DarkBlocks {
	public static final List<Item> ITEMS = new ArrayList<>();

	// --- Kőzet és talaj ---
	public static final Block GLOOMSTONE = block("gloomstone", Block::new, copy(Blocks.DEEPSLATE).strength(3.0F, 6.0F));
	public static final Block COBBLED_GLOOMSTONE = block("cobbled_gloomstone", Block::new, copy(Blocks.COBBLED_DEEPSLATE));
	public static final Block POLISHED_GLOOMSTONE = block("polished_gloomstone", Block::new, copy(Blocks.POLISHED_DEEPSLATE));
	public static final Block GLOOMSTONE_BRICKS = block("gloomstone_bricks", Block::new, copy(Blocks.DEEPSLATE_BRICKS));
	public static final Block CHISELED_GLOOMSTONE = block("chiseled_gloomstone", Block::new, copy(Blocks.CHISELED_DEEPSLATE));
	public static final Block ASHEN_SOIL = block("ashen_soil", Block::new, copy(Blocks.COARSE_DIRT));
	public static final Block GLOOM_DIRT = block("gloom_dirt", Block::new, copy(Blocks.COARSE_DIRT));
	public static final Block ABYSSAL_BEDROCK = block("abyssal_bedrock", Block::new, copy(Blocks.BEDROCK));
	// --- Árnyfa ---
	public static final Block SHADOW_LOG = block("shadow_log", RotatedPillarBlock::new, copy(Blocks.DARK_OAK_LOG));
	public static final Block SHADOW_PLANKS = block("shadow_planks", Block::new, copy(Blocks.DARK_OAK_PLANKS));
	public static final Block SHADOW_FOLIAGE = block("shadow_foliage", Block::new, copy(Blocks.NETHER_WART_BLOCK));
	// --- Fények: csak ezek működnek a Sötétségben ---
	public static final Block LIGHT_CRYSTAL_ORE = block("light_crystal_ore", p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
			copy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(4.0F, 6.0F).lightLevel(s -> 6));
	public static final Block LIGHT_CRYSTAL_BLOCK = block("light_crystal_block", Block::new, copy(Blocks.AMETHYST_BLOCK).lightLevel(s -> 15));
	public static final Block CRYSTAL_LAMP = block("crystal_lamp", Block::new, copy(Blocks.GLOWSTONE).lightLevel(s -> 15));
	public static final Block CRYSTAL_LANTERN = block("crystal_lantern", LanternBlock::new, copy(Blocks.SOUL_LANTERN).lightLevel(s -> 15));
	public static final Block ANCIENT_LANTERN = block("ancient_lantern", LanternBlock::new, copy(Blocks.LANTERN).lightLevel(s -> 15));
	public static final Block GLOWCAP = block("glowcap", GlowcapBlock::new, copy(Blocks.BROWN_MUSHROOM).lightLevel(s -> 9));
	public static final Block DUSK_MOSS = block("dusk_moss", CarpetBlock::new, copy(Blocks.MOSS_CARPET).lightLevel(s -> 5));
	// --- A kapu ---
	public static final Block ANCIENT_GATE_FRAME = block("ancient_gate_frame", Block::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> 2));
	public static final Block GATE_KEYSTONE = block("gate_keystone", Block::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> 7));
	public static final Block DARKNESS_PORTAL = blockOnly("darkness_portal", Block::new, copy(Blocks.END_PORTAL).lightLevel(s -> 11));

	// --- Tárgyak ---
	public static final Item LIGHT_CRYSTAL = item("light_crystal", Item::new, new Item.Properties());
	public static final Item DARKNESS_KEY = item("darkness_key", Item::new, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
	public static final Item HOMEWARD_SHARD = item("homeward_shard", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	private static BlockBehaviour.Properties copy(Block block) {
		return BlockBehaviour.Properties.ofFullCopy(block);
	}

	private static Block blockOnly(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, HerobrineMod.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		Block block = blockOnly(name, factory, properties);
		item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
		return block;
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HerobrineMod.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		ITEMS.add(item);
		return item;
	}

	public static void init() {
	}

	private DarkBlocks() {
	}
}
