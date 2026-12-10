package hu.kriwdi.herobrine.haunt;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A mod saját fordításai a szerveren, a játékos kliens-nyelvén. Akkor kell, ha a szöveget betűnként írjuk ki
 * (élő tábla), mert egy fordítási kulcsot nem lehet "félig" megjeleníteni.
 */
public final class ServerLang {
	private static final Map<String, Map<String, String>> CACHE = new HashMap<>();

	public static String get(ServerPlayer player, String key) {
		String lang = player.clientInformation().language().toLowerCase(Locale.ROOT);
		String value = table(lang).get(key);
		if (value == null) value = table("en_us").get(key);
		return value == null ? key : value;
	}

	private static synchronized Map<String, String> table(String lang) {
		return CACHE.computeIfAbsent(lang, ServerLang::load);
	}

	private static Map<String, String> load(String lang) {
		Map<String, String> map = new HashMap<>();
		if (!lang.matches("[a-z0-9_]+")) return map;
		try (InputStream in = ServerLang.class.getResourceAsStream("/assets/herobrine/lang/" + lang + ".json")) {
			if (in == null) return map;
			JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			for (var entry : json.entrySet()) {
				if (entry.getValue().isJsonPrimitive()) map.put(entry.getKey(), entry.getValue().getAsString());
			}
		} catch (Exception ignored) {
			// hiányzó vagy hibás fájl: marad az angol
		}
		return map;
	}

	private ServerLang() {
	}
}
