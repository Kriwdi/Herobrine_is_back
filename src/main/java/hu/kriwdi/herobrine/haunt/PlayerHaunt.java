package hu.kriwdi.herobrine.haunt;

import net.minecraft.nbt.CompoundTag;

/**
 * Egy játékos kísértési állapota. Játékosonként külön tárolódik,
 * és nem nullázódik, ha Herobrine közben mást vesz célba.
 */
public class PlayerHaunt {
	/** A naplóhoz: látott lények és meglátogatott helyek. */
	public final java.util.Set<String> seen = new java.util.LinkedHashSet<>();
	public final java.util.Set<String> found = new java.util.LinkedHashSet<>();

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
	/** Barátság mélysége (0-300): szintek 100-anként. */
	public float bond;
	/** Elárulta: csak a megbocsátási próbával lehet újra kiengesztelni. */
	public boolean betrayed;
	/** Herobrine kérése: 0 = nincs, különben Quests.Type sorszáma + 1. */
	public int quest;
	public int questProgress;
	public int questTarget;
	public long questUntil;
	public int questsDone;
	/** Herobrine kutyájának azonosítója ("" = nincs), és mikor kapta. */
	public String wolf = "";
	public long wolfGiven;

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
		tag.putString("Seen", String.join(",", seen));
		tag.putString("Found", String.join(",", found));
		tag.putBoolean("Angry", angry);
		tag.putInt("Appearances", appearances);
		tag.putInt("Sightings", sightings);
		tag.putFloat("Offered", offered);
		tag.putBoolean("Appeased", appeased);
		tag.putInt("Offenses", offenses);
		tag.putLong("HuntUntil", huntUntil);
		tag.putBoolean("Warned", warned);
		tag.putBoolean("Rising", rising);
		tag.putFloat("Bond", bond);
		tag.putBoolean("Betrayed", betrayed);
		tag.putInt("Quest", quest);
		tag.putInt("QuestProgress", questProgress);
		tag.putInt("QuestTarget", questTarget);
		tag.putLong("QuestUntil", questUntil);
		tag.putInt("QuestsDone", questsDone);
		tag.putString("Wolf", wolf);
		tag.putLong("WolfGiven", wolfGiven);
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
		for (String id : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "Seen").split(",")) if (!id.isEmpty()) haunt.seen.add(id);
		for (String id : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "Found").split(",")) if (!id.isEmpty()) haunt.found.add(id);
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
		haunt.bond = tag.getFloatOr("Bond", 0F);
		haunt.betrayed = tag.getBooleanOr("Betrayed", false);
		haunt.quest = tag.getIntOr("Quest", 0);
		haunt.questProgress = tag.getIntOr("QuestProgress", 0);
		haunt.questTarget = tag.getIntOr("QuestTarget", 0);
		haunt.questUntil = tag.getLongOr("QuestUntil", 0L);
		haunt.questsDone = tag.getIntOr("QuestsDone", 0);
		haunt.wolf = tag.getStringOr("Wolf", "");
		haunt.wolfGiven = tag.getLongOr("WolfGiven", 0L);
		long[] cells = tag.getLongArray("HotCells").orElse(new long[0]);
		int[] counts = tag.getIntArray("HotCounts").orElse(new int[0]);
		for (int i = 0; i < Math.min(cells.length, counts.length); i++) {
			haunt.hotspots.put(cells[i], counts[i]);
		}
		return haunt;
	}
}
