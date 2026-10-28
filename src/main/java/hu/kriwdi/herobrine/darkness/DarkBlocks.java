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
import net.minecraft.world.level.block.TintedGlassBlock;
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

	// --- Sötétség II.: ércek ---
	public static final Block NIGHTSTONE_ORE = block("nightstone_ore", Block::new, copy(Blocks.ANCIENT_DEBRIS).strength(32.0F, 1200.0F).lightLevel(s -> 1));
	public static final Block HEARTSTONE_ORE = block("heartstone_ore", p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
			copy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(4.5F, 6.0F).lightLevel(s -> 4));
	public static final Block ASHCOAL_ORE = block("ashcoal_ore", p -> new DropExperienceBlock(UniformInt.of(0, 2), p), copy(Blocks.DEEPSLATE_COAL_ORE));
	public static final Block NIGHTSTONE_BLOCK = block("nightstone_block", Block::new, copy(Blocks.NETHERITE_BLOCK));
	public static final Block HEARTSTONE_BLOCK = block("heartstone_block", Block::new, copy(Blocks.REDSTONE_BLOCK).lightLevel(s -> 7));
	public static final Block ASHCOAL_BLOCK = block("ashcoal_block", Block::new, copy(Blocks.COAL_BLOCK));
	// --- Sötétség II.: a biomok blokkjai ---
	public static final Block UMBRAL_OBSIDIAN = block("umbral_obsidian", Block::new, copy(Blocks.OBSIDIAN));
	public static final Block NIGHT_GLASS = block("night_glass", TintedGlassBlock::new, copy(Blocks.TINTED_GLASS));
	public static final Block EYED_SOIL = block("eyed_soil", Block::new, copy(Blocks.COARSE_DIRT).lightLevel(s -> 2));
	public static final Block EYE_STALK = block("eye_stalk", GlowcapBlock::new, copy(Blocks.BROWN_MUSHROOM).lightLevel(s -> 5));
	public static final Block GIANT_EYE = block("giant_eye", Block::new, copy(Blocks.SHROOMLIGHT).lightLevel(s -> 9));
	public static final Block VEIN_BLOCK = block("vein_block", Block::new, copy(Blocks.NETHER_WART_BLOCK).lightLevel(s -> 4));
	public static final Block MIRE_MUD = block("mire_mud", Block::new, copy(Blocks.PACKED_MUD));
	public static final Block ANCIENT_BONE_BLOCK = block("ancient_bone_block", RotatedPillarBlock::new, copy(Blocks.BONE_BLOCK));
	public static final Block BONE_SAND = block("bone_sand", Block::new, copy(Blocks.COARSE_DIRT).sound(net.minecraft.world.level.block.SoundType.SAND));
	public static final Block SILENT_STONE = block("silent_stone", Block::new, copy(Blocks.STONE));
	public static final Block CRACKED_GLOOMSTONE_BRICKS = block("cracked_gloomstone_bricks", Block::new, copy(Blocks.CRACKED_DEEPSLATE_BRICKS));
	public static final Block ABYSSAL_SAND = block("abyssal_sand", Block::new, copy(Blocks.COARSE_DIRT).sound(net.minecraft.world.level.block.SoundType.SAND));

	// --- Sötétség IV.: pecsétek ---
	public static final Block GUARDIAN_SEAL = block("guardian_seal", Block::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> 10));
	public static final Block BROKEN_SEAL = block("broken_seal", Block::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> 3));
	public static final Block THRONE_SEAL = block("throne_seal", Block::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> 6));

	public static final Block DARK_PYLON = block("dark_pylon", PylonBlock::new, copy(Blocks.END_PORTAL_FRAME).lightLevel(s -> s.getValue(PylonBlock.LIT) ? 15 : 3));

	// --- Tárgyak ---
	public static final Item LIGHT_CRYSTAL = item("light_crystal", Item::new, new Item.Properties());
	public static final Item DARKNESS_KEY = item("darkness_key", Item::new, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
	public static final Item RAW_NIGHTSTONE = item("raw_nightstone", Item::new, new Item.Properties().fireResistant());
	public static final Item NIGHTSTONE_INGOT = item("nightstone_ingot", Item::new, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
	public static final Item RAW_HEARTSTONE = item("raw_heartstone", Item::new, new Item.Properties());
	public static final Item HEARTSTONE = item("heartstone", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item SIGIL_ASH_SHEPHERD = item("sigil_ash_shepherd", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_THOUSAND_EYED = item("sigil_thousand_eyed", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_GLASS_COLOSSUS = item("sigil_glass_colossus", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_BEATING_HEART = item("sigil_beating_heart", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_LAST_KING = item("sigil_last_king", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_BONE_WORM = item("sigil_bone_worm", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_ABYSSAL = item("sigil_abyssal", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final Item SIGIL_SILENT_ONE = item("sigil_silent_one", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	public static final List<Item> SIGILS = List.of(SIGIL_ASH_SHEPHERD, SIGIL_THOUSAND_EYED, SIGIL_GLASS_COLOSSUS, SIGIL_BEATING_HEART, SIGIL_LAST_KING, SIGIL_BONE_WORM, SIGIL_ABYSSAL, SIGIL_SILENT_ONE);
	public static final Item HEART_OF_DARKNESS = item("heart_of_darkness", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	/** Hamuszén fáklya: a Sötétségben is ég (nem oltja ki a sötét). */
	public static final Block ASHCOAL_TORCH = blockOnly("ashcoal_torch", p -> new net.minecraft.world.level.block.TorchBlock(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, p),
			copy(Blocks.TORCH).lightLevel(s -> 12));
	public static final Block ASHCOAL_WALL_TORCH = blockOnly("ashcoal_wall_torch", p -> new net.minecraft.world.level.block.WallTorchBlock(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, p),
			copy(Blocks.TORCH).lightLevel(s -> 12));
	public static final Item ASHCOAL_TORCH_ITEM = item("ashcoal_torch", p -> new net.minecraft.world.item.StandingAndWallBlockItem(ASHCOAL_TORCH, ASHCOAL_WALL_TORCH, net.minecraft.core.Direction.DOWN, p), new Item.Properties().useBlockDescriptionPrefix());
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

	static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HerobrineMod.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		ITEMS.add(item);
		return item;
	}

	public static void init() {
		DarkGear.init();
	}

	private DarkBlocks() {
	}
}
