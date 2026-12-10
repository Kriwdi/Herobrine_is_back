package hu.kriwdi.herobrine.haunt;

import net.minecraft.nbt.CompoundTag;

/**
 * Egy játékos kísértési állapota. Játékosonként külön tárolódik,
 * és nem nullázódik, ha Herobrine közben mást vesz célba.
 */
public class PlayerHaunt {
	/** A naplóhoz: látott lények és meglátogatott helyek. */
	public final java.util.Set<String> seen = new java.util.LinkedHashSet<>();
	/** Megváltott elveszett lelkek: "névIndex:emlékIndex" (a Naplóba kerülnek). */
	public final java.util.List<String> souls = new java.util.ArrayList<>();
	/** Krónika: "nap|kulcs|paraméter" bejegyzések (a Journal a saját történetedként írja le). */
	public final java.util.List<String> chronicle = new java.util.ArrayList<>();
	/** Összegyűjtött naplótöredékek (bitmaszk, 1-12). */
	public int fragments;
	public final java.util.Set<String> found = new java.util.LinkedHashSet<>();
	/** A Sötétség bejárt biomjai. */
	public final java.util.Set<String> darkBiomes = new java.util.LinkedHashSet<>();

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
	/** Null mérője (End): minimum 20. */
	public float nullLevel = 20F;
	/** Az éjkő-szett "második élete" ekkortól újra használható (világ-idő). */
	public long nightstoneRevive;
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
	/** Sötétség-mérő (másodperc teljes sötétben). */
	public int darkness;
	/** A kliensnek már elküldtük-e a mérőt (nem mentjük). */
	public transient boolean darknessShown;
	/** Az ősi kapu, amelyen át a Sötétségbe lépett (ide tér vissza). */
	public boolean hasGate;
	public int gateX, gateY, gateZ;
	/** Kapott-e már Visszaút-szilánkot. */
	public boolean gotShard;
	/** Kikapcsolta magán a kísértést. */
	public boolean optOut;
	/** Elveszett lapokból szerzett feljegyzések. */
	public int bonusLore;
	/** Álom közben: honnan jött (dimenzió) és hol az ágya. */
	public String dreamFrom = "";
	public int dreamX, dreamY, dreamZ;
	public long wolfGiven;
	/** A kutyája meghalt: csak ekkor kaphat újat. */
	public boolean wolfDead;
	/** Mikor adott utoljára ajándékot (ajándékcsere: ha egy napon belül viszonzod, gyorsabban nő a kötelék). */
	public long giftAt = -1_000_000L;
	/** Szívességek lánca (0-4): a 4. után megkapod a régi csákányát. */
	public int chain;
	/** Elérte a rejtett IV. szintet (ismeri a nevét és a történetét). */
	public boolean trueFriend;
	/** B12: a legutóbb megölt mob típusa (a Másolat ezt veszi fel). */
	public String lastKill = "";
	/** Hírnév: kultisták, elveszett lelkek, falusiak (-100..100). */
	public int repCult, repSouls, repVillagers;
	/** Nehézség-dinamika: friss halálok (naponta csökken) és a halál nélküli napok sorozata. */
	public int recentDeaths, calmDays;
	/** "Nem néztem oda": a mostani Hunt alatt ránézett-e. */
	public boolean huntActive, huntLooked;
	public int dreamsSolved;
	/** A Régi Világból / tükörvilágból való visszatérés helye. */
	public String oldFrom = "";
	public int oldX, oldY, oldZ;
	/** A Sötétség biom-mellékküldetései: teljesítettek (vesszővel), aktív biom és haladás. */
	public String sideDone = "";
	public String sideActive = "";
	public int sideProgress;
	/** Barátsági szint (1-3, a rejtett 4.); fokozatosan lép, legfeljebb naponta egyet. */
	public int friendTier;
	/** Mikor változott utoljára a barátsági szint (világ-idő). */
	public long tierSince;
	/** Hányszor ütötte meg a barátságos Herobrine-t (figyelmeztetések). */
	public int hits;
	/** Az utolsó barátságos esemény (látogatás, ajándék, jelzés) ideje (világ-idő). */
	public long lastFriendly = -1_000_000L;
	/** Aktív kötelék-szerzés az adott napon (napi plafon). */
	public float bondToday;
	public long bondDay = -1L;
	/** A valaha elért legmagasabb fázis (sorszám): ha egyszer volt Hunt, a nyugalomban is maradnak apró jelek. */
	public int peakPhase;
	/** Az utoljára látott fázis (a fázisváltó jelenethez; -1 = még nincs). */
	public int lastPhase = -1;
	/** Rejtett hangulat (Mood sorszám): kíváncsi, sértett, játékos, unatkozó. */
	public int mood;
	/** Napi számlálók az unalomhoz: hányszor jelent meg, és hányszor vetted észre. */
	public int dayAppear, daySeen;
	public long statDay = -1L;

