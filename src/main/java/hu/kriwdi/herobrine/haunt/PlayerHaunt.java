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
	/** A Herobrine lemez miatt a haragja fokozatosan 100-ig nő. */
	public boolean rising;
	/** Tanuló Herobrine: hol tölti az idejét (hely -> mintavételek száma). */
	public final java.util.Map<Long, Integer> hotspots = new java.util.HashMap<>();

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
		tag.putBoolean("Rising", rising);
		long[] cells = new long[hotspots.size()];
		int[] counts = new int[hotspots.size()];
		int i = 0;
		for (var entry : hotspots.entrySet()) {
			cells[i] = entry.getKey();
			counts[i++] = entry.getValue();
		}
		tag.putLongArray("HotCells", cells);
		tag.putIntArray("HotCounts", counts);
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
		haunt.rising = tag.getBooleanOr("Rising", false);
		long[] cells = tag.getLongArray("HotCells").orElse(new long[0]);
		int[] counts = tag.getIntArray("HotCounts").orElse(new int[0]);
		for (int i = 0; i < Math.min(cells.length, counts.length); i++) {
			haunt.hotspots.put(cells[i], counts[i]);
		}
		return haunt;
	}
}
