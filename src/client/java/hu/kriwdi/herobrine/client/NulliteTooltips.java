package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.ModItems;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.Map;

/** Leírás a nullit eszközök képességeiről (a tárgy neve alatt). */
public final class NulliteTooltips {
	public static void init() {
		Map<Item, String> keys = Map.of(ModItems.NULLITE_PICKAXE, "pickaxe", ModItems.NULLITE_AXE, "axe", ModItems.NULLITE_SHOVEL, "shovel",
				ModItems.NULLITE_HOE, "hoe", ModItems.NULLITE_SWORD, "sword", ModItems.NULLITE_UPGRADE_SMITHING_TEMPLATE, "template");
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			String key = keys.get(stack.getItem());
			if (key == null) return;
			int at = Math.min(1, lines.size());
			lines.add(at, Component.translatable("item.herobrine_visszateres.nullite." + key + ".desc").withStyle(ChatFormatting.LIGHT_PURPLE));
		});
	}

	private NulliteTooltips() {
	}
}
