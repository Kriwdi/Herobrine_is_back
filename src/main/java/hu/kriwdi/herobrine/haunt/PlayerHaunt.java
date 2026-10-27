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
		return tag;
	}

	public static PlayerHaunt load(CompoundTag tag) {
		PlayerHaunt haunt = new PlayerHaunt();
		haunt.setLevel(tag.getFloat("Level"));
		haunt.angry = tag.getBoolean("Angry");
		haunt.appearances = tag.getInt("Appearances");
		haunt.sightings = tag.getInt("Sightings");
		haunt.offered = tag.getFloat("Offered");
		return haunt;
	}
}
