package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Átkozott tárgyak (#herobrine:cursed): amíg nálad vannak, lassan emelik a mérőt (percenként, max +1).
 * Ha ládába zárod őket és üres kézzel nézel rájuk, egyszer egy nap csökken a szint ("elzártad").
 */
public final class CursedItems {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(CursedItems::reset);
	}

	public static final TagKey<Item> CURSED = TagKey.create(Registries.ITEM, HerobrineMod.id("cursed"));
	private static final Map<UUID, Long> SEALED_DAY = new HashMap<>();

	public static boolean isCursed(net.minecraft.world.item.ItemStack stack) {
		return stack.is(CURSED) || hu.kriwdi.herobrine.item.OldPickaxeItem.isCursed(stack);
	}

	public static int count(Container container) {
		int stacks = 0;
		for (int i = 0; i < container.getContainerSize(); i++) {
			if (isCursed(container.getItem(i))) stacks++;
		}
		return stacks;
	}

	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		boolean minute = server.getTickCount() % 1200 == 0;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			int carried = count(player.getInventory());
			if (minute && carried > 0 && !haunt.appeased) {
				HauntLog.change(player, haunt, Math.min(1F, 0.3F * carried), "cursed");
				data.setDirty();
			}
			if (carried == 0 && player.containerMenu instanceof ChestMenu chest && count(chest.getContainer()) > 0) {
				long day = Compat.dayTime(server.overworld()) / 24000L;
				Long last = SEALED_DAY.get(player.getUUID());
				if (last == null || last < day) {
					SEALED_DAY.put(player.getUUID(), day);
					float was = haunt.level();
					haunt.setLevel(Math.max(0F, haunt.level() - 2F));
					HauntLog.note(player, haunt.level() - was, "sealed");
					Compat.actionBar(player, Component.translatable("cursed.herobrine.sealed").withStyle(ChatFormatting.DARK_AQUA));
					data.setDirty();
				}
			}
		}
	}

	public static void reset() {
		SEALED_DAY.clear();
	}

	private CursedItems() {
	}
}
