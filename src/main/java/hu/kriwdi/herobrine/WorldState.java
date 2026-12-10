package hu.kriwdi.herobrine;

import java.util.ArrayList;
import java.util.List;

/**
 * Világ-élettartamú állapot: minden osztály, amelyik statikus mezőben tart világhoz kötött adatot,
 * a saját statikus inicializálójában bejelenti a reset-jét. Szerverleállításkor (világváltáskor) mind lefut,
 * így semmi nem "szivároghat át" az egyik világból a másikba. Amelyik osztály be sem töltődött, annak nincs is mit törölnie.
 */
public final class WorldState {
	private static final List<Runnable> RESETS = new ArrayList<>();

	private WorldState() {
	}

	public static synchronized void onReset(Runnable reset) {
		RESETS.add(reset);
	}

	public static synchronized void resetAll() {
		for (Runnable reset : List.copyOf(RESETS)) {
			try {
				reset.run();
			} catch (RuntimeException e) {
				HerobrineMod.LOGGER.error("World state reset failed", e);
			}
		}
	}

	public static synchronized int count() {
		return RESETS.size();
	}
}
