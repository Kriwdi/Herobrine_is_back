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
		String[] overworld = {"shrine", "cross", "watchtower", "village", "chamber", "graveyard", "obelisk", "haunted_mine", "temple", "labyrinth", "camp", "well"};
		String[] nether = {"soul_prison", "nether_tower", "nether_altar", "sacrifice_circle", "skull"};
		COMMANDS.add("forceload add 2950 2950 3150 3150");
		COMMANDS.add("forceload add -200 -200 0 0");
		COMMANDS.add("execute in minecraft:the_nether run forceload add 2950 2950 3300 3100");
		COMMANDS.add("WAIT");
		int x = 3000;
		for (String name : overworld) {
			COMMANDS.add("execute in minecraft:overworld positioned " + x + " " + (name.equals("chamber") || name.equals("haunted_mine") || name.equals("labyrinth") ? 20 : 100) + " 3000 run herobrine build " + name);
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
		COMMANDS.add("herobrine lightning harmless");
		COMMANDS.add("herobrine lightning");
		COMMANDS.add("herobrine boss");
		COMMANDS.add("WAIT");
		COMMANDS.add("kill @e[type=herobrine:herobrine_boss]");
		COMMANDS.add("herobrine lightning on");
		COMMANDS.add("WAIT");
		COMMANDS.add("WAIT");
		for (String mob : new String[]{"herobrine", "cultist", "herobrine_boss", "shade", "crawler", "haunted_miner", "knight", "executioner", "stalker", "lost_soul", "cinder_wraith", "ash_crawler", "bone_rider", "basalt_golem"}) {
			COMMANDS.add("summon herobrine:" + mob + " 3010 120 3010");
		}
		for (String table : new String[]{"chamber", "crypt", "mine", "nether_altar", "nether_tower", "obelisk", "prison", "shrine", "village", "castle", "skull"}) {
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:chests/" + table);
		}
		for (String table : new String[]{"cultist", "crawler", "executioner", "haunted_miner", "knight", "lost_soul", "shade", "stalker", "cinder_wraith", "ash_crawler", "bone_rider", "basalt_golem"}) {
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/" + table);
		}
		for (String table : new String[]{"chests/darkness_vault", "entities/ash_shepherd", "entities/the_darkness", "entities/lantern_fish", "entities/mute"}) {
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:" + table);
		}
		COMMANDS.add("summon herobrine:shadow_crow 3010 120 3010");
		COMMANDS.add("summon herobrine:soul_companion 3010 120 3010");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/shadow_crow");
		COMMANDS.add("locate biome herobrine:white_forest");
		COMMANDS.add("locate structure herobrine:shrine");
		COMMANDS.add("locate structure #herobrine:all");
		COMMANDS.add("execute in minecraft:the_nether run locate structure herobrine:nether_tower");
		COMMANDS.add("execute in minecraft:the_end run locate structure herobrine:void_temple");
		COMMANDS.add("execute in minecraft:the_nether run locate biome herobrine:ash_wastes");
		COMMANDS.add("execute in minecraft:the_end run locate biome herobrine:null_wastes");
		COMMANDS.add("summon herobrine_visszateres:glitch 3010 120 3010");
		COMMANDS.add("summon herobrine:soul_owl 3010 120 3010");
		COMMANDS.add("summon herobrine:pale_trader 3010 120 3010");
		COMMANDS.add("setblock 3012 120 3012 herobrine:shadow_chest");
		COMMANDS.add("give @a herobrine:soul_light_lantern");
		COMMANDS.add("execute in herobrine:the_darkness run forceload add 2950 2950 3050 3050");
		COMMANDS.add("execute in herobrine:old_world run forceload add -32 -32 32 32");
		COMMANDS.add("execute in herobrine:old_world run locate biome herobrine:old_world");
		COMMANDS.add("execute in herobrine:mirror run forceload add 0 0 16 16");
		COMMANDS.add("execute in minecraft:the_end run forceload add 2950 2950 3050 3050");
		COMMANDS.add("WAIT");
		COMMANDS.add("execute in herobrine:the_darkness positioned 3000 100 3000 run herobrine build exit_gate");
		COMMANDS.add("execute in minecraft:the_end positioned 3000 70 3000 run herobrine build ancient_gate");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:shadow_forest");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:ashen_plain");
		COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:exit_gate");
		COMMANDS.add("execute in minecraft:the_end run locate structure herobrine:ancient_gate");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:field_of_eyes");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:glass_spikes");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:heartbeat_swamp");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:ruin_city");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:bone_desert");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:black_ocean");
		COMMANDS.add("execute in herobrine:the_darkness run locate biome herobrine:silence_zone");
		COMMANDS.add("setblock 3020 120 3020 minecraft:furnace{Items:[{Slot:0b,id:\"herobrine:raw_nightstone\",count:2},{Slot:1b,id:\"minecraft:coal\",count:4}]}");
		COMMANDS.add("setblock 3022 120 3020 minecraft:furnace{Items:[{Slot:0b,id:\"herobrine:raw_nightstone\",count:2},{Slot:1b,id:\"herobrine:ashcoal\",count:4}]}");
		COMMANDS.add("give @a herobrine:nightstone_chestplate");
		COMMANDS.add("execute in minecraft:overworld positioned 3200 100 3000 run herobrine build twisted_village");
		COMMANDS.add("summon herobrine:twisted_villager 3010 120 3010");
		COMMANDS.add("locate structure herobrine:twisted_village");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:light_moth 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:lantern_fish 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:shadow_wolf 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:watching_eye 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:ash_wanderer 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:glass_spider 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:heart_leech 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:ghost_citizen 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:bone_scorpion 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:abyss_eel 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:mute 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:barkguard 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:spiked_floater 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:light_eater 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:light_hunter 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:echo 3000 130 3000");
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:night_strider 3000 130 3000");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/ash_wanderer");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/light_moth");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/abyss_eel");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/mute");
		// Sötétség IV.: őrzők, szentélyek, monumentális építmények
		COMMANDS.add("execute in herobrine:the_darkness positioned 3100 100 3000 run herobrine build shrine_last_king");
		COMMANDS.add("execute in herobrine:the_darkness positioned 3300 100 3000 run herobrine build citadel");
		COMMANDS.add("execute in herobrine:the_darkness positioned 3000 100 3200 run herobrine build giant_statue");
		COMMANDS.add("execute in herobrine:the_darkness positioned 3200 100 3200 run herobrine build great_bridge");
		COMMANDS.add("execute in herobrine:the_darkness positioned 3400 100 3200 run herobrine build ziggurat");
		for (String g : new String[]{"ash_shepherd", "thousand_eyed", "glass_colossus", "beating_heart", "last_king", "bone_worm", "abyssal", "silent_one"}) {
			COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:" + g + " 3000 130 3000");
			COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/" + g);
			COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:shrine_" + g);
		}
		COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:citadel");
		COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:giant_statue");
		COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:great_bridge");
		COMMANDS.add("execute in herobrine:the_darkness run locate structure herobrine:ziggurat");
		// Sötétség V.: a végső boss
		COMMANDS.add("execute in herobrine:the_darkness run summon herobrine:the_darkness 3300 140 3000");
		COMMANDS.add("loot spawn 3010 120 3010 loot herobrine:entities/the_darkness");
		COMMANDS.add("execute in herobrine:the_darkness run setblock 3305 140 3005 herobrine:dark_pylon[lit=true]");
		COMMANDS.add("WAIT");
		COMMANDS.add("WAIT");
		COMMANDS.add("data get block 3020 120 3020 Items");
		COMMANDS.add("data get block 3022 120 3020 Items");
		COMMANDS.add("WAIT");
		COMMANDS.add("STOP");

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			HerobrineMod.LOGGER.info("[SMOKETEST] server started");
			// Névtér-átvezetés: a régi azonosítók az új tárgyakra mutatnak.
			net.minecraft.resources.Identifier old = net.minecraft.resources.Identifier.parse("herobrine_visszateres:nullite_ingot");
			if (!old.getNamespace().equals("herobrine") || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(old)) {
				throw new IllegalStateException("[SMOKETEST] namespace migration failed: " + old);
			}
			HerobrineMod.LOGGER.info("[SMOKETEST] namespace migration ok");
			if (server.getLevel(hu.kriwdi.herobrine.darkness.Darkness.LEVEL) == null) {
				throw new IllegalStateException("[SMOKETEST] the Darkness dimension did not load");
			}
			HerobrineMod.LOGGER.info("[SMOKETEST] darkness dimension ok");
			if (server.getLevel(hu.kriwdi.herobrine.haunt.Dreams.LEVEL) == null) throw new IllegalStateException("[SMOKETEST] the dream dimension did not load");
		});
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
