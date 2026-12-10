package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.network.HauntLogPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Kísértés-napló: a mérő alatt egy rövid, halványuló sor mutatja, mi változtatott a szinten
 * (pl. "+3 – kiraboltál egy kriptát"). Így átlátható, mitől nő és mitől csökken.
 */
public final class HauntLog {
	/** Változtatás és naplózás egyben: a ténylegesen bekövetkezett változást küldi. */
	public static void change(ServerPlayer player, PlayerHaunt haunt, float delta, String key) {
		float before = haunt.level();
		haunt.add(delta);
		note(player, haunt.level() - before, key);
	}

	/** Csak naplózás (a szintet a hívó már beállította). */
	public static void note(ServerPlayer player, float delta, String key) {
		if (player == null || Math.abs(delta) < 0.1F || !ServerPlayNetworking.canSend(player, HauntLogPayload.TYPE)) return;
		ServerPlayNetworking.send(player, new HauntLogPayload(delta, key));
	}

	private HauntLog() {
	}
}
