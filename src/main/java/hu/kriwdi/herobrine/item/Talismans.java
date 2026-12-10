package hu.kriwdi.herobrine.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Talizmán-hely, kiegészítő mod nélkül: a gyorssáv utolsó (9.) helye, vagy a bal kéz. Az oda tett talizmán
 * (Tiszta amulett, Fehér szem) erősebben hat és lassabban kopik, mint ha csak a táskában lapul.
 * A kliens egy halvány rúna-keretet rajzol a 9. hely köré, ha talizmán van benne.
 */
public final class Talismans {
	public static final int SLOT = 8;

	public static boolean isTalisman(ItemStack stack) {
		return stack.is(hu.kriwdi.herobrine.ModItems.PURITY_AMULET) || stack.is(hu.kriwdi.herobrine.ModItems.WHITE_EYE);
	}

	/** Viselt-e (talizmán-helyen vagy bal kézben) ilyen tárgyat. */
	public static boolean worn(Player player, Item item) {
		return player.getInventory().getItem(SLOT).is(item) || player.getOffhandItem().is(item);
	}

	/** A viselt példány (vagy üres). */
	public static ItemStack wornStack(ServerPlayer player, Item item) {
		if (player.getInventory().getItem(SLOT).is(item)) return player.getInventory().getItem(SLOT);
		if (player.getOffhandItem().is(item)) return player.getOffhandItem();
		return ItemStack.EMPTY;
	}

	private Talismans() {
	}
}
