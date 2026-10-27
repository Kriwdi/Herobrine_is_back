package hu.kriwdi.herobrine.haunt;

import net.minecraft.nbt.CompoundTag;

/**
 * Egy játékos kísértési állapota. Játékosonként külön tárolódik,
 * és nem nullázódik, ha Herobrine közben mást vesz célba.
 */
public class PlayerHaunt {
	public static final float MAX = 100f;

	private float level;
	/** Oltárral idézte meg: bosszúsabb. */
	public boolean angry;
	public long lastAppearTick = -100000L;
	public long lastOddityTick = -100000L;
	public int appearances;
	public int sightings;
	/** Mostanában felajánlott érték (áldozati kút), naponta felére csökken. */
	public float offered;
	/** Kiengesztelve (enchantolt aranyalmával): barátságos. */
	public boolean appeased;
	/** Sértések száma kiengesztelt állapotban. */
	public int offenses;
	/** Mikor fosztott ki utoljára egy Herobrine ládát (nem mentődik). */
	public long lootedTick = -100000L;
	/** Meddig üldözi teljes erővel (játékidő, tick), mert elmenekült a boss elől. */
	public long huntUntil;
	/** Barátságos állapotban egyszer már figyelmeztetett (megütötték). */
	public boolean warned;

	public float level() {
		return level;
	}

	public void setLevel(float value) {
		level = Math.max(0f, Math.min(MAX, value));
	}

	public void add(float amount) {
		setLevel(level + amount);
	}

	public Phase phase() {
		return Phase.of(level);
	}

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putFloat("Level", level);
		tag.putBoolean("Angry", angry);
		tag.putInt("Appearances", appearances);
		tag.putInt("Sightings", sightings);
		tag.putFloat("Offered", offered);
		tag.putBoolean("Appeased", appeased);
		tag.putInt("Offenses", offenses);
		tag.putLong("HuntUntil", huntUntil);
		tag.putBoolean("Warned", warned);
		return tag;
	}

	public static PlayerHaunt load(CompoundTag tag) {
		PlayerHaunt haunt = new PlayerHaunt();
		haunt.setLevel(tag.getFloatOr("Level", 0F));
		haunt.angry = tag.getBooleanOr("Angry", false);
		haunt.appearances = tag.getIntOr("Appearances", 0);
		haunt.sightings = tag.getIntOr("Sightings", 0);
		haunt.offered = tag.getFloatOr("Offered", 0F);
		haunt.appeased = tag.getBooleanOr("Appeased", false);
		haunt.offenses = tag.getIntOr("Offenses", 0);
		haunt.huntUntil = tag.getLongOr("HuntUntil", 0L);
		haunt.warned = tag.getBooleanOr("Warned", false);
		return haunt;
	}
}
