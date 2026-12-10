package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.haunt.Offerings;
import hu.kriwdi.herobrine.haunt.Rituals;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Függőség nélküli "receptnézegető": Shift-tel a tárgy leírásában látszik a felajánlási értéke,
 * és hogy melyik szertartás hozzávalója. (REI/EMI/JEI nélkül is.)
 */
public final class OfferingTooltips {
	private OfferingTooltips() {
	}

	public static void init() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.isEmpty() || !Minecraft.getInstance().hasShiftDown()) return;
			float value = Offerings.value(stack);
			if (value >= 1F) {
				lines.add(Component.translatable("tooltip.herobrine.offering_value", String.format(Locale.ROOT, "%.0f", value))
						.withStyle(ChatFormatting.GOLD));
			}
			for (Rituals.Ritual ritual : Rituals.ALL) {
				Integer need = ritual.inputs().get(stack.getItem());
				if (need == null) continue;
				lines.add(Component.translatable("tooltip.herobrine.ritual_input", need,
						Component.translatable("ritual.herobrine.name." + ritual.id())).withStyle(ChatFormatting.DARK_AQUA));
			}
		});
	}
}
