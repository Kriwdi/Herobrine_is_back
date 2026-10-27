package hu.kriwdi.herobrine.haunt;

/**
 * A kísértés fázisai a játékos kísértés-szintje (0-100) alapján.
 */
public enum Phase {
	/** Még nem kísért. */
	NONE(0, 0f, 0f),
	/** 1. fázis: messziről figyel, ránézésre mindig eltűnik. */
	WATCHING(1, 1.0f, 1.0f),
	/** 2. fázis: csínytevések, közelebb jön. */
	MISCHIEF(2, 0.85f, 0.85f),
	/** 3. fázis: ellenséges, támad, nem mindig tűnik el. */
	HOSTILE(3, 0.55f, 0.55f),
	/** 4. fázis: vadászat. */
	HUNT(4, 0.3f, 0.35f);

	public final int number;
	/** Esély, hogy eltűnik, ha ránézel. */
	public final float vanishOnLook;
	/** Esély, hogy eltűnik, ha megütöd. */
	public final float vanishOnHit;

	Phase(int number, float vanishOnLook, float vanishOnHit) {
		this.number = number;
		this.vanishOnLook = vanishOnLook;
		this.vanishOnHit = vanishOnHit;
	}

	public static Phase of(float level) {
		if (level <= 0f) return NONE;
		if (level < 30f) return WATCHING;
		if (level < 60f) return MISCHIEF;
		if (level < 90f) return HOSTILE;
		return HUNT;
	}

	public boolean atLeast(Phase other) {
		return this.number >= other.number;
	}

	public String translationKey() {
		return "phase.herobrine_visszateres." + name().toLowerCase();
	}
}
