package hu.kriwdi.herobrine;

import hu.kriwdi.herobrine.item.ModGear;
import hu.kriwdi.herobrine.item.HerobrineMaskItem;
import hu.kriwdi.herobrine.item.BlessedBellItem;
import hu.kriwdi.herobrine.item.SoulTrapItem;
import hu.kriwdi.herobrine.item.FilledSoulTrapItem;
import hu.kriwdi.herobrine.item.SoulElixirItem;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.item.ForgottenMapItem;
import hu.kriwdi.herobrine.item.HerobrineHeartItem;
import hu.kriwdi.herobrine.item.HolyWaterItem;
import hu.kriwdi.herobrine.item.ShadowBladeItem;
import hu.kriwdi.herobrine.item.ThunderStaffItem;
import hu.kriwdi.herobrine.item.WhiteEyeItem;
import hu.kriwdi.herobrine.item.JournalItem;
import hu.kriwdi.herobrine.item.PurityAmuletItem;
import hu.kriwdi.herobrine.item.ShadowCompassItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
	private static final List<Item> TAB_ITEMS = new ArrayList<>();
	private static final List<Item> EGGS = new ArrayList<>();

	public static final Item CULTIST_SPAWN_EGG = register("cultist_spawn_egg",
			new SpawnEggItem(ModEntities.CULTIST, 0x1A1416, 0xF2F2F2, new Item.Properties()));

	public static final Item SHADE_SPAWN_EGG = egg("shade", ModEntities.SHADE, 0x0C0A0E, 0xFFFFFF);
	public static final Item CRAWLER_SPAWN_EGG = egg("crawler", ModEntities.CRAWLER, 0x78726C, 0x2A0A0A);
	public static final Item HAUNTED_MINER_SPAWN_EGG = egg("haunted_miner", ModEntities.HAUNTED_MINER, 0x464A58, 0xBE9628);
	public static final Item KNIGHT_SPAWN_EGG = egg("knight", ModEntities.KNIGHT, 0x2C2C34, 0xAA8228);
	public static final Item EXECUTIONER_SPAWN_EGG = egg("executioner", ModEntities.EXECUTIONER, 0x161212, 0x603E22);
	public static final Item STALKER_SPAWN_EGG = egg("stalker", ModEntities.STALKER, 0x050506, 0xEEEEEE);
	public static final Item LOST_SOUL_SPAWN_EGG = egg("lost_soul", ModEntities.LOST_SOUL, 0xC8ECF0, 0x5A8CA0);
	public static final Item CINDER_WRAITH_SPAWN_EGG = egg("cinder_wraith", ModEntities.CINDER_WRAITH, 0x2E1E1A, 0xFF7A1A);
	public static final Item ASH_CRAWLER_SPAWN_EGG = egg("ash_crawler", ModEntities.ASH_CRAWLER, 0xB0AAA4, 0x5A5654);
	public static final Item BONE_RIDER_SPAWN_EGG = egg("bone_rider", ModEntities.BONE_RIDER, 0xDED8C4, 0x2C2A30);
	public static final Item BASALT_GOLEM_SPAWN_EGG = egg("basalt_golem", ModEntities.BASALT_GOLEM, 0x4A484C, 0xFF6E14);

	public static final Item GLITCH_SPAWN_EGG = egg("glitch", ModEntities.GLITCH, 0x281638, 0xFF28FF);
	public static final Item VOID_WALKER_SPAWN_EGG = egg("void_walker", ModEntities.VOID_WALKER, 0x0A080E, 0x5A2882);
	public static final Item FRAGMENT_SPAWN_EGG = egg("fragment", ModEntities.FRAGMENT, 0x50246E, 0xF0C8FF);
	public static final Item NULL_SENTINEL_SPAWN_EGG = egg("null_sentinel", ModEntities.NULL_SENTINEL, 0x282430, 0xAA50FF);
	public static final Item SHADOW_CROW_SPAWN_EGG = egg("shadow_crow", ModEntities.SHADOW_CROW, 0x141218, 0xE8E8F0);
	public static final Item SOUL_OWL_SPAWN_EGG = egg("soul_owl", ModEntities.SOUL_OWL, 0x5C524A, 0x78F0FF);
	public static final Item THE_DARKNESS_SPAWN_EGG = egg("the_darkness", ModEntities.THE_DARKNESS, 0x050507, 0x7A3CC8);
	public static final Item ASH_SHEPHERD_SPAWN_EGG = egg("ash_shepherd", ModEntities.ASH_SHEPHERD, 0x545054, 0xFF8C28);
	public static final Item THOUSAND_EYED_SPAWN_EGG = egg("thousand_eyed", ModEntities.THOUSAND_EYED, 0xE2DED0, 0x9650C8);
	public static final Item GLASS_COLOSSUS_SPAWN_EGG = egg("glass_colossus", ModEntities.GLASS_COLOSSUS, 0x282448, 0xBEA0FF);
	public static final Item BEATING_HEART_SPAWN_EGG = egg("beating_heart", ModEntities.BEATING_HEART, 0x961624, 0xFF5060);
	public static final Item LAST_KING_SPAWN_EGG = egg("last_king", ModEntities.LAST_KING, 0x606878, 0xCEAC40);
	public static final Item BONE_WORM_SPAWN_EGG = egg("bone_worm", ModEntities.BONE_WORM, 0xC4BCA8, 0xFF5A3C);
	public static final Item ABYSSAL_SPAWN_EGG = egg("abyssal", ModEntities.ABYSSAL, 0x161E28, 0xFFF0AA);
	public static final Item SILENT_ONE_SPAWN_EGG = egg("silent_one", ModEntities.SILENT_ONE, 0x969490, 0x060608);
	public static final Item LIGHT_MOTH_SPAWN_EGG = egg("light_moth", ModEntities.LIGHT_MOTH, 0xD8CFA8, 0xFFF0B0);
	public static final Item LANTERN_FISH_SPAWN_EGG = egg("lantern_fish", ModEntities.LANTERN_FISH, 0x161E28, 0xFFF0AA);
	public static final Item SHADOW_WOLF_SPAWN_EGG = egg("shadow_wolf", ModEntities.SHADOW_WOLF, 0x1A1620, 0xC8A0FF);
	public static final Item WATCHING_EYE_SPAWN_EGG = egg("watching_eye", ModEntities.WATCHING_EYE, 0xE2DED0, 0xC82838);
	public static final Item ASH_WANDERER_SPAWN_EGG = egg("ash_wanderer", ModEntities.ASH_WANDERER, 0x545054, 0xFF9640);
	public static final Item GLASS_SPIDER_SPAWN_EGG = egg("glass_spider", ModEntities.GLASS_SPIDER, 0x282448, 0xAA8CFF);
	public static final Item HEART_LEECH_SPAWN_EGG = egg("heart_leech", ModEntities.HEART_LEECH, 0x56121E, 0xE68C9C);
	public static final Item GHOST_CITIZEN_SPAWN_EGG = egg("ghost_citizen", ModEntities.GHOST_CITIZEN, 0x969FB4, 0xDCE6F0);
	public static final Item BONE_SCORPION_SPAWN_EGG = egg("bone_scorpion", ModEntities.BONE_SCORPION, 0xC4BCA8, 0xFF5A3C);
	public static final Item ABYSS_EEL_SPAWN_EGG = egg("abyss_eel", ModEntities.ABYSS_EEL, 0x10141C, 0x5ADCC8);
	public static final Item MUTE_SPAWN_EGG = egg("mute", ModEntities.MUTE, 0x969490, 0x3C3A38);
	public static final Item BARKGUARD_SPAWN_EGG = egg("barkguard", ModEntities.BARKGUARD, 0x281E30, 0xAA8CFF);
	public static final Item SPIKED_FLOATER_SPAWN_EGG = egg("spiked_floater", ModEntities.SPIKED_FLOATER, 0x0E0A16, 0xC88CFF);
	public static final Item LIGHT_EATER_SPAWN_EGG = egg("light_eater", ModEntities.LIGHT_EATER, 0x060608, 0xF0F0F0);
	public static final Item LIGHT_HUNTER_SPAWN_EGG = egg("light_hunter", ModEntities.LIGHT_HUNTER, 0x1E2228, 0x82E6FF);
	public static final Item ECHO_SPAWN_EGG = egg("echo", ModEntities.ECHO, 0x5A78AA, 0xF0FAFF);
	public static final Item NIGHT_STRIDER_SPAWN_EGG = egg("night_strider", ModEntities.NIGHT_STRIDER, 0x1A1A28, 0x82E6FF);

	public static final Item WARD_TORCH = register("ward_torch",
			new BlockItem(ModBlocks.WARD_TORCH, new Item.Properties()));
	public static final Item PURITY_AMULET = register("purity_amulet",
			new PurityAmuletItem(new Item.Properties().durability(30).rarity(Rarity.UNCOMMON)));
	public static final Item HOLY_WATER = register("holy_water",
			new HolyWaterItem(new Item.Properties().stacksTo(16)));
	public static final Item JOURNAL = register("journal",
			new JournalItem(new Item.Properties().stacksTo(1)));
	public static final Item SHADOW_COMPASS = register("shadow_compass",
			new ShadowCompassItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

	public static final Item HEROBRINE_MASK = register("herobrine_mask",
			new HerobrineMaskItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final Item BLESSED_BELL = register("blessed_bell",
			new BlessedBellItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final Item SOUL_TRAP = register("soul_trap",
			new SoulTrapItem(new Item.Properties().stacksTo(16)));
	public static final Item FILLED_SOUL_TRAP = register("filled_soul_trap",
			new FilledSoulTrapItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).craftRemainder(SOUL_TRAP)));
	public static final Item NULL_SHARD = register("null_shard", new Item(new Item.Properties().rarity(Rarity.RARE)));
	public static final Item SHADOWITE_SHARD = register("shadowite_shard", new Item(new Item.Properties()));
	public static final Item SOUL_CRYSTAL = register("soul_crystal", new Item(new Item.Properties()));
	public static final Item LOST_PAGE = register("lost_page", new hu.kriwdi.herobrine.item.LostPageItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
	public static final Item SOUL_LIGHT_LANTERN = register("soul_light_lantern", new hu.kriwdi.herobrine.item.SoulLightLanternItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final Item SHADOW_CHEST = register("shadow_chest", new BlockItem(ModBlocks.SHADOW_CHEST, new Item.Properties()));
	public static final Item SHADOWITE_ORE = register("shadowite_ore", new BlockItem(ModBlocks.SHADOWITE_ORE, new Item.Properties()));
	public static final Item SHADOWITE_BLOCK = register("shadowite_block", new BlockItem(ModBlocks.SHADOWITE_BLOCK, new Item.Properties()));
	public static final Item SOUL_CRYSTAL_ORE = register("soul_crystal_ore", new BlockItem(ModBlocks.SOUL_CRYSTAL_ORE, new Item.Properties()));
	public static final Item SOUL_CRYSTAL_BLOCK = register("soul_crystal_block", new BlockItem(ModBlocks.SOUL_CRYSTAL_BLOCK, new Item.Properties()));
	public static final Item NULL_SHARD_ORE = register("null_shard_ore", new BlockItem(ModBlocks.NULL_SHARD_ORE, new Item.Properties()));
	// --- Nullit (a legritkább érc) ---
	public static final Item RAW_NULLITE = register("raw_nullite", new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_INGOT = register("nullite_ingot", new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_UPGRADE_SMITHING_TEMPLATE = register("nullite_upgrade_smithing_template", new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_ORE = register("nullite_ore", new BlockItem(ModBlocks.NULLITE_ORE, new Item.Properties().fireResistant()));
	public static final Item NULLITE_BLOCK = register("nullite_block", new BlockItem(ModBlocks.NULLITE_BLOCK, new Item.Properties().fireResistant()));
	public static final Item NULLITE_SWORD = register("nullite_sword", new hu.kriwdi.herobrine.item.NulliteSwordItem(ModGear.NULLITE, new Item.Properties().fireResistant().rarity(Rarity.EPIC)
			.attributes(net.minecraft.world.item.SwordItem.createAttributes(ModGear.NULLITE, 3, -2.4F))));
	public static final Item NULLITE_PICKAXE = register("nullite_pickaxe", new net.minecraft.world.item.PickaxeItem(ModGear.NULLITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.NULLITE, 1.0F, -2.8F)).fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_AXE = register("nullite_axe", new net.minecraft.world.item.AxeItem(ModGear.NULLITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.NULLITE, 5.0F, -3.0F)).fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_SHOVEL = register("nullite_shovel", new net.minecraft.world.item.ShovelItem(ModGear.NULLITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.NULLITE, 1.5F, -3.0F)).component(net.minecraft.core.component.DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(true)).fireResistant().rarity(Rarity.EPIC)));
	public static final Item NULLITE_HOE = register("nullite_hoe", new net.minecraft.world.item.HoeItem(ModGear.NULLITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.NULLITE, -4.0F, 0.0F)).component(net.minecraft.core.component.DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(true)).fireResistant().rarity(Rarity.EPIC)));
	public static final Item BLESSED_CANDLE = register("blessed_candle", new BlockItem(ModBlocks.BLESSED_CANDLE, new Item.Properties()));
	public static final Item RITUAL_TABLE = register("ritual_table", new BlockItem(ModBlocks.RITUAL_TABLE, new Item.Properties()));
	public static final Item HEROBRINE_STATUE = register("herobrine_statue", new BlockItem(ModBlocks.HEROBRINE_STATUE, new Item.Properties()));

	// --- Árnyit eszközök és páncél, új fegyverek ---
	public static final Item SHADOWITE_SWORD = register("shadowite_sword", new net.minecraft.world.item.SwordItem(ModGear.SHADOWITE, new Item.Properties().attributes(net.minecraft.world.item.SwordItem.createAttributes(ModGear.SHADOWITE, 3, -2.4F))));
	public static final Item SHADOWITE_PICKAXE = register("shadowite_pickaxe", new net.minecraft.world.item.PickaxeItem(ModGear.SHADOWITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.SHADOWITE, 1.0F, -2.8F))));
	public static final Item SHADOWITE_AXE = register("shadowite_axe", new net.minecraft.world.item.AxeItem(ModGear.SHADOWITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.SHADOWITE, 5.0F, -3.0F))));
	public static final Item SHADOWITE_SHOVEL = register("shadowite_shovel", new net.minecraft.world.item.ShovelItem(ModGear.SHADOWITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.SHADOWITE, 1.5F, -3.0F))));
	public static final Item SHADOWITE_HOE = register("shadowite_hoe", new net.minecraft.world.item.HoeItem(ModGear.SHADOWITE, new Item.Properties().attributes(net.minecraft.world.item.DiggerItem.createAttributes(ModGear.SHADOWITE, -3.5F, 0.0F))));
	public static final Item SHADOWITE_HELMET = register("shadowite_helmet", new net.minecraft.world.item.ArmorItem(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.ArmorItem.Type.HELMET, new Item.Properties().durability(net.minecraft.world.item.ArmorItem.Type.HELMET.getDurability(35))));
	public static final Item SHADOWITE_CHESTPLATE = register("shadowite_chestplate", new net.minecraft.world.item.ArmorItem(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE.getDurability(35))));
	public static final Item SHADOWITE_LEGGINGS = register("shadowite_leggings", new net.minecraft.world.item.ArmorItem(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, new Item.Properties().durability(net.minecraft.world.item.ArmorItem.Type.LEGGINGS.getDurability(35))));
	public static final Item SHADOWITE_BOOTS = register("shadowite_boots", new net.minecraft.world.item.ArmorItem(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.ArmorItem.Type.BOOTS, new Item.Properties().durability(net.minecraft.world.item.ArmorItem.Type.BOOTS.getDurability(35))));
	public static final Item BLESSED_SWORD = register("blessed_sword", new hu.kriwdi.herobrine.item.BlessedSwordItem(ModGear.BLESSED, new Item.Properties().rarity(Rarity.UNCOMMON)
			.attributes(net.minecraft.world.item.SwordItem.createAttributes(ModGear.BLESSED, 3, -2.4F))));
	public static final Item SOUL_SCYTHE = register("soul_scythe", new hu.kriwdi.herobrine.item.SoulScytheItem(ModGear.SHADOWITE, new Item.Properties().rarity(Rarity.RARE)
			.attributes(net.minecraft.world.item.SwordItem.createAttributes(ModGear.SHADOWITE, 5, -3.0F))));
	public static final Item NULL_DAGGER = register("null_dagger", new hu.kriwdi.herobrine.item.NullDaggerItem(ModGear.NULL, new Item.Properties().fireResistant().rarity(Rarity.EPIC)
			.attributes(net.minecraft.world.item.SwordItem.createAttributes(ModGear.NULL, 1, -1.4F))));
	public static final Item HOLY_ARROW = register("holy_arrow", new hu.kriwdi.herobrine.item.HolyArrowItem(new Item.Properties()));
	public static final Item SOUL_ELIXIR = register("soul_elixir",
			new SoulElixirItem(new Item.Properties().stacksTo(8).rarity(Rarity.UNCOMMON)));

	// --- Csak megszerezhető (nem craftolható) tárgyak ---
	public static final Item FORGOTTEN_MAP = register("forgotten_map",
			new ForgottenMapItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
	public static final Item SHADOW_BLADE = register("shadow_blade",
			new ShadowBladeItem(Tiers.NETHERITE, new Item.Properties().fireResistant().rarity(Rarity.EPIC)
					.attributes(SwordItem.createAttributes(Tiers.NETHERITE, 6, -2.2F))));
	public static final Item THUNDER_STAFF = register("thunder_staff",
			new ThunderStaffItem(new Item.Properties().durability(128).fireResistant().rarity(Rarity.EPIC)));
	public static final Item WHITE_EYE = register("white_eye",
			new WhiteEyeItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	public static final Item HEROBRINE_HEART = register("herobrine_heart",
			new HerobrineHeartItem(new Item.Properties().stacksTo(16).fireResistant().rarity(Rarity.EPIC)));
	public static final Item HEROBRINE_RELIC = register("herobrine_relic",
			new BlockItem(ModBlocks.HEROBRINE_RELIC, new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

	public static final Item HEROBRINE_HEAD = register("herobrine_head",
			new BlockItem(ModBlocks.HEROBRINE_HEAD, new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

	public static final Item HEROBRINE_DISC = register("herobrine_disc",
			new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(
					net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, HerobrineMod.id("herobrine")))));

	public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, HerobrineMod.id("main"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup.herobrine"))
					.icon(() -> new ItemStack(ModItems.JOURNAL))
					.displayItems((params, output) -> { TAB_ITEMS.forEach(output::accept); hu.kriwdi.herobrine.darkness.DarkBlocks.ITEMS.forEach(output::accept); hu.kriwdi.herobrine.world.BiomeBlocks.ITEMS.forEach(output::accept); })
					.build());

	private static Item egg(String name, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, int primary, int secondary) {
		Item item = register(name + "_spawn_egg", new SpawnEggItem(type, primary, secondary, new Item.Properties()));
		EGGS.add(item);
		return item;
	}

	private static Item register(String name, Item item) {
		Item registered = Registry.register(BuiltInRegistries.ITEM, HerobrineMod.id(name), item);
		TAB_ITEMS.add(registered);
		return registered;
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
			entries.accept(CULTIST_SPAWN_EGG);
			EGGS.forEach(entries::accept);
		});
	}

	private ModItems() {
	}
}
