package hu.kriwdi.herobrine;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

/**
 * Automatikus szerver-teszt a CI-hoz (csak -Dherobrine.smoketest=true mellett fut):
 * megépít minden struktúrát, megidéz minden mobot, legenerál minden loot táblát, majd leállítja a szervert.
 */
public final class SmokeTest {
	private static final List<String> COMMANDS = new ArrayList<>();
	private static int tick;
	private static int index;

	public static void init() {
		if (!Boolean.getBoolean("herobrine.smoketest")) {
			return;
		}
		HerobrineMod.LOGGER.info("[SMOKETEST] enabled");
		String[] overworld = {"shrine", "cross", "watchtower", "village", "chamber", "graveyard", "obelisk", "haunted_mine", "temple"};
		String[] nether = {"soul_prison", "nether_tower", "nether_altar", "sacrifice_circle", "skull"};
		COMMANDS.add("forceload add 2950 2950 3150 3150");
		COMMANDS.add("forceload add -200 -200 0 0");
		COMMANDS.add("execute in minecraft:the_nether run forceload add 2950 2950 3300 3100");
		COMMANDS.add("WAIT");
		int x = 3000;
		for (String name : overworld) {
			COMMANDS.add("execute in minecraft:overworld positioned " + x + " " + (name.equals("chamber") || name.equals("haunted_mine") ? 20 : 100) + " 3000 run herobrine build " + name);
			x += 50;
		}
		x = 3000;
		for (String name : nether) {
			COMMANDS.add("execute in minecraft:the_nether positioned " + x + " 70 3000 run herobrine build " + name);
			x += 50;
		}
		COMMANDS.add("execute in minecraft:the_nether positioned 3250 70 3050 run herobrine arena");
		COMMANDS.add("WAIT");
		COMMANDS.add("WAIT");
		COMMANDS.add("herobrine boss");
		COMMANDS.add("WAIT");
		COMMANDS.add("kill @e[type=herobrine_visszateres:herobrine_boss]");
		COMMANDS.add("WAIT");
		COMMANDS.add("WAIT");
		for (String mob : new String[]{"herobrine", "cultist", "herobrine_boss", "shade", "crawler", "haunted_miner", "knight", "executioner", "stalker", "lost_soul", "cinder_wraith", "ash_crawler", "bone_rider", "basalt_golem"}) {
			COMMANDS.add("summon herobrine_visszateres:" + mob + " 3010 120 3010");
		}
		for (String table : new String[]{"chamber", "crypt", "mine", "nether_altar", "nether_tower", "obelisk", "prison", "shrine", "village", "castle", "skull"}) {
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine_visszateres:chests/" + table);
		}
		for (String table : new String[]{"cultist", "crawler", "executioner", "haunted_miner", "knight", "lost_soul", "shade", "stalker", "cinder_wraith", "ash_crawler", "bone_rider", "basalt_golem"}) {
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine_visszateres:entities/" + table);
		}
		COMMANDS.add("summon herobrine_visszateres:shadow_crow 3010 120 3010");
		COMMANDS.add("summon herobrine_visszateres:soul_companion 3010 120 3010");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine_visszateres:entities/shadow_crow");
		COMMANDS.add("locate biome herobrine_visszateres:white_forest");
		COMMANDS.add("locate structure herobrine_visszateres:shrine");
		COMMANDS.add("locate structure #herobrine_visszateres:all");
		COMMANDS.add("execute in minecraft:the_nether run locate structure herobrine_visszateres:nether_tower");
		COMMANDS.add("execute in minecraft:the_end run locate structure herobrine_visszateres:void_temple");
		COMMANDS.add("execute in minecraft:the_nether run locate biome herobrine_visszateres:ash_wastes");
		COMMANDS.add("execute in minecraft:the_end run locate biome herobrine_visszateres:null_wastes");
		COMMANDS.add("WAIT");
		COMMANDS.add("STOP");

		ServerLifecycleEvents.SERVER_STARTED.register(server -> HerobrineMod.LOGGER.info("[SMOKETEST] server started"));
		ServerTickEvents.END_SERVER_TICK.register(SmokeTest::tick);
	}

	private static void tick(MinecraftServer server) {
		tick++;
		if (tick < 40 || tick % 5 != 0 || index >= COMMANDS.size()) {
			return;
		}
		String command = COMMANDS.get(index);
		if (command.equals("WAIT")) {
			if (tick % 200 == 0) index++;
			return;
		}
		index++;
		if (command.equals("STOP")) {
			HerobrineMod.LOGGER.info("[SMOKETEST] done");
			server.halt(false);
			return;
		}
		HerobrineMod.LOGGER.info("[SMOKETEST] /{}", command);
		try {
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
		} catch (Throwable t) {
			HerobrineMod.LOGGER.error("[SMOKETEST] FAILED /{}", command, t);
		}
	}

	private SmokeTest() {
	}
}