	public float level() {
		return level;
	}

	public void setLevel(float value) {
		// "Csendes" preset: csak hangulat, a Hostile és a Hunt fázis nem jön el.
		float max = "quiet".equals(hu.kriwdi.herobrine.config.HerobrineConfig.get().difficultyPreset) ? 59F : MAX;
		level = Math.max(0f, Math.min(max, value));
	}

	public void add(float amount) {
		if (amount > 0 && Seasons.noGrowth()) return;
		setLevel(level + amount);
	}

	public Phase phase() {
		return Phase.of(level);
	}

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putFloat("Level", level);
		tag.putString("Seen", String.join(",", seen));
		tag.putString("Souls", String.join(",", souls));
		tag.putString("Chronicle", String.join(";", chronicle));
		tag.putInt("Fragments", fragments);
		tag.putString("Found", String.join(",", found));
		tag.putString("DarkBiomes", String.join(",", darkBiomes));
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
		tag.putFloat("NullLevel", nullLevel);
		tag.putLong("NightstoneRevive", nightstoneRevive);
		tag.putBoolean("Betrayed", betrayed);
		tag.putInt("Quest", quest);
		tag.putInt("QuestProgress", questProgress);
		tag.putInt("QuestTarget", questTarget);
		tag.putLong("QuestUntil", questUntil);
		tag.putInt("QuestsDone", questsDone);
		tag.putString("Wolf", wolf);
		tag.putInt("Darkness", darkness);
		tag.putBoolean("HasGate", hasGate);
		tag.putInt("GateX", gateX);
		tag.putInt("GateY", gateY);
		tag.putInt("GateZ", gateZ);
		tag.putBoolean("GotShard", gotShard);
		tag.putBoolean("OptOut", optOut);
		tag.putInt("BonusLore", bonusLore);
		tag.putString("DreamFrom", dreamFrom);
		tag.putInt("DreamX", dreamX);
		tag.putInt("DreamY", dreamY);
		tag.putInt("DreamZ", dreamZ);
		tag.putLong("WolfGiven", wolfGiven);
		tag.putBoolean("WolfDead", wolfDead);
		tag.putLong("GiftAt", giftAt);
		tag.putInt("Chain", chain);
		tag.putBoolean("TrueFriend", trueFriend);
		tag.putString("LastKill", lastKill);
		tag.putInt("RepCult", repCult);
		tag.putInt("RepSouls", repSouls);
		tag.putInt("RepVillagers", repVillagers);
		tag.putInt("RecentDeaths", recentDeaths);
		tag.putInt("CalmDays", calmDays);
		tag.putBoolean("HuntActive", huntActive);
		tag.putBoolean("HuntLooked", huntLooked);
		tag.putInt("DreamsSolved", dreamsSolved);
		tag.putString("OldFrom", oldFrom);
		tag.putInt("OldX", oldX);
		tag.putInt("OldY", oldY);
		tag.putInt("OldZ", oldZ);
		tag.putString("SideDone", sideDone);
		tag.putString("SideActive", sideActive);
		tag.putInt("SideProgress", sideProgress);
		tag.putInt("FriendTier", friendTier);
		tag.putLong("TierSince", tierSince);
		tag.putInt("Hits", hits);
		tag.putLong("LastFriendly", lastFriendly);
		tag.putFloat("BondToday", bondToday);
		tag.putLong("BondDay", bondDay);
		tag.putInt("PeakPhase", peakPhase);
		tag.putInt("LastPhase", lastPhase);
		tag.putInt("Mood", mood);
		tag.putInt("DayAppear", dayAppear);
		tag.putInt("DaySeen", daySeen);
		tag.putLong("StatDay", statDay);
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
		for (String id : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "Souls").split(",")) if (!id.isEmpty()) haunt.souls.add(id);
		for (String e : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "Chronicle").split(";")) if (!e.isEmpty()) haunt.chronicle.add(e);
		haunt.fragments = tag.getIntOr("Fragments", 0);
		for (String id : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "Found").split(",")) if (!id.isEmpty()) haunt.found.add(id);
		for (String id : hu.kriwdi.herobrine.compat.Compat.tagString(tag, "DarkBiomes").split(",")) if (!id.isEmpty()) haunt.darkBiomes.add(id);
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
		haunt.nightstoneRevive = tag.getLongOr("NightstoneRevive", 0L);
		haunt.nullLevel = tag.getFloatOr("NullLevel", 20F);
		haunt.betrayed = tag.getBooleanOr("Betrayed", false);
		haunt.quest = tag.getIntOr("Quest", 0);
		haunt.questProgress = tag.getIntOr("QuestProgress", 0);
		haunt.questTarget = tag.getIntOr("QuestTarget", 0);
		haunt.questUntil = tag.getLongOr("QuestUntil", 0L);
		haunt.questsDone = tag.getIntOr("QuestsDone", 0);
		haunt.wolf = tag.getStringOr("Wolf", "");
		haunt.darkness = tag.getIntOr("Darkness", 0);
		haunt.hasGate = tag.getBooleanOr("HasGate", false);
		haunt.gateX = tag.getIntOr("GateX", 0);
		haunt.gateY = tag.getIntOr("GateY", 0);
		haunt.gateZ = tag.getIntOr("GateZ", 0);
		haunt.gotShard = tag.getBooleanOr("GotShard", false);
		haunt.optOut = tag.getBooleanOr("OptOut", false);
		haunt.bonusLore = tag.getIntOr("BonusLore", 0);
		haunt.dreamFrom = tag.getStringOr("DreamFrom", "");
		haunt.dreamX = tag.getIntOr("DreamX", 0);
		haunt.dreamY = tag.getIntOr("DreamY", 0);
		haunt.dreamZ = tag.getIntOr("DreamZ", 0);
		haunt.wolfGiven = tag.getLongOr("WolfGiven", 0L);
		haunt.wolfDead = tag.getBooleanOr("WolfDead", false);
		haunt.giftAt = tag.getLongOr("GiftAt", -1_000_000L);
		haunt.chain = tag.getIntOr("Chain", 0);
		haunt.trueFriend = tag.getBooleanOr("TrueFriend", false);
		haunt.lastKill = tag.getStringOr("LastKill", "");
		haunt.repCult = tag.getIntOr("RepCult", 0);
		haunt.repSouls = tag.getIntOr("RepSouls", 0);
		haunt.repVillagers = tag.getIntOr("RepVillagers", 0);
		haunt.recentDeaths = tag.getIntOr("RecentDeaths", 0);
		haunt.calmDays = tag.getIntOr("CalmDays", 0);
		haunt.huntActive = tag.getBooleanOr("HuntActive", false);
		haunt.huntLooked = tag.getBooleanOr("HuntLooked", false);
		haunt.dreamsSolved = tag.getIntOr("DreamsSolved", 0);
		haunt.oldFrom = tag.getStringOr("OldFrom", "");
		haunt.oldX = tag.getIntOr("OldX", 0);
		haunt.oldY = tag.getIntOr("OldY", 0);
		haunt.oldZ = tag.getIntOr("OldZ", 0);
		haunt.sideDone = tag.getStringOr("SideDone", "");
		haunt.sideActive = tag.getStringOr("SideActive", "");
		haunt.sideProgress = tag.getIntOr("SideProgress", 0);
		haunt.friendTier = tag.getIntOr("FriendTier", 0);
		haunt.tierSince = tag.getLongOr("TierSince", 0L);
		haunt.hits = tag.getIntOr("Hits", haunt.warned ? 1 : 0);
		haunt.lastFriendly = tag.getLongOr("LastFriendly", -1_000_000L);
		haunt.bondToday = tag.getFloatOr("BondToday", 0F);
		haunt.bondDay = tag.getLongOr("BondDay", -1L);
		haunt.peakPhase = tag.getIntOr("PeakPhase", 0);
		haunt.lastPhase = tag.getIntOr("LastPhase", -1);
		haunt.mood = tag.getIntOr("Mood", 0);
		haunt.dayAppear = tag.getIntOr("DayAppear", 0);
		haunt.daySeen = tag.getIntOr("DaySeen", 0);
		haunt.statDay = tag.getLongOr("StatDay", -1L);
		long[] cells = tag.getLongArray("HotCells").orElse(new long[0]);
		int[] counts = tag.getIntArray("HotCounts").orElse(new int[0]);
		for (int i = 0; i < Math.min(cells.length, counts.length); i++) {
			haunt.hotspots.put(cells[i], counts[i]);
		}
		return haunt;
	}
}
