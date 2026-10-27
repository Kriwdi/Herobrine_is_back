package hu.kriwdi.herobrine;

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

	public static final Item CULTIST_SPAWN_EGG = register("cultist_spawn_egg",
			new SpawnEggItem(ModEntities.CULTIST, 0x1A1416, 0xF2F2F2, new Item.Properties()));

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

	public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, HerobrineMod.id("main"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup.herobrine_visszateres"))
					.icon(() -> new ItemStack(ModItems.JOURNAL))
					.displayItems((params, output) -> TAB_ITEMS.forEach(output::accept))
					.build());

	private static Item register(String name, Item item) {
		Item registered = Registry.register(BuiltInRegistries.ITEM, HerobrineMod.id(name), item);
		TAB_ITEMS.add(registered);
		return registered;
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(CULTIST_SPAWN_EGG));
	}

	private ModItems() {
	}
}
