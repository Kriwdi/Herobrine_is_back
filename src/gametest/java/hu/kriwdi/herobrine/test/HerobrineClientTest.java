package hu.kriwdi.herobrine.test;

import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.haunt.Phase;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

/**
 * Kliens-oldali füstteszt a CI-hoz: világot hoz létre, Herobrine-t és szolgáit megidézi a játékos elé,
 * fehér szemű állatokat készít, és képernyőképeket készít a renderelésről és a HUD-ról.
 */
public class HerobrineClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		String galleryEnv = System.getenv("HB_GALLERY");
		if (galleryEnv != null && !galleryEnv.isEmpty()) {
			StructureGallery.run(context, galleryEnv);
			return;
		}
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			var server = singleplayer.getServer();
			server.runCommand("fill -12 199 -4 12 199 16 minecraft:stone");
			server.runCommand("fill -12 200 -4 12 210 16 minecraft:air");
			server.runCommand("time set noon");
			server.runCommand("tp @a 0 200 0 0 10");
			context.waitTicks(20);
			String[] mobs = {"herobrine", "cultist", "herobrine_boss", "shade", "crawler", "haunted_miner", "knight", "executioner", "stalker", "lost_soul"};
			int x = -9;
			for (String mob : mobs) {
				server.runCommand("summon herobrine:" + mob + " " + x + " 200 9 {NoAI:1b,Rotation:[180f,0f],PersistenceRequired:1b}");
				x += 2;
			}
			server.runCommand("summon minecraft:cow -3 200 4 {NoAI:1b,Rotation:[160f,0f]}");
			server.runCommand("summon minecraft:pig 0 200 4 {NoAI:1b,Rotation:[180f,0f]}");
			server.runCommand("summon minecraft:zombie 3 200 4 {NoAI:1b,Rotation:[200f,0f]}");
			server.runCommand("setblock -2 200 5 herobrine:herobrine_head[facing=north]");
			server.runCommand("summon minecraft:armor_stand 1 200 6 {Rotation:[180f,0f],ShowArms:1b,equipment:{head:{id:\"herobrine:herobrine_mask\",count:1},mainhand:{id:\"herobrine:blessed_bell\",count:1}}}");
			server.runCommand("herobrine level @p set 72");
			context.waitTicks(10);
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(-6, 195, 2, 6, 205, 6))) {
					Corruption.possess(level, mob, Phase.HOSTILE, 20 * 120);
				}
			});
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("herobrine_day");
			context.setScreen(() -> new hu.kriwdi.herobrine.client.HerobrineConfigScreen(null));
			context.waitTicks(5);
			context.takeScreenshot("config_screen");
			context.setScreen(() -> null);
			context.waitTicks(5);

			server.runCommand("time set midnight");
			context.waitTicks(40);
			context.takeScreenshot("herobrine_night");

			server.runCommand("herobrine summon @p stalk");
			context.waitTicks(60);
			context.takeScreenshot("herobrine_stalk");

			// Hamis chat, hamis tablista-név, utánzott hangok
			server.runCommand("herobrine event @p fake_chat");
			server.runCommand("herobrine event @p fake_chat");
			server.runCommand("herobrine event @p tab_ghost");
			server.runCommand("herobrine event @p mimic");
			context.waitTicks(20);
			context.getInput().holdKey(options -> options.keyPlayerList);
			context.waitTicks(5);
			context.takeScreenshot("tab_ghost");
			context.getInput().releaseKey(options -> options.keyPlayerList);

			// Struktúra-túra: mindegyik egy előkészített sík területen épül, felülről fotózva
			server.runCommand("herobrine level @p set 0");
			server.runCommand("time set noon");
			server.runCommand("gamemode spectator @p");
			String[] overworld = {"village", "graveyard", "temple", "camp", "well", "white_forest", "watchtower", "shrine", "obelisk", "cross"};
			for (int i = 0; i < overworld.length; i++) {
				int bx = 3000 + i * 120;
				server.runCommand("tp @p " + bx + " 175 30 180 35");
				context.waitTicks(10);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand("fill " + (bx - 20) + " 140 -20 " + (bx + 20) + " 149 20 minecraft:dirt");
				server.runCommand("fill " + (bx - 20) + " 150 -20 " + (bx + 20) + " 150 20 minecraft:grass_block");
				server.runCommand("fill " + (bx - 20) + " 151 -20 " + (bx + 20) + " 160 20 minecraft:air");
				server.runCommand("fill " + (bx - 20) + " 161 -20 " + (bx + 20) + " 172 20 minecraft:air");
				server.runCommand("execute positioned " + bx + " 151 0 run herobrine build " + overworld[i]);
				context.waitTicks(30);
				singleplayer.getConnection().waitForChunksRender();
				context.takeScreenshot("struct_" + overworld[i]);
			}
			// Víz alatti szentély egy vízmedencében
			server.runCommand("tp @p 5000 140 14 180 20");
			context.waitTicks(10);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("fill 4980 120 -20 5020 120 20 minecraft:stone");
			server.runCommand("fill 4980 121 -20 5020 136 20 minecraft:water");
			server.runCommand("execute positioned 5000 121 0 run herobrine build sunken_shrine");
			server.runCommand("effect give @p minecraft:night_vision 60 0 true");
			server.runCommand("tp @p 5000 131 15 180 25");
			context.waitTicks(30);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("struct_sunken_shrine");
			// Nether struktúrák
			String[] nether = {"nether_altar", "nether_tower", "sacrifice_circle", "soul_prison", "skull"};
			for (int i = 0; i < nether.length; i++) {
				int bx = 800 + i * 120;
				server.runCommand("execute in minecraft:the_nether run tp @p " + bx + " 90 19 180 38");
				context.waitTicks(10);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand("execute in minecraft:the_nether run fill " + (bx - 20) + " 50 -20 " + (bx + 20) + " 60 20 minecraft:netherrack");
				server.runCommand("execute in minecraft:the_nether run fill " + (bx - 20) + " 61 -20 " + (bx + 20) + " 78 20 minecraft:air");
				server.runCommand("execute in minecraft:the_nether run fill " + (bx - 20) + " 79 -20 " + (bx + 20) + " 96 20 minecraft:air");
				server.runCommand("execute in minecraft:the_nether positioned " + bx + " 61 0 run herobrine build " + nether[i]);
				context.waitTicks(30);
				singleplayer.getConnection().waitForChunksRender();
				context.takeScreenshot("struct_" + nether[i]);
			}

			// Új biomok (5. kör): a talaj-featurek 2x2 chunkon
			String[][] biomes = {{"minecraft:overworld", "abandoned_fields_ground", "minecraft:grass_block", "150"}, {"minecraft:overworld", "silence_swamp_ground", "minecraft:grass_block", "150"},
					{"minecraft:overworld", "white_forest_trees", "minecraft:grass_block", "150"}, {"minecraft:the_nether", "sacrificial_fields_ground", "minecraft:netherrack", "60"},
					{"minecraft:the_nether", "cathedral_valley_ground", "minecraft:netherrack", "60"}, {"minecraft:the_nether", "soul_forest_ground", "minecraft:netherrack", "60"},
					{"minecraft:the_end", "empty_wasteland_ground", "minecraft:end_stone", "60"}, {"minecraft:the_end", "burnt_end_forest_ground", "minecraft:end_stone", "60"}};
			for (int i = 0; i < biomes.length; i++) {
				String in = "execute in " + biomes[i][0] + " ";
				int bx = 7008 + i * 128, y = Integer.parseInt(biomes[i][3]);
				server.runCommand(in + "run tp @p " + (bx + 16) + " " + (y + 26) + " " + 7060 + " 180 32");
				context.waitTicks(10);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand(in + "run fill " + bx + " " + (y - 6) + " 7008 " + (bx + 31) + " " + y + " 7039 " + biomes[i][2]);
				server.runCommand(in + "run fill " + bx + " " + (y + 1) + " 7008 " + (bx + 31) + " " + (y + 30) + " 7039 minecraft:air");
				if (biomes[i][1].startsWith("silence")) {
					server.runCommand(in + "run fill " + (bx + 10) + " " + y + " 7014 " + (bx + 20) + " " + y + " 7024 minecraft:water");
				}
				if (biomes[i][1].startsWith("burnt")) {
					server.runCommand(in + "run place feature minecraft:chorus_plant " + (bx + 8) + " " + (y + 1) + " 7016");
					server.runCommand(in + "run place feature minecraft:chorus_plant " + (bx + 24) + " " + (y + 1) + " 7030");
				}
				for (int cx = 0; cx < 2; cx++) {
					for (int cz = 0; cz < 2; cz++) {
						server.runCommand(in + "positioned " + (bx + cx * 16 + 8) + " " + (y + 1) + " " + (7016 + cz * 16) + " run herobrine build " + biomes[i][1]);
					}
				}
				context.waitTicks(30);
				singleplayer.getConnection().waitForChunksRender();
				context.takeScreenshot("biome_" + biomes[i][1].replace("_ground", ""));
			}

			// End: Null-struktúrák és a Null-teremtmények
			String[] end = {"null_monolith", "broken_chunk", "void_temple"};
			for (int i = 0; i < end.length; i++) {
				int bx = 2000 + i * 120;
				server.runCommand("execute in minecraft:the_end run tp @p " + bx + " 92 26 180 30");
				context.waitTicks(10);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand("execute in minecraft:the_end run fill " + (bx - 20) + " 50 -20 " + (bx + 20) + " 60 20 minecraft:end_stone");
				server.runCommand("execute in minecraft:the_end run fill " + (bx - 20) + " 61 -20 " + (bx + 20) + " 80 20 minecraft:air");
				server.runCommand("execute in minecraft:the_end run fill " + (bx - 20) + " 81 -20 " + (bx + 20) + " 100 20 minecraft:air");
				server.runCommand("execute in minecraft:the_end positioned " + bx + " 61 0 run herobrine build " + end[i]);
				context.waitTicks(30);
				singleplayer.getConnection().waitForChunksRender();
				context.takeScreenshot("struct_" + end[i]);
			}
			server.runCommand("execute in minecraft:the_end run tp @p 2500 62 7 180 5");
			context.waitTicks(10);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute in minecraft:the_end run fill 2490 58 -6 2510 60 12 minecraft:end_stone");
			server.runCommand("execute in minecraft:the_end run fill 2490 61 -6 2510 75 12 minecraft:air");
			String[] endMobs = {"null", "glitch", "void_walker", "fragment", "null_sentinel"};
			for (int i = 0; i < endMobs.length; i++) {
				server.runCommand("execute in minecraft:the_end run summon herobrine:" + endMobs[i] + " " + (2496 + i * 2) + " 61 0 {NoAI:1b,Rotation:[0f,0f],PersistenceRequired:1b}");
			}
			context.waitTicks(20);
			context.takeScreenshot("end_mobs");

			// A saját modellű mobok közelről (galéria): kettesével, hogy jól látsszanak
			String[][] gallery = {{"cinder_wraith", "ash_crawler"}, {"bone_rider", "basalt_golem"}, {"null", "glitch"}, {"void_walker", "fragment"}, {"null_sentinel", "null_boss"}, {"shade", "crawler"}, {"haunted_miner", "knight"}, {"executioner", "stalker"}, {"lost_soul", "cultist"}, {"shadow_crow", "soul_companion"}, {"soul_owl", "soul_owl"}, {"light_moth", "lantern_fish"}, {"shadow_wolf", "watching_eye"}, {"ash_wanderer", "glass_spider"}, {"heart_leech", "ghost_citizen"}, {"bone_scorpion", "abyss_eel"}, {"mute", "barkguard"}, {"spiked_floater", "light_eater"}, {"light_hunter", "echo"}, {"night_strider", "night_strider"}, {"herobrine", "herobrine_boss"}};
			server.runCommand("execute in minecraft:the_end run fill 2590 58 -6 2610 60 12 minecraft:end_stone");
			server.runCommand("execute in minecraft:the_end run fill 2590 61 -6 2610 75 12 minecraft:air");
			for (int g = 0; g < gallery.length; g++) {
				server.runCommand("execute in minecraft:the_end run tp @e[type=!minecraft:player,x=2600,y=61,z=0,distance=..20] 2600 -120 0");
				server.runCommand("execute in minecraft:the_end run tp @p 2600 61 6.5 180 8");
				for (int k = 0; k < 2; k++) {
					server.runCommand("execute in minecraft:the_end run summon herobrine:" + gallery[g][k] + " " + (2598.5 + k * 3) + " 61 1 {NoAI:1b,Rotation:[" + (k == 0 ? "-25" : "25") + "f,0f],PersistenceRequired:1b}");
				}
				server.runCommand("execute in minecraft:the_end run item replace entity @e[type=herobrine:knight,distance=..30,x=2600,y=61,z=0] weapon.mainhand with minecraft:netherite_sword");
				server.runCommand("execute in minecraft:the_end run item replace entity @e[type=herobrine:executioner,distance=..30,x=2600,y=61,z=0] weapon.mainhand with minecraft:netherite_axe");
				server.runCommand("execute in minecraft:the_end run item replace entity @e[type=herobrine:haunted_miner,distance=..30,x=2600,y=61,z=0] weapon.mainhand with minecraft:iron_pickaxe");
				context.waitTicks(25);
				context.takeScreenshot("rig_" + gallery[g][0]);
			}
			// A nyolc biom-őrző egyenként
			String[] guardians = {"ash_shepherd", "thousand_eyed", "glass_colossus", "beating_heart", "last_king", "bone_worm", "abyssal", "silent_one"};
			for (String g : guardians) {
				server.runCommand("execute in minecraft:the_end run tp @e[type=!minecraft:player,x=2600,y=61,z=0,distance=..20] 2600 -120 0");
				server.runCommand("execute in minecraft:the_end run tp @p 2600 63 9.5 180 12");
				server.runCommand("execute in minecraft:the_end run summon herobrine:" + g + " 2600.5 61 0.5 {NoAI:1b,Rotation:[0f,0f],PersistenceRequired:1b}");
				context.waitTicks(25);
				context.takeScreenshot("guardian_" + g);
			}
			server.runCommand("execute in minecraft:the_end run tp @e[type=!minecraft:player,x=2600,y=61,z=0,distance=..20] 2600 -120 0");

			// Új blokkok, festmények, árnyit páncél és fegyverek
			server.runCommand("execute in minecraft:the_end run fill 2593 61 -2 2607 67 -2 minecraft:polished_blackstone_bricks");
			server.runCommand("execute in minecraft:the_end run setblock 2597 61 1 herobrine:blessed_candle");
			server.runCommand("execute in minecraft:the_end run setblock 2599 61 1 herobrine:ritual_table");
			server.runCommand("execute in minecraft:the_end run setblock 2602 61 1 herobrine:herobrine_statue[facing=south,head=east]");
			server.runCommand("execute in minecraft:the_end run setblock 2604 61 1 herobrine:shadowite_block");
			server.runCommand("execute in minecraft:the_end run setblock 2605 61 1 herobrine:soul_crystal_block");
			server.runCommand("execute in minecraft:the_end run setblock 2606 61 1 herobrine:shadowite_ore");
			server.runCommand("execute in minecraft:the_end run setblock 2606 62 1 herobrine:null_shard_ore");
			server.runCommand("execute in minecraft:the_end run setblock 2605 62 1 herobrine:soul_crystal_ore");
			server.runCommand("execute in minecraft:the_end run setblock 2604 62 1 herobrine:nullite_ore");
			server.runCommand("execute in minecraft:the_end run setblock 2604 63 1 herobrine:nullite_block");
			server.runCommand("execute in minecraft:the_end run summon minecraft:painting 2596 64 -1 {variant:\"herobrine:white_eyes\",facing:0b}");
			server.runCommand("execute in minecraft:the_end run summon minecraft:painting 2600 64 -1 {variant:\"herobrine:the_watcher\",facing:0b}");
			server.runCommand("execute in minecraft:the_end run summon minecraft:painting 2603 65 -1 {variant:\"herobrine:the_last_village\",facing:0b}");
			server.runCommand("execute in minecraft:the_end run summon minecraft:armor_stand 2594.5 61 1.5 {ShowArms:1b,Rotation:[0f,0f],equipment:{head:{id:\"herobrine:shadowite_helmet\"},chest:{id:\"herobrine:shadowite_chestplate\"},legs:{id:\"herobrine:shadowite_leggings\"},feet:{id:\"herobrine:shadowite_boots\"},mainhand:{id:\"herobrine:soul_scythe\"},offhand:{id:\"herobrine:blessed_sword\"}}}");
			server.runCommand("execute in minecraft:the_end run tp @p 2600 62 7 180 12");
			context.waitTicks(30);
			context.takeScreenshot("new_blocks");
			// Az új biomok blokkjai egy sorban
			String[] biomeBlocks = {"white_log", "stripped_white_log", "white_planks", "white_leaves", "white_door", "white_trapdoor", "white_fence", "rotten_hay",
					"silent_mud", "blood_soil", "polished_obsidian", "obsidian_bricks", "chiseled_obsidian", "soul_log", "soul_leaves", "void_glass", "end_ash",
					"charred_chorus", "ember_end_stone"};
			server.runCommand("execute in minecraft:the_end run fill 2588 60 12 2612 70 16 minecraft:air");
			server.runCommand("execute in minecraft:the_end run fill 2588 60 15 2612 60 15 minecraft:polished_blackstone_bricks");
			for (int i = 0; i < biomeBlocks.length; i++) {
				server.runCommand("execute in minecraft:the_end run setblock " + (2591 + i) + " 61 15 herobrine:" + biomeBlocks[i]);
			}
			for (String plant : new String[]{"withered_wheat", "dead_reeds", "soul_sprouts"}) {
				int px = plant.equals("withered_wheat") ? 2591 : plant.equals("dead_reeds") ? 2593 : 2595;
				server.runCommand("execute in minecraft:the_end run setblock " + px + " 61 14 minecraft:dirt");
				server.runCommand("execute in minecraft:the_end run setblock " + px + " 62 14 herobrine:" + plant);
			}
			server.runCommand("execute in minecraft:the_end run setblock 2598 61 14 herobrine:ashcoal_torch");
			server.runCommand("execute in minecraft:the_end run setblock 2600 61 14 herobrine:hush_moss");
			server.runCommand("execute in minecraft:the_end run tp @p 2600 64 22 180 18");
			context.waitTicks(30);
			context.takeScreenshot("biome_blocks");
			server.runCommand("execute in minecraft:the_end run kill @e[type=minecraft:painting,x=2600,y=61,z=0,distance=..20]");
			server.runCommand("execute in minecraft:the_end run kill @e[type=minecraft:armor_stand,x=2600,y=61,z=0,distance=..20]");

			// Null: a fordított oltár, a lebegő aréna és a harc vége
			server.runCommand("kill @e[type=!minecraft:player,distance=..40]");
			server.runCommand("execute in minecraft:the_end run tp @p 2500 62 9 180 25");
			context.waitTicks(5);
			server.runCommand("herobrine event @p null_altar");
			server.runCommand("execute in minecraft:the_end run setblock 2500 62 5 herobrine:herobrine_head");
			context.waitTicks(20);
			context.takeScreenshot("null_altar");
			server.runCommand("execute in minecraft:the_end run setblock 2500 62 5 minecraft:air");
			server.runCommand("gamemode survival @p");
			server.runCommand("effect give @p minecraft:resistance 60 4 true");
			server.runCommand("herobrine event @p null_boss");
			context.waitTicks(80);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute in minecraft:the_end run tp @p 2500 166 30 180 35");
			context.waitTicks(10);
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(30);
			context.takeScreenshot("null_arena");
			server.runCommand("execute in minecraft:the_end run kill @e[type=herobrine:null_boss]");
			context.waitTicks(30);
			context.takeScreenshot("null_defeated");
			context.waitTicks(100);
			server.runCommand("gamemode creative @p");
			server.runCommand("effect clear @p");

			// A Sötétség: új blokkok, az ősi kapu az Enden, majd maga a dimenzió és egy kijárati kapu
			server.runCommand("execute in minecraft:the_end run tp @p 2800 63 10 180 15");
			context.waitTicks(30);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute in minecraft:the_end run fill 2785 58 -6 2815 60 12 minecraft:end_stone");
			server.runCommand("execute in minecraft:the_end run fill 2785 61 -6 2815 75 12 minecraft:air");
			server.runCommand("execute in minecraft:the_end run setblock 2792 61 0 herobrine:gloomstone");
			server.runCommand("execute in minecraft:the_end run setblock 2794 61 0 herobrine:cobbled_gloomstone");
			server.runCommand("execute in minecraft:the_end run setblock 2796 61 0 herobrine:polished_gloomstone");
			server.runCommand("execute in minecraft:the_end run setblock 2798 61 0 herobrine:gloomstone_bricks");
			server.runCommand("execute in minecraft:the_end run setblock 2800 61 0 herobrine:chiseled_gloomstone");
			server.runCommand("execute in minecraft:the_end run setblock 2802 61 0 herobrine:ashen_soil");
			server.runCommand("execute in minecraft:the_end run setblock 2804 61 0 herobrine:gloom_dirt");
			server.runCommand("execute in minecraft:the_end run setblock 2806 61 0 herobrine:abyssal_bedrock");
			server.runCommand("execute in minecraft:the_end run setblock 2792 63 0 herobrine:shadow_log");
			server.runCommand("execute in minecraft:the_end run setblock 2794 63 0 herobrine:shadow_planks");
			server.runCommand("execute in minecraft:the_end run setblock 2796 63 0 herobrine:shadow_foliage");
			server.runCommand("execute in minecraft:the_end run setblock 2798 63 0 herobrine:light_crystal_ore");
			server.runCommand("execute in minecraft:the_end run setblock 2800 63 0 herobrine:light_crystal_block");
			server.runCommand("execute in minecraft:the_end run setblock 2802 63 0 herobrine:crystal_lamp");
			server.runCommand("execute in minecraft:the_end run setblock 2804 63 0 herobrine:ancient_gate_frame");
			server.runCommand("execute in minecraft:the_end run setblock 2806 63 0 herobrine:gate_keystone");
			server.runCommand("execute in minecraft:the_end run setblock 2793 61 3 herobrine:glowcap");
			server.runCommand("execute in minecraft:the_end run setblock 2795 61 3 herobrine:dusk_moss");
			server.runCommand("execute in minecraft:the_end run setblock 2797 61 3 herobrine:crystal_lantern");
			server.runCommand("execute in minecraft:the_end run setblock 2799 61 3 herobrine:ancient_lantern");
			server.runCommand("execute in minecraft:the_end run setblock 2801 61 3 herobrine:darkness_portal");
			server.runCommand("execute in minecraft:the_end run setblock 2803 61 3 herobrine:shadow_chest[facing=south]");
			context.waitTicks(20);
			context.takeScreenshot("darkness_blocks");
			server.runCommand("execute in minecraft:the_end run tp @p 2700 64 12 180 5");
			context.waitTicks(30);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute in minecraft:the_end run fill 2680 50 -20 2720 60 20 minecraft:end_stone");
			server.runCommand("execute in minecraft:the_end run fill 2680 61 -20 2720 90 20 minecraft:air");
			server.runCommand("execute in minecraft:the_end positioned 2700 61 0 run herobrine build ancient_gate");
			server.runCommand("execute in minecraft:the_end run tp @p 2700 64 12 180 5");
			context.waitTicks(30);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("darkness_gate_closed");
			server.runCommand("execute in minecraft:the_end run fill 2699 62 0 2701 65 0 herobrine:darkness_portal replace minecraft:air");
			context.waitTicks(20);
			context.takeScreenshot("darkness_gate_open");
			server.runCommand("execute in herobrine:the_darkness run tp @p 3000 150 3000 135 25");
			context.waitTicks(60);
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("darkness_landscape");
			server.runCommand("execute in herobrine:the_darkness positioned 3200 100 3200 run herobrine build exit_gate");
			server.runCommand("execute in herobrine:the_darkness run spreadplayers 3200 3208 0 1 false @p");
			server.runCommand("execute as @p at @s run tp @s ~ ~5 ~ facing 3200 ~ 3200");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(20);
			context.takeScreenshot("darkness_exit_gate");
			server.runCommand("effect give @p minecraft:night_vision 60 0 true");
			context.waitTicks(20);
			context.takeScreenshot("darkness_exit_gate_nv");
			server.runCommand("execute in herobrine:the_darkness run tp @p 3000 150 3000 135 25");
			context.waitTicks(40);
			context.takeScreenshot("darkness_landscape_nv");
			server.runCommand("effect clear @p");
			server.runCommand("execute in herobrine:the_darkness run locate biome herobrine:shadow_forest");
			// Sötétség II.: a biomok díszei egymás mellett (éjjellátással)
			String[] decor = {"field_of_eyes", "glass_spikes", "heartbeat_swamp", "ruin_city", "bone_desert", "black_ocean", "silence_zone"};
			server.runCommand("effect give @p minecraft:night_vision 600 0 true");
			for (int i = 0; i < decor.length; i++) {
				int bx = 4008 + i * 96;
				server.runCommand("execute in herobrine:the_darkness run tp @p " + bx + " 160 4008");
				context.waitTicks(40);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand("execute in herobrine:the_darkness positioned " + bx + " 100 4008 run herobrine build " + decor[i] + "_decor");
				server.runCommand("execute in herobrine:the_darkness positioned " + (bx + 16) + " 100 4008 run herobrine build " + decor[i] + "_decor");
				server.runCommand("execute in herobrine:the_darkness positioned " + bx + " 100 4024 run herobrine build " + decor[i] + "_decor");
				server.runCommand("execute in herobrine:the_darkness positioned " + (bx + 16) + " 100 4024 run herobrine build " + decor[i] + "_decor");
				server.runCommand("execute in herobrine:the_darkness run spreadplayers " + (bx + 16) + " 4040 0 1 false @p");
				server.runCommand("execute as @p at @s run tp @s ~ ~10 ~ facing " + (bx + 16) + " ~2 4016");
				context.waitTicks(30);
				singleplayer.getConnection().waitForChunksRender();
				context.waitTicks(10);
				context.takeScreenshot("darkness_biome_" + decor[i]);
			}
			// Sötétség IV.: szentély és monumentális építmények (éjjellátással)
			String[][] megas = {{"shrine_last_king", "24", "10"}, {"citadel", "70", "30"}, {"giant_statue", "44", "22"}, {"great_bridge", "40", "14"}, {"ziggurat", "44", "18"}};
			for (int i = 0; i < megas.length; i++) {
				int bx = 6000 + i * 400;
				int back = Integer.parseInt(megas[i][1]), up = Integer.parseInt(megas[i][2]);
				server.runCommand("execute in herobrine:the_darkness run tp @p " + bx + " 180 " + (6000 + back / 2));
				context.waitTicks(60);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand("execute in herobrine:the_darkness positioned " + bx + " 100 6000 run herobrine build " + megas[i][0]);
				// Kamera: a középponttól délre, a terep fölött, a középpont felé nézve
				server.runCommand("execute in herobrine:the_darkness positioned " + bx + " 0 " + (6000 + back) + " positioned over world_surface run tp @p ~ ~" + up + " ~ facing " + bx + " ~" + (up / 3) + " 6000");
				context.waitTicks(40);
				singleplayer.getConnection().waitForChunksRender();
				context.waitTicks(20);
				context.takeScreenshot("mega_" + megas[i][0]);
			}
			server.runCommand("execute in herobrine:the_darkness run kill @e[type=!minecraft:player,distance=..2000,x=6800,y=100,z=6000]");
			// A végső harc: trónterem, a három fázis
			server.runCommand("execute in herobrine:the_darkness run tp @p 9000 200 6030");
			context.waitTicks(60);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute in herobrine:the_darkness positioned 9000 100 6000 run herobrine build citadel");
			server.runCommand("execute in herobrine:the_darkness positioned 9000 0 6030 positioned over world_surface run tp @p ~ ~1 ~ facing 9000 ~10 6000");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("final_citadel_gate");
			server.runCommand("herobrine throne @p");
			context.waitTicks(10);
			server.runCommand("gamemode survival @p");
			server.runCommand("effect give @p minecraft:resistance 120 4 true");
			server.runCommand("execute as @e[type=herobrine:the_darkness,limit=1] at @s run tp @p ~ ~-4 ~12 facing ~ ~-2 ~");
			context.waitTicks(60);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("final_boss_phase1");
			server.runCommand("execute as @e[type=herobrine:the_darkness,limit=1] at @s run fill ~-14 ~-10 ~-14 ~14 ~ ~14 herobrine:dark_pylon[lit=true] replace herobrine:dark_pylon");
			context.waitTicks(60);
			server.runCommand("execute as @e[type=herobrine:the_darkness,limit=1] at @s run tp @p ~ ~-3 ~11 facing ~ ~2 ~");
			context.waitTicks(10);
			context.takeScreenshot("final_boss_phase2");
			server.runCommand("damage @e[type=herobrine:the_darkness,limit=1] 600 minecraft:generic");
			server.runCommand("item replace entity @p weapon.mainhand with minecraft:torch");
			context.waitTicks(40);
			server.runCommand("execute as @e[type=herobrine:the_darkness,limit=1] at @s run tp @p ~ ~ ~5 facing ~ ~3 ~");
			context.waitTicks(10);
			context.takeScreenshot("final_boss_phase3");
			// Túl gyorsan ment: a rejtett 4. fázis (Kétségbeesés), aztán a vég
			server.runCommand("execute in herobrine:the_darkness run kill @e[type=herobrine:the_darkness]");
			context.waitTicks(50);
			context.takeScreenshot("final_boss_despair");
			server.runCommand("execute in herobrine:the_darkness run kill @e[type=herobrine:the_darkness]");
			context.waitTicks(40);
			context.takeScreenshot("final_boss_defeated");
			server.runCommand("gamemode creative @p");
			server.runCommand("effect clear @p");
			server.runCommand("item replace entity @p weapon.mainhand with minecraft:air");
			server.runCommand("effect clear @p");
			// Éjkő felszerelés páncéltartón
			server.runCommand("execute in minecraft:the_end run summon minecraft:armor_stand 2803.5 61 6.5 {ShowArms:1b,Rotation:[180f,0f],equipment:{head:{id:\"herobrine:nightstone_helmet\"},chest:{id:\"herobrine:nightstone_chestplate\"},legs:{id:\"herobrine:nightstone_leggings\"},feet:{id:\"herobrine:nightstone_boots\"},mainhand:{id:\"herobrine:nightstone_sword\"},offhand:{id:\"herobrine:nightstone_pickaxe\"}}}");
			server.runCommand("execute in minecraft:the_end run tp @p 2803.5 62.5 2.5 0 10");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("nightstone_armor");
			// Baljós események és a Sápadt kereskedő az overworldben
			server.runCommand("execute in minecraft:overworld run spreadplayers 0 0 0 1 false @p");
			server.runCommand("time set 6000");
			server.runCommand("gamerule doDaylightCycle false");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("herobrine event @p white_fog");
			context.waitTicks(120);
			context.takeScreenshot("omen_white_fog");
			server.runCommand("herobrine event @p eclipse");
			context.waitTicks(60);
			context.takeScreenshot("omen_eclipse");
			server.runCommand("execute as @p at @s run summon herobrine:pale_trader ^ ^ ^3 {NoAI:1b}");
			server.runCommand("execute as @p at @s run tp @s ~ ~ ~ facing entity @e[type=herobrine:pale_trader,limit=1,sort=nearest] eyes");
			context.waitTicks(30);
			context.takeScreenshot("pale_trader");
			// Torz falu és az álomvilág
			server.runCommand("execute in minecraft:overworld run spreadplayers 400 400 0 1 false @p");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("execute as @p at @s run herobrine build twisted_village");
			server.runCommand("execute as @p at @s run tp @s ~ ~12 ~16 facing ~ ~ ~");
			context.waitTicks(40);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("twisted_village");
			server.runCommand("execute in minecraft:overworld run spreadplayers 400 400 0 1 false @p");
			server.runCommand("herobrine event @p dream");
			context.waitTicks(100);
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("dream_world");
			server.runCommand("execute in minecraft:the_end run tp @p 2600 62 7 180 12");
			context.waitTicks(20);

			// Ostrom éjjel a falunál
			server.runCommand("gamemode creative @p");
			server.runCommand("time set midnight");
			server.runCommand("tp @p 3000 151 8 180 10");
			context.waitTicks(20);
			singleplayer.getConnection().waitForChunksRender();
			server.runCommand("herobrine event @p siege");
			context.waitTicks(140);
			context.takeScreenshot("siege");
			server.runCommand("time set noon");

			// A Nether-kastély és a boss harc
			server.runCommand("gamemode creative @p");
			server.runCommand("execute in minecraft:the_nether run tp @p 0 100 90 180 10");
			context.waitTicks(60);
			server.runCommand("execute in minecraft:the_nether positioned 0 72 0 run herobrine arena");
			context.waitTicks(20);
			server.waitFor(s -> !hu.kriwdi.herobrine.world.Arena.isBusy(), 20 * 120);
			server.runCommand("execute in minecraft:the_nether run tp @p 20 100 47 160 22");
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("castle_far");
			server.runCommand("execute in minecraft:the_nether run tp @p 0 73 40 180 -5");
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(20);
			context.takeScreenshot("castle_gate");
			server.runCommand("execute in minecraft:the_nether run tp @p 0 95 -3 180 5");
			singleplayer.getConnection().waitForChunksRender();
			context.waitTicks(20);
			context.takeScreenshot("castle_throne");
			server.runCommand("gamemode survival @p");
			server.runCommand("herobrine boss");
			context.waitTicks(50);
			context.takeScreenshot("boss_intro");
			context.waitTicks(90);
			context.takeScreenshot("boss_fight");
			server.runCommand("gamemode creative @p");
			server.runCommand("kill @e[type=herobrine:herobrine_boss]");
			context.waitTicks(100);
			server.runCommand("execute in minecraft:the_nether run tp @p 0 85 70 180 10");
			context.waitTicks(60);
			context.takeScreenshot("castle_collapse");
		}
	}
}
