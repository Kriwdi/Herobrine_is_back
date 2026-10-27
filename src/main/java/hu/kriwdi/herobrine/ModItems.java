package hu.kriwdi.herobrine;

import hu.kriwdi.herobrine.entity.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
	public static final Item CULTIST_SPAWN_EGG = register("cultist_spawn_egg",
			new SpawnEggItem(ModEntities.CULTIST, 0x1A1416, 0xF2F2F2, new Item.Properties()));

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, HerobrineMod.id(name), item);
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(CULTIST_SPAWN_EGG));
	}

	private ModItems() {
	}
}
