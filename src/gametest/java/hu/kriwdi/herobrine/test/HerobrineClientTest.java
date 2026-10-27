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
				server.runCommand("summon herobrine_visszateres:" + mob + " " + x + " 200 9 {NoAI:1b,Rotation:[180f,0f],PersistenceRequired:1b}");
				x += 2;
			}
			server.runCommand("summon minecraft:cow -3 200 4 {NoAI:1b,Rotation:[160f,0f]}");
			server.runCommand("summon minecraft:pig 0 200 4 {NoAI:1b,Rotation:[180f,0f]}");
			server.runCommand("summon minecraft:zombie 3 200 4 {NoAI:1b,Rotation:[200f,0f]}");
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
			server.runCommand("kill @e[type=herobrine_visszateres:herobrine_boss]");
			context.waitTicks(100);
			server.runCommand("execute in minecraft:the_nether run tp @p 0 85 70 180 10");
			context.waitTicks(60);
			context.takeScreenshot("castle_collapse");
		}
	}
}
