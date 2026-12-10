package hu.kriwdi.herobrine.haunt;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;

/**
 * "Elveszett" tárgyak, amiket Herobrine visszahoz (a kopogás után a küszöbön). Mindig olcsó dolog: egy darab
 * a játékos saját hétköznapi holmijából, vagy egy kopott régi szerszám a nevével. Értékes tárgyat sosem másol.
 */
public final class LostItems {
	public static ItemStack pick(ServerPlayer player, RandomSource random) {
		List<ItemStack> common = new ArrayList<>();
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.isEmpty() || stack.getMaxStackSize() < 16 || stack.getRarity() != Rarity.COMMON
					|| stack.has(DataComponents.CUSTOM_NAME) || stack.isEnchanted()) continue;
			common.add(stack);
		}
		if (!common.isEmpty() && random.nextFloat() < 0.6F) {
			return common.get(random.nextInt(common.size())).copyWithCount(1);
		}
		ItemStack old = switch (random.nextInt(4)) {
			case 0 -> new ItemStack(Items.WOODEN_PICKAXE);
			case 1 -> new ItemStack(Items.WOODEN_SWORD);
			case 2 -> new ItemStack(Items.STONE_SHOVEL);
			default -> new ItemStack(Items.LEATHER_HELMET);
		};
		if (old.isDamageableItem()) old.setDamageValue(old.getMaxDamage() - 1 - random.nextInt(Math.max(1, old.getMaxDamage() / 8)));
		old.set(DataComponents.CUSTOM_NAME, Component.translatable("item.herobrine.lost_name", player.getScoreboardName()));
		return old;
	}

	private LostItems() {
	}
}
