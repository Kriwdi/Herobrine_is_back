package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/**
 * A mod saját achievementjei (data/herobrine/advancement). Amelyiket
 * a játék magától nem tud észlelni, azt innen, kódból adjuk meg.
 */
public final class Achievements {

	public static void award(ServerPlayer player, String name) {
		if (player == null || player.level().getServer() == null) return;
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(HerobrineMod.id(name));
		if (holder != null) {
			player.getAdvancements().award(holder, "done");
		}
	}

	public static boolean has(ServerPlayer player, String name) {
		if (player == null || player.level().getServer() == null) return false;
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(HerobrineMod.id(name));
		return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
	}

	private Achievements() {
	}
}
