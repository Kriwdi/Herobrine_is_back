package hu.kriwdi.herobrine.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Egyszerű JSON config: config/herobrine.json
 * Nem függ más modtól.
 */
public class HerobrineConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static HerobrineConfig instance = new HerobrineConfig();

	/** A config fájl verziója (régi értékek frissítéséhez). */
	public int configVersion = 0;
	/** Oltár nélkül is elkezdhet kísérteni. */
	public boolean naturalHaunting = true;
	/** Hányadik játéknaptól kezdődhet a magától induló kísértés. */
	public int naturalStartDay = 3;
	/** Naponta ennyivel nő a kísértés-szint (0-100). */
	public float dailyGrowth = 4.0f;
	/** Véletlen napi ingadozás (alapból ki: a düh kiszámítható, a cselekvéseid alakítják). */
	public boolean fluctuation = false;
	/** Megszállhat-e mobokat, és lehetnek-e fehér szemű, ellenséges mobok. */
	public boolean corruption = true;
	/** Netherben egy frissen megjelenő mob ennyi eséllyel fertőzött (a célpont fázisa tovább növeli). */
	public float netherCorruptionChance = 0.06f;
	/** Overworldben éjjel / barlangban ennyi eséllyel fertőzött egy új ellenséges mob (2. fázistól). */
	public float overworldCorruptionChance = 0.02f;
	/** A boss életereje (az Ender sárkányé 200, legfeljebb 1024). */
	public double bossHealth = 600.0;
	/** Esély, hogy egy Netherben megölt Herobrine-hívő Elfeledett térképet ejt. */
	public float cultistMapChance = 0.005f;
	/** Struktúrák gyakorisága (0-1): 1 = alap, 0.5 = feleannyi, 0 = nincsenek. */
	public float structureFrequency = 1.0f;
	/** A világ kezdőpontjától ennyi blokkon belül nem generálódik Herobrine-struktúra (overworld). */
	public int structureSpawnDistance = 600;
	/** Kísértés-mérő a képernyőn: "always" (mindig), "journal" (ha nálad van a napló), "off" (soha). */
	public String hudMode = "always";
	/** A mérő helye a képernyőn (bal felső saroktól, pixelben). */
	public int hudX = 6;
	public int hudY = 6;
	/** Megjelenések gyakoriságának szorzója. */
	public float appearanceMultiplier = 1.0f;
	/** Furcsaságok gyakoriságának szorzója. */
	public float oddityMultiplier = 1.0f;
	/** Építhet-e a világba (alagút, piramis, tábla, levelek eltüntetése). */
	public boolean worldChanges = true;
	/** Hirtelen, közeli megjelenések. */
	public boolean jumpscares = true;
	/** Ágyak, ládák, kemencék stb. körüli védett sugár (blokk). */
	public int protectedRadius = 16;
	/** Multiban ennyi percenként fontolja meg a célpontváltást. */
	public int targetSwitchMinutes = 10;
	/** Netherben ennyivel gyakoribb minden. */
	public float netherMultiplier = 1.6f;
	/** Kísértés-zene: a düh szintjétől függően egyre torzabb aláfestés. */
	public boolean hauntMusic = true;
	/** Finom képernyő-effektek magas dühnél (sötét/vörös perem, villogás nélkül). */
	public boolean screenEffects = true;
	/** A képernyő-effektek erőssége (0-1). */
	public float screenEffectStrength = 0.6f;
	/** Sötétség-mérő: ennyi másodperc teljes sötét után lassulás. */
	public int darknessSlowSeconds = 70;
	/** ...és ennyi után sebzés. */
	public int darknessDamageSeconds = 150;
	/** Fehér erdő biom az overworldben (új világ/új chunkok). */
	public boolean whiteForestBiome = true;
	/** Vérhold telihold éjszakákon. */
	public boolean bloodMoon = true;
	/** Nehézség: "easy", "normal" vagy "nightmare" (a harag növekedése, a megjelenések, a Sötétség-mérő). */
	public String difficultyPreset = "normal";
	/** A játékosok kikapcsolhatják-e magukon a kísértést (/herobrine_haunting off). */
	public boolean allowPlayerOptOut = true;
	/** Baljós események: Fehér köd, Néma éjszaka, Napfogyatkozás. */
	public boolean omens = true;
	/** A Sápadt kereskedő éjjelente felbukkanhat. */
	public boolean paleTrader = true;
	/** Álomvilág alvás közben. */
	public boolean dreams = true;
	/** Többjátékos módban Herobrine egy másik játékos bőrében is megjelenhet. */
	public boolean disguise = true;
	/** Közös kísértés-mérő: a csapat tettei összeadódnak, mindenki ugyanazt a szintet látja (kooperatív szerverekhez). */
	public boolean sharedHaunt = false;
	/** A mérő alatti napló: mi változtatott a szinten. */
	public boolean hauntLog = true;
	/**
	 * A mod villámai (Herobrine, a boss, az oltár, a fázisváltás és a hangulatjelek villámai):
	 * "on" = rendes villám, "harmless" = csak a villanás és a hang (nem gyújt, nem sebez), "off" = nincs villám.
	 * A játékos saját Mennydörgés-botjára nem vonatkozik.
	 */
	public String lightning = "on";
	/** Streamer mód: a nézők (chat) szavaznak a következő jelenségre, erősebb ijesztések, a valódi nevek rejtve maradnak. */
	public boolean streamerMode = false;
	/** Streamer módban ennyi percenként indul szavazás. */
	public int streamerVoteMinutes = 8;

	public float presetGrowth() {
		return switch (difficultyPreset) {
			case "easy" -> 0.6F;
			case "quiet" -> 0.7F;
			case "nightmare" -> 1.6F;
			default -> 1.0F;
		};
	}

	public float presetAppear() {
		return switch (difficultyPreset) {
			case "easy" -> 0.7F;
			case "quiet" -> 0.75F;
			case "nightmare" -> 1.4F;
			default -> 1.0F;
		};
	}

	public float presetDarkness() {
		return switch (difficultyPreset) {
			case "easy" -> 1.4F;
			case "nightmare" -> 0.7F;
			default -> 1.0F;
		};
	}

	public static HerobrineConfig get() {
		return instance;
	}

	public static void load() {
		hu.kriwdi.herobrine.NamespaceMigration.migrateConfig(FabricLoader.getInstance().getConfigDir());
		Path path = FabricLoader.getInstance().getConfigDir().resolve(HerobrineMod.MOD_ID + ".json");
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				HerobrineConfig loaded = GSON.fromJson(reader, HerobrineConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (Exception e) {
				HerobrineMod.LOGGER.error("Could not load the config, using defaults", e);
				// A hibás fájlt nem írjuk felül szó nélkül: elmentjük mellé, hogy a beállítások ne vesszenek el.
				try {
					Path broken = path.resolveSibling(HerobrineMod.MOD_ID + ".json.broken");
					Files.copy(path, broken, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
					HerobrineMod.LOGGER.error("The broken config was saved as {}", broken.getFileName());
				} catch (IOException copyError) {
					HerobrineMod.LOGGER.error("Could not back up the broken config", copyError);
				}
			}
		}
		if (instance.configVersion < 2) {
			// 1.3-ban a boss gyengébb lett: a régi alapérték (1000) helyett 600.
			if (instance.bossHealth == 1000.0) {
				instance.bossHealth = 600.0;
			}
			instance.configVersion = 2;
		}
		if (instance.configVersion < 3) {
			// 1.6: a düh kiszámítható lett, a véletlen ingadozás alapból ki van kapcsolva.
			instance.fluctuation = false;
			instance.configVersion = 3;
		}
		if (!java.util.List.of("on", "harmless", "off").contains(instance.lightning)) {
			instance.lightning = "on";
		}
		save(path);
	}

	/** Mentés (a beállítás-képernyőről). */
	public static void save() {
		save(FabricLoader.getInstance().getConfigDir().resolve(HerobrineMod.MOD_ID + ".json"));
	}

	private static void save(Path path) {
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			HerobrineMod.LOGGER.error("Could not save the config", e);
		}
	}
}
