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
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
	private static final List<Item> TAB_ITEMS = new ArrayList<>();
	private static final List<Item> EGGS = new ArrayList<>();

	public static final Item CULTIST_SPAWN_EGG = egg("cultist", ModEntities.CULTIST);
	public static final Item SHADE_SPAWN_EGG = egg("shade", ModEntities.SHADE);
	public static final Item CRAWLER_SPAWN_EGG = egg("crawler", ModEntities.CRAWLER);
	public static final Item HAUNTED_MINER_SPAWN_EGG = egg("haunted_miner", ModEntities.HAUNTED_MINER);
	public static final Item KNIGHT_SPAWN_EGG = egg("knight", ModEntities.KNIGHT);
	public static final Item EXECUTIONER_SPAWN_EGG = egg("executioner", ModEntities.EXECUTIONER);
	public static final Item STALKER_SPAWN_EGG = egg("stalker", ModEntities.STALKER);
	public static final Item LOST_SOUL_SPAWN_EGG = egg("lost_soul", ModEntities.LOST_SOUL);
	public static final Item CINDER_WRAITH_SPAWN_EGG = egg("cinder_wraith", ModEntities.CINDER_WRAITH);
	public static final Item ASH_CRAWLER_SPAWN_EGG = egg("ash_crawler", ModEntities.ASH_CRAWLER);
	public static final Item BONE_RIDER_SPAWN_EGG = egg("bone_rider", ModEntities.BONE_RIDER);
	public static final Item BASALT_GOLEM_SPAWN_EGG = egg("basalt_golem", ModEntities.BASALT_GOLEM);

	public static final Item GLITCH_SPAWN_EGG = egg("glitch", ModEntities.GLITCH);
	public static final Item DELETED_SPAWN_EGG = egg("deleted", ModEntities.DELETED);
	public static final Item BONE_COLLECTOR_SPAWN_EGG = egg("bone_collector", ModEntities.BONE_COLLECTOR);
	public static final Item VOID_WALKER_SPAWN_EGG = egg("void_walker", ModEntities.VOID_WALKER);
	public static final Item FRAGMENT_SPAWN_EGG = egg("fragment", ModEntities.FRAGMENT);
	public static final Item NULL_SENTINEL_SPAWN_EGG = egg("null_sentinel", ModEntities.NULL_SENTINEL);
	public static final Item SHADOW_CROW_SPAWN_EGG = egg("shadow_crow", ModEntities.SHADOW_CROW);
	public static final Item SOUL_OWL_SPAWN_EGG = egg("soul_owl", ModEntities.SOUL_OWL);
	public static final Item THE_DARKNESS_SPAWN_EGG = egg("the_darkness", ModEntities.THE_DARKNESS);
	public static final Item ASH_SHEPHERD_SPAWN_EGG = egg("ash_shepherd", ModEntities.ASH_SHEPHERD);
	public static final Item THOUSAND_EYED_SPAWN_EGG = egg("thousand_eyed", ModEntities.THOUSAND_EYED);
	public static final Item GLASS_COLOSSUS_SPAWN_EGG = egg("glass_colossus", ModEntities.GLASS_COLOSSUS);
	public static final Item BEATING_HEART_SPAWN_EGG = egg("beating_heart", ModEntities.BEATING_HEART);
	public static final Item LAST_KING_SPAWN_EGG = egg("last_king", ModEntities.LAST_KING);
	public static final Item BONE_WORM_SPAWN_EGG = egg("bone_worm", ModEntities.BONE_WORM);
	public static final Item ABYSSAL_SPAWN_EGG = egg("abyssal", ModEntities.ABYSSAL);
	public static final Item SILENT_ONE_SPAWN_EGG = egg("silent_one", ModEntities.SILENT_ONE);
	public static final Item LIGHT_MOTH_SPAWN_EGG = egg("light_moth", ModEntities.LIGHT_MOTH);
	public static final Item LANTERN_FISH_SPAWN_EGG = egg("lantern_fish", ModEntities.LANTERN_FISH);
	public static final Item SHADOW_WOLF_SPAWN_EGG = egg("shadow_wolf", ModEntities.SHADOW_WOLF);
	public static final Item WATCHING_EYE_SPAWN_EGG = egg("watching_eye", ModEntities.WATCHING_EYE);
	public static final Item ASH_WANDERER_SPAWN_EGG = egg("ash_wanderer", ModEntities.ASH_WANDERER);
	public static final Item GLASS_SPIDER_SPAWN_EGG = egg("glass_spider", ModEntities.GLASS_SPIDER);
	public static final Item HEART_LEECH_SPAWN_EGG = egg("heart_leech", ModEntities.HEART_LEECH);
	public static final Item GHOST_CITIZEN_SPAWN_EGG = egg("ghost_citizen", ModEntities.GHOST_CITIZEN);
	public static final Item BONE_SCORPION_SPAWN_EGG = egg("bone_scorpion", ModEntities.BONE_SCORPION);
	public static final Item ABYSS_EEL_SPAWN_EGG = egg("abyss_eel", ModEntities.ABYSS_EEL);
	public static final Item MUTE_SPAWN_EGG = egg("mute", ModEntities.MUTE);
	public static final Item BARKGUARD_SPAWN_EGG = egg("barkguard", ModEntities.BARKGUARD);
	public static final Item SPIKED_FLOATER_SPAWN_EGG = egg("spiked_floater", ModEntities.SPIKED_FLOATER);
	public static final Item LIGHT_EATER_SPAWN_EGG = egg("light_eater", ModEntities.LIGHT_EATER);
	public static final Item LIGHT_HUNTER_SPAWN_EGG = egg("light_hunter", ModEntities.LIGHT_HUNTER);
	public static final Item ECHO_SPAWN_EGG = egg("echo", ModEntities.ECHO);
	public static final Item NIGHT_STRIDER_SPAWN_EGG = egg("night_strider", ModEntities.NIGHT_STRIDER);

	public static final Item WARD_TORCH = register("ward_torch",
			p -> new BlockItem(ModBlocks.WARD_TORCH, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item SOUL_WARD_TORCH = register("soul_ward_torch",
			p -> new BlockItem(ModBlocks.SOUL_WARD_TORCH, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item NIGHTSTONE_WARD_TORCH = register("nightstone_ward_torch",
			p -> new BlockItem(ModBlocks.NIGHTSTONE_WARD_TORCH, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.RARE));
	public static final Item PURITY_AMULET = register("purity_amulet",
			PurityAmuletItem::new, new Item.Properties().durability(30).rarity(Rarity.UNCOMMON));
	public static final Item HOLY_WATER = register("holy_water",
			HolyWaterItem::new, new Item.Properties().stacksTo(16));
	public static final Item JOURNAL = register("journal",
			JournalItem::new, new Item.Properties().stacksTo(1));
	public static final Item SHADOW_COMPASS = register("shadow_compass",
			ShadowCompassItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	public static final Item HEROBRINE_MASK = register("herobrine_mask",
			HerobrineMaskItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).equippable(net.minecraft.world.entity.EquipmentSlot.HEAD));
	public static final Item BLESSED_BELL = register("blessed_bell",
			BlessedBellItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item SOUL_TRAP = register("soul_trap",
			SoulTrapItem::new, new Item.Properties().stacksTo(16));
	public static final Item FILLED_SOUL_TRAP = register("filled_soul_trap",
			FilledSoulTrapItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).craftRemainder(SOUL_TRAP));
	public static final Item NULL_SHARD = register("null_shard",
			Item::new, new Item.Properties().rarity(Rarity.RARE));
	public static final Item SHADOWITE_SHARD = register("shadowite_shard", Item::new, new Item.Properties());
	public static final Item SOUL_CRYSTAL = register("soul_crystal", Item::new, new Item.Properties());
	public static final Item LOST_PAGE = register("lost_page", hu.kriwdi.herobrine.item.LostPageItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item SOUL_LIGHT_LANTERN = register("soul_light_lantern", hu.kriwdi.herobrine.item.SoulLightLanternItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item SHADOW_CHEST = register("shadow_chest", p -> new BlockItem(ModBlocks.SHADOW_CHEST, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item SHADOWITE_ORE = register("shadowite_ore", p -> new BlockItem(ModBlocks.SHADOWITE_ORE, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item SHADOWITE_BLOCK = register("shadowite_block", p -> new BlockItem(ModBlocks.SHADOWITE_BLOCK, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item SOUL_CRYSTAL_ORE = register("soul_crystal_ore", p -> new BlockItem(ModBlocks.SOUL_CRYSTAL_ORE, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item SOUL_CRYSTAL_BLOCK = register("soul_crystal_block", p -> new BlockItem(ModBlocks.SOUL_CRYSTAL_BLOCK, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item NULL_SHARD_ORE = register("null_shard_ore", p -> new BlockItem(ModBlocks.NULL_SHARD_ORE, p), new Item.Properties().useBlockDescriptionPrefix());
	// --- Nullit (a legritkább érc) ---
	public static final Item RAW_NULLITE = register("raw_nullite", Item::new, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_INGOT = register("nullite_ingot", Item::new, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_UPGRADE_SMITHING_TEMPLATE = register("nullite_upgrade_smithing_template", Item::new, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_ORE = register("nullite_ore", p -> new BlockItem(ModBlocks.NULLITE_ORE, p), new Item.Properties().useBlockDescriptionPrefix().fireResistant());
	public static final Item NULLITE_BLOCK = register("nullite_block", p -> new BlockItem(ModBlocks.NULLITE_BLOCK, p), new Item.Properties().useBlockDescriptionPrefix().fireResistant());
	public static final Item NULLITE_SWORD = register("nullite_sword", hu.kriwdi.herobrine.item.NulliteSwordItem::new, new Item.Properties().sword(ModGear.NULLITE, 3.0F, -2.4F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_PICKAXE = register("nullite_pickaxe", Item::new, new Item.Properties().pickaxe(ModGear.NULLITE, 1.0F, -2.8F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_AXE = register("nullite_axe", Item::new, new Item.Properties().axe(ModGear.NULLITE, 5.0F, -3.0F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_SHOVEL = register("nullite_shovel", Item::new, new Item.Properties().shovel(ModGear.NULLITE, 1.5F, -3.0F).component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE).fireResistant().rarity(Rarity.EPIC));
	public static final Item NULLITE_HOE = register("nullite_hoe", Item::new, new Item.Properties().hoe(ModGear.NULLITE, -4.0F, 0.0F).component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE).fireResistant().rarity(Rarity.EPIC));
	public static final Item BLESSED_CANDLE = register("blessed_candle", p -> new BlockItem(ModBlocks.BLESSED_CANDLE, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item RITUAL_TABLE = register("ritual_table", p -> new BlockItem(ModBlocks.RITUAL_TABLE, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item HEROBRINE_TROPHY = register("herobrine_trophy", p -> new BlockItem(ModBlocks.HEROBRINE_TROPHY, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
	public static final Item NULL_TROPHY = register("null_trophy", p -> new BlockItem(ModBlocks.NULL_TROPHY, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
	public static final Item DARKNESS_TROPHY = register("darkness_trophy", p -> new BlockItem(ModBlocks.DARKNESS_TROPHY, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
	public static final Item HEROBRINE_FIGURE = register("herobrine_figure", p -> new BlockItem(ModBlocks.HEROBRINE_FIGURE, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item HAUNTED_MIRROR = register("haunted_mirror", p -> new BlockItem(ModBlocks.HAUNTED_MIRROR, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.UNCOMMON));
	public static final Item SALT = register("salt", p -> new BlockItem(ModBlocks.SALT_LINE, p), new Item.Properties());
	public static final Item HEROBRINE_STATUE = register("herobrine_statue", p -> new BlockItem(ModBlocks.HEROBRINE_STATUE, p), new Item.Properties().useBlockDescriptionPrefix());

	// --- Árnyit eszközök és páncél, új fegyverek ---
	public static final Item SHADOWITE_SWORD = register("shadowite_sword", Item::new, new Item.Properties().sword(ModGear.SHADOWITE, 3.0F, -2.4F));
	public static final Item SHADOWITE_PICKAXE = register("shadowite_pickaxe", Item::new, new Item.Properties().pickaxe(ModGear.SHADOWITE, 1.0F, -2.8F));
	public static final Item SHADOWITE_AXE = register("shadowite_axe", Item::new, new Item.Properties().axe(ModGear.SHADOWITE, 5.0F, -3.0F));
	public static final Item SHADOWITE_SHOVEL = register("shadowite_shovel", Item::new, new Item.Properties().shovel(ModGear.SHADOWITE, 1.5F, -3.0F));
	public static final Item SHADOWITE_HOE = register("shadowite_hoe", Item::new, new Item.Properties().hoe(ModGear.SHADOWITE, -3.5F, 0.0F));
	public static final Item SHADOWITE_HELMET = register("shadowite_helmet", Item::new, new Item.Properties().humanoidArmor(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.equipment.ArmorType.HELMET));
	public static final Item SHADOWITE_CHESTPLATE = register("shadowite_chestplate", Item::new, new Item.Properties().humanoidArmor(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE));
	public static final Item SHADOWITE_LEGGINGS = register("shadowite_leggings", Item::new, new Item.Properties().humanoidArmor(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.equipment.ArmorType.LEGGINGS));
	public static final Item SHADOWITE_BOOTS = register("shadowite_boots", Item::new, new Item.Properties().humanoidArmor(ModGear.SHADOWITE_ARMOR, net.minecraft.world.item.equipment.ArmorType.BOOTS));
	public static final Item BLOOD_SHARD = register("blood_shard", hu.kriwdi.herobrine.item.BloodShardItem::new, new Item.Properties().rarity(Rarity.RARE));
	public static final Item LANTERN_OF_TRUTH = register("lantern_of_truth", hu.kriwdi.herobrine.item.LanternOfTruthItem::new, new Item.Properties().durability(600).rarity(Rarity.RARE));
	public static final Item OLD_PICKAXE = register("old_pickaxe", hu.kriwdi.herobrine.item.OldPickaxeItem::new, new Item.Properties().pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F).rarity(Rarity.EPIC));
	public static final Item BLESSED_SWORD = register("blessed_sword", hu.kriwdi.herobrine.item.BlessedSwordItem::new, new Item.Properties().sword(ModGear.BLESSED, 3.0F, -2.4F).rarity(Rarity.UNCOMMON));
	public static final Item SOUL_SCYTHE = register("soul_scythe", hu.kriwdi.herobrine.item.SoulScytheItem::new, new Item.Properties().sword(ModGear.SHADOWITE, 5.0F, -3.0F).rarity(Rarity.RARE));
	public static final Item NULL_DAGGER = register("null_dagger", hu.kriwdi.herobrine.item.NullDaggerItem::new, new Item.Properties().sword(ModGear.NULL, 1.0F, -1.4F).fireResistant().rarity(Rarity.EPIC));
	public static final Item HOLY_ARROW = register("holy_arrow", hu.kriwdi.herobrine.item.HolyArrowItem::new, new Item.Properties());
	public static final Item SOUL_ELIXIR = register("soul_elixir",
			SoulElixirItem::new, new Item.Properties().stacksTo(8).rarity(Rarity.UNCOMMON));

	// --- Csak megszerezhető (nem craftolható) tárgyak ---
	public static final Item FORGOTTEN_MAP = register("forgotten_map",
			ForgottenMapItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item SHADOW_BLADE = register("shadow_blade",
			ShadowBladeItem::new, new Item.Properties().sword(ToolMaterial.NETHERITE, 6, -2.2F).fireResistant().rarity(Rarity.EPIC));
	public static final Item THUNDER_STAFF = register("thunder_staff",
			ThunderStaffItem::new, new Item.Properties().durability(128).fireResistant().rarity(Rarity.EPIC));
	public static final Item WHITE_EYE = register("white_eye",
			WhiteEyeItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	public static final Item HEROBRINE_HEART = register("herobrine_heart",
			HerobrineHeartItem::new, new Item.Properties().stacksTo(16).fireResistant().rarity(Rarity.EPIC));
	public static final Item HEROBRINE_RELIC = register("herobrine_relic",
			p -> new BlockItem(ModBlocks.HEROBRINE_RELIC, p), new Item.Properties().useBlockDescriptionPrefix().fireResistant().rarity(Rarity.EPIC));

	public static final Item HEROBRINE_HEAD = register("herobrine_head",
			p -> new BlockItem(ModBlocks.HEROBRINE_HEAD, p), new Item.Properties().useBlockDescriptionPrefix().fireResistant().rarity(Rarity.EPIC));

	public static final Item HEROBRINE_DISC = register("herobrine_disc",
			Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(
					ResourceKey.create(Registries.JUKEBOX_SONG, HerobrineMod.id("herobrine"))));

	public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, HerobrineMod.id("main"),
			FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup.herobrine"))
					.icon(() -> new ItemStack(ModItems.JOURNAL))
					.displayItems((params, output) -> { TAB_ITEMS.forEach(output::accept); hu.kriwdi.herobrine.darkness.DarkBlocks.ITEMS.forEach(output::accept); hu.kriwdi.herobrine.world.BiomeBlocks.ITEMS.forEach(output::accept); })
					.build());

	private static Item egg(String name, EntityType<? extends net.minecraft.world.entity.Mob> type) {
		Item item = register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(type));
		EGGS.add(item);
		return item;
	}

	private static Item register(String name, Function<Item.Properties, ? extends Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HerobrineMod.id(name));
		Item registered = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		TAB_ITEMS.add(registered);
		return registered;
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> EGGS.forEach(entries::accept));
	}

	private ModItems() {
	}
}
