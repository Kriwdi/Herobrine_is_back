package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.core.UUIDUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A világ mentésében tárolt Herobrine állapot (data/herobrine.dat).
 */
public class HauntData extends SavedData {
	private static final SavedDataType<HauntData> TYPE = new SavedDataType<>(HerobrineMod.id("haunt"), HauntData::new,
			CompoundTag.CODEC.xmap(HauntData::load, data -> data.save(new CompoundTag())), DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final Map<UUID, PlayerHaunt> players = new HashMap<>();
	public UUID currentTarget;
	public long targetSince;
	public long lastDayProcessed = -1L;
	/** Le lett-e győzve a boss (későbbi szakasz). Oltárral újra visszahozható. */
	public boolean bossDefeated;
	/** Herobrine első halálával Null felébredt az Endben. */
	public boolean nullAwakened;
	/** Null legyőzve: csend az Endben, amíg újra meg nem idézik. */
	public boolean nullBanished;
	public int nullKills;
	/** A Nether boss aréna helye (az Elfeledett térkép jelöli ki). */
	public boolean hasArena;
	public int arenaX;
	public int arenaY;
	public int arenaZ;
	public boolean arenaBuilt;
	public int bossKills;
	/** A kastély változata (0 = régi szentély, ami már nem használható). */
	public int castleVersion;
	public static final int CASTLE_VERSION = 2;
	/** Ennél régebbi kastély helyett újat jelöl ki a térkép (az 1. verzió fix csapdákkal még működik). */
	public static final int MIN_CASTLE_VERSION = 1;
	/** Már megvizsgált vanilla falvak (kezdő chunk), hogy a "kifosztott falu" sorsolás egyszer történjen meg. */
	public final java.util.Set<Long> checkedVillages = new java.util.HashSet<>();
	/** Legyőzött (megszelídített) utánzó ládák helye. */
	public final java.util.Set<Long> tamedMimics = new java.util.HashSet<>();
	/** A Régi Világ érkezési oltára és Herobrine első háza már felépült. */
	public boolean oldWorldBuilt;

	public static HauntData get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** Az összes eltárolt játékos-állapot (csak olvasásra). */
	public Map<UUID, PlayerHaunt> players() {
		return java.util.Collections.unmodifiableMap(players);
	}

	public PlayerHaunt player(UUID id) {
		return players.computeIfAbsent(id, key -> new PlayerHaunt());
	}

	public CompoundTag save(CompoundTag tag) {
		CompoundTag playersTag = new CompoundTag();
		players.forEach((id, haunt) -> playersTag.put(id.toString(), haunt.save()));
		tag.put("Players", playersTag);
		if (currentTarget != null) {
			tag.store("Target", UUIDUtil.CODEC, currentTarget);
		}
		tag.putLong("LastDay", lastDayProcessed);
		tag.putBoolean("BossDefeated", bossDefeated);
		tag.putBoolean("NullAwakened", nullAwakened);
		tag.putBoolean("NullBanished", nullBanished);
		tag.putInt("NullKills", nullKills);
		tag.putBoolean("HasArena", hasArena);
		tag.putInt("ArenaX", arenaX);
		tag.putInt("ArenaY", arenaY);
		tag.putInt("ArenaZ", arenaZ);
		tag.putBoolean("ArenaBuilt", arenaBuilt);
		tag.putInt("BossKills", bossKills);
		tag.putInt("CastleVersion", castleVersion);
		StringBuilder villages = new StringBuilder();
		for (Long v : checkedVillages) villages.append(v).append(',');
		tag.putString("CheckedVillages", villages.toString());
		StringBuilder mimics = new StringBuilder();
		for (Long v : tamedMimics) mimics.append(v).append(',');
		tag.putString("TamedMimics", mimics.toString());
		tag.putBoolean("OldWorldBuilt", oldWorldBuilt);
		return tag;
	}

	public static HauntData load(CompoundTag tag) {
		HauntData data = new HauntData();
		CompoundTag playersTag = tag.getCompoundOrEmpty("Players");
		for (String key : playersTag.keySet()) {
			try {
				data.players.put(UUID.fromString(key), PlayerHaunt.load(playersTag.getCompoundOrEmpty(key)));
			} catch (IllegalArgumentException ignored) {
			}
		}
		data.currentTarget = tag.read("Target", UUIDUtil.CODEC).orElse(null);
		data.lastDayProcessed = tag.getLongOr("LastDay", -1L);
		data.bossDefeated = tag.getBooleanOr("BossDefeated", false);
		data.nullAwakened = tag.getBooleanOr("NullAwakened", false);
		data.nullBanished = tag.getBooleanOr("NullBanished", false);
		data.nullKills = tag.getIntOr("NullKills", 0);
		data.hasArena = tag.getBooleanOr("HasArena", false);
		data.arenaX = tag.getIntOr("ArenaX", 0);
		data.arenaY = tag.getIntOr("ArenaY", 0);
		data.arenaZ = tag.getIntOr("ArenaZ", 0);
		data.arenaBuilt = tag.getBooleanOr("ArenaBuilt", false);
		data.bossKills = tag.getIntOr("BossKills", 0);
		for (String v : tag.getStringOr("CheckedVillages", "").split(",")) {
			try {
				if (!v.isEmpty()) data.checkedVillages.add(Long.parseLong(v));
			} catch (NumberFormatException ignored) {
			}
		}
		data.castleVersion = tag.getIntOr("CastleVersion", 0);
		for (String v : tag.getStringOr("TamedMimics", "").split(",")) {
			try {
				if (!v.isEmpty()) data.tamedMimics.add(Long.parseLong(v));
			} catch (NumberFormatException ignored) {
			}
		}
		data.oldWorldBuilt = tag.getBooleanOr("OldWorldBuilt", false);
		if (data.hasArena && data.castleVersion < MIN_CASTLE_VERSION) {
			// régi szentély: a térkép új kastélyt jelöl ki
			data.hasArena = false;
			data.arenaBuilt = false;
		}
		return data;
	}
}
