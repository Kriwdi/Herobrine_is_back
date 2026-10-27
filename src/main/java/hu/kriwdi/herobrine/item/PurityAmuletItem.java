package hu.kriwdi.herobrine.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Tiszta amulett: amíg nálad van, lassabban nő a kísértés, gyakrabban csillapodik,
 * és ritkábban jelenik meg. Naponta kopik.
 */
public class PurityAmuletItem extends Item {
	public PurityAmuletItem(Properties properties) {
		super(properties);
	}

	public static ItemStack find(ServerPlayer player, Item item) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(item)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine_visszateres.purity_amulet.desc").withStyle(ChatFormatting.GRAY));
	}
}
