package hu.kriwdi.herobrine;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A mod névtere "herobrine_visszateres"-ről "herobrine"-ra változott (1.12.0).
 * Az azonosítókat az IdentifierMixin írja át; itt a lemezen lévő fájlok költöznek.
 */
public final class NamespaceMigration {
	public static final String OLD = "herobrine_visszateres";
	public static final String NEW = "herobrine";

	private NamespaceMigration() {
	}

	/** A régi konfigfájl átnevezése, ha még nincs új. */
	public static void migrateConfig(Path configDir) {
		move(configDir.resolve(OLD + ".json"), configDir.resolve(NEW + ".json"));
	}

	/** A világ mentett adatai (data/herobrine_visszateres.dat) átköltöznek. */
	public static void migrateWorld(MinecraftServer server) {
		Path data = server.getWorldPath(LevelResource.ROOT).resolve("data");
		move(data.resolve(OLD + ".dat"), data.resolve(NEW + ".dat"));
	}

	static void move(Path from, Path to) {
		try {
			if (Files.exists(from) && !Files.exists(to)) {
				Files.move(from, to);
				HerobrineMod.LOGGER.info("Migrated {} -> {}", from, to);
			}
		} catch (Exception e) {
			HerobrineMod.LOGGER.error("Could not migrate {}", from, e);
		}
	}
}
