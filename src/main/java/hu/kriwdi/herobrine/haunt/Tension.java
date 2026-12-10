package hu.kriwdi.herobrine.haunt;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A "rendező" feszültség-görbéje játékosonként: a jelenségek ne zúduljanak egymásra.
 * - Minden esemény után kötelező csend jön (nagyobb esemény után hosszabb). A fázis rövidíti: a Huntban sűrűbb.
 * - A feszültség az eseményekkel nő és lassan csillapodik; magas feszültségnél csak apró jelek jöhetnek,
 *   így egy nagy esemény után a dolgok lassan építkeznek újra.
 * - Ugyanaz a jelenség nem ismétlődik, amíg a legutóbbi néhány között szerepel.
 */
public final class Tension {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Tension::reset);
	}

	public enum Weight {
		SMALL(90, 0.15F), MEDIUM(240, 0.35F), BIG(480, 0.7F);

		/** Utána ennyi másodperc csend (a fázissal skálázva). */
		final int quietSeconds;
		/** Ennyivel nő a feszültség. */
		final float tension;

		Weight(int quietSeconds, float tension) {
			this.quietSeconds = quietSeconds;
			this.tension = tension;
		}
	}

	/** Ennyi legutóbbi jelenség nem ismétlődhet. */
	private static final int MEMORY = 5;
	/** Ennyit csillapodik a feszültség percenként. */
	private static final float DECAY_PER_MINUTE = 0.12F;

	private static final class State {
		float tension;
		long updated;
		long quietUntil;
		final ArrayDeque<String> recent = new ArrayDeque<>();

		float tension(long now) {
			float minutes = Math.max(0L, now - updated) / 1200F;
			tension = Math.max(0F, tension - minutes * DECAY_PER_MINUTE);
			updated = now;
			return tension;
		}
	}

	private static final Map<UUID, State> STATES = new HashMap<>();

	private static State state(ServerPlayer player) {
		return STATES.computeIfAbsent(player.getUUID(), id -> new State());
	}

	private static long now(ServerPlayer player) {
		return player.level().getServer().getTickCount();
	}

	/** Lejárt-e a csend, vagyis jöhet-e bármilyen új jelenség. */
	public static boolean ready(ServerPlayer player) {
		return now(player) >= state(player).quietUntil;
	}

	/** Lefuthat-e most ez a jelenség: lejárt a csend, nem volt mostanában, és belefér a feszültségbe. */
	public static boolean allows(ServerPlayer player, String id, Weight weight) {
		State state = state(player);
		long now = now(player);
		if (now < state.quietUntil || state.recent.contains(id)) return false;
		float tension = state.tension(now);
		// Magas feszültségnél csak apró jelek; közepesnél nagy esemény még nem.
		if (tension >= 0.8F) return weight == Weight.SMALL;
		if (tension >= 0.45F) return weight != Weight.BIG;
		return true;
	}

	/** Egy jelenség lefutott: csend, feszültség, emlékezet. */
	public static void record(ServerPlayer player, String id, Weight weight, Phase phase) {
		State state = state(player);
		long now = now(player);
		float scale = switch (phase) {
			case HUNT -> 0.45F;
			case HOSTILE -> 0.7F;
			case MISCHIEF -> 0.9F;
			default -> 1.2F;
		};
		state.tension = Math.min(1.5F, state.tension(now) + weight.tension);
		state.quietUntil = now + (long) (weight.quietSeconds * 20L * scale);
		state.recent.addLast(id);
		while (state.recent.size() > MEMORY) state.recent.removeFirst();
	}

	/** Megjelenés (Herobrine maga): feszültséget ad, de nem kapcsol be hosszú csendet. */
	public static void recordAppearance(ServerPlayer player) {
		State state = state(player);
		long now = now(player);
		state.tension = Math.min(1.5F, state.tension(now) + 0.2F);
		state.quietUntil = Math.max(state.quietUntil, now + 20L * 45);
	}

	public static void reset() {
		STATES.clear();
	}

	private Tension() {
	}
}
