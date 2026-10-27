package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A világ mentésében tárolt Herobrine állapot (data/herobrine_visszateres.dat).
 */
public class HauntData extends SavedData {
	private static final SavedData.Factory<HauntData> FACTORY =
			new SavedData.Factory<>(HauntData::new, HauntData::load, null);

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
	public static final int CASTLE_VERSION = 1;

	public static HauntData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(FACTORY, HerobrineMod.MOD_ID);
	}

	public PlayerHaunt player(UUID id) {
		return players.computeIfAbsent(id, key -> new PlayerHaunt());
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
		CompoundTag playersTag = new CompoundTag();
		players.forEach((id, haunt) -> playersTag.put(id.toString(), haunt.save()));
		tag.put("Players", playersTag);
		if (currentTarget != null) {
			tag.putUUID("Target", currentTarget);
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
		return tag;
	}

	public static HauntData load(CompoundTag tag, HolderLookup.Provider provider) {
		HauntData data = new HauntData();
		CompoundTag playersTag = tag.getCompound("Players");
		for (String key : playersTag.getAllKeys()) {
			try {
				data.players.put(UUID.fromString(key), PlayerHaunt.load(playersTag.getCompound(key)));
			} catch (IllegalArgumentException ignored) {
			}
		}
		if (tag.hasUUID("Target")) {
			data.currentTarget = tag.getUUID("Target");
		}
		data.lastDayProcessed = tag.getLong("LastDay");
		data.bossDefeated = tag.getBoolean("BossDefeated");
		data.nullAwakened = tag.getBoolean("NullAwakened");
		data.nullBanished = tag.getBoolean("NullBanished");
		data.nullKills = tag.getInt("NullKills");
		data.hasArena = tag.getBoolean("HasArena");
		data.arenaX = tag.getInt("ArenaX");
		data.arenaY = tag.getInt("ArenaY");
		data.arenaZ = tag.getInt("ArenaZ");
		data.arenaBuilt = tag.getBoolean("ArenaBuilt");
		data.bossKills = tag.getInt("BossKills");
		data.castleVersion = tag.getInt("CastleVersion");
		if (data.hasArena && data.castleVersion < CASTLE_VERSION) {
			// régi szentély: a térkép új kastélyt jelöl ki
			data.hasArena = false;
			data.arenaBuilt = false;
		}
		return data;
	}
}
