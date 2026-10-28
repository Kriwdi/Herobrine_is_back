package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.ModItems;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.Map;

/** Leírás a nullit eszközök képességeiről (a tárgy neve alatt). */
public final class NulliteTooltips {
	/** Éjkő eszközök, szett és a különleges ételek leírása. */
	private static final Map<Item, String> EXTRA = new java.util.HashMap<>();

	public static void init() {
		EXTRA.put(hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_SWORD, "item.herobrine.nightstone.sword.desc");
		EXTRA.put(hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_PICKAXE, "item.herobrine.nightstone.pickaxe.desc");
		EXTRA.put(hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_AXE, "item.herobrine.nightstone.axe.desc");
		EXTRA.put(hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_SHOVEL, "item.herobrine.nightstone.shovel.desc");
		EXTRA.put(hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_HOE, "item.herobrine.nightstone.hoe.desc");
		for (Item armor : new Item[]{hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_HELMET, hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_CHESTPLATE,
				hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_LEGGINGS, hu.kriwdi.herobrine.darkness.DarkGear.NIGHTSTONE_BOOTS}) {
			EXTRA.put(armor, "item.herobrine.nightstone.set.desc");
		}
		for (String food : new String[]{"glowcap_soup", "lantern_fish_fillet", "cooked_lantern_fish", "heartstone_pie", "crystal_tonic", "white_fruit",
				"blessed_bread", "sacrificial_feast", "ashen_roast", "void_fruit", "light_crystal_arrow", "ashcoal_torch"}) {
			net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(hu.kriwdi.herobrine.HerobrineMod.id(food))
					.ifPresent(item -> EXTRA.put(item, "item.herobrine." + food + ".desc"));
		}
		Map<Item, String> keys = Map.of(ModItems.NULLITE_PICKAXE, "pickaxe", ModItems.NULLITE_AXE, "axe", ModItems.NULLITE_SHOVEL, "shovel",
				ModItems.NULLITE_HOE, "hoe", ModItems.NULLITE_SWORD, "sword", ModItems.NULLITE_UPGRADE_SMITHING_TEMPLATE, "template");
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			String key = keys.get(stack.getItem());
			int at = Math.min(1, lines.size());
			if (key != null) {
				lines.add(at, Component.translatable("item.herobrine.nullite." + key + ".desc").withStyle(ChatFormatting.LIGHT_PURPLE));
				return;
			}
			String extra = EXTRA.get(stack.getItem());
			if (extra != null) lines.add(at, Component.translatable(extra).withStyle(extra.contains("nightstone") ? ChatFormatting.DARK_AQUA : ChatFormatting.GRAY));
		});
	}

	private NulliteTooltips() {
	}
}
