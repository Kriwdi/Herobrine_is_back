package hu.kriwdi.herobrine.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Bemutató képek (HB_GALLERY=showcase, vagy showcase:jelenet1,jelenet2): valódi tájon, HUD nélkül, 1920x1080-ban,
 * hangulatos napszakban. A Modrinth/README galériához.
 */
final class Showcase {
	private static final int W = 1920, H = 1080;

	static void run(ClientGameTestContext context, String filter) {
		java.util.Set<String> only = filter.startsWith("showcase:") ? java.util.Set.of(filter.substring(9).split(",")) : null;
		try (TestSingleplayerContext sp = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(ui -> ui.setSeed("herobrine")).create()) {
			sp.getConnection().waitForChunksRender();
			TestServerContext server = sp.getServer();
			server.runCommand("gamemode spectator @a");
			server.runCommand("herobrine level @p set 0");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("weather clear");
			context.getInput().pressKey(options -> options.keyToggleGui);
			Showcase s = new Showcase(context, sp, server);
			if (want(only, "herobrine")) s.herobrineDusk();
			if (want(only, "creatures")) s.creatures();
			if (want(only, "village")) s.village();
			if (want(only, "watchtower")) s.watchtower();
			if (want(only, "temple")) s.temple();
			if (want(only, "graveyard")) s.graveyard();
			if (want(only, "white_forest")) s.whiteForest();
			if (want(only, "nether")) s.nether();
			if (want(only, "end")) s.end();
			if (want(only, "darkness")) s.darkness();
			context.getInput().pressKey(options -> options.keyToggleGui);
		}
	}

	private static boolean want(java.util.Set<String> only, String name) {
		return only == null || only.contains(name);
	}

	private final ClientGameTestContext context;
	private final TestSingleplayerContext sp;
	private final TestServerContext server;

	private Showcase(ClientGameTestContext context, TestSingleplayerContext sp, TestServerContext server) {
		this.context = context;
		this.sp = sp;
		this.server = server;
	}

	// ------------------------------------------------------------------ jelenetek

	/** Herobrine egy erdő szélén áll naplementekor, és téged néz. */
	private void herobrineDusk() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:forest", 900, 0);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		load(Level.OVERWORLD, x, z);
		int gy = ground(Level.OVERWORLD, x, z);
		time(12700);
		int cz = z + 11;
		int cy = ground(Level.OVERWORLD, x, cz);
		summon(Level.OVERWORLD, "herobrine:herobrine", x + 0.5, gy, z + 0.5, 0);
		shotLookAt(Level.OVERWORLD, x + 1.5, cy + 1.7, cz + 0.5, x + 0.5, gy + 1.5, z + 0.5, "herobrine_forest_dusk");
		time(14500);
		shotLookAt(Level.OVERWORLD, x - 2.5, cy + 1.6, cz - 2.5, x + 0.5, gy + 1.6, z + 0.5, "herobrine_forest_night");
		kill();
	}

	/** A mod lényei sorban, egy mező közepén, alkonyatkor. */
	private void creatures() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:plains", 1400, 0);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		load(Level.OVERWORLD, x, z);
		clearTrees(Level.OVERWORLD, x, z, 14);
		time(12500);
		String[] mobs = {"crawler", "cultist", "knight", "executioner", "herobrine", "haunted_miner", "stalker", "lost_soul", "shade"};
		for (int i = 0; i < mobs.length; i++) {
			double a = Math.toRadians(-60 + 120.0 * i / (mobs.length - 1));
			double mx = x + 0.5 + Math.sin(a) * 7, mz = z + 0.5 - Math.cos(a) * 7 + 7;
			int my = ground(Level.OVERWORLD, (int) Math.floor(mx), (int) Math.floor(mz));
			summon(Level.OVERWORLD, "herobrine:" + mobs[i], mx, my, mz, yawTo(mx, mz, x + 0.5, z + 7.5));
		}
		int cy = ground(Level.OVERWORLD, x, z + 7);
		shotLookAt(Level.OVERWORLD, x + 0.5, cy + 2.4, z + 7.5 + 1, x + 0.5, cy + 1.2, z + 0.5, "creatures_dusk");
		kill();
	}

	/** A kultista falu éjjel, Herobrine az utcán. */
	private void village() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:plains", 2600, 0);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "village", 34);
		int gy = ground(Level.OVERWORLD, x, z);
		time(13400);
		summon(Level.OVERWORLD, "herobrine:herobrine", x + 0.5, ground(Level.OVERWORLD, x, z + 6), z + 6.5, 180);
		shotLookAt(Level.OVERWORLD, x + 26, gy + 16, z + 26, x, gy + 3, z, "village_dusk");
		time(6000);
		shotLookAt(Level.OVERWORLD, x - 24, gy + 14, z + 22, x, gy + 3, z, "village_day");
		kill();
	}

	private void watchtower() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:plains", 3800, 400);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "watchtower", 20);
		int gy = ground(Level.OVERWORLD, x, z);
		time(12300);
		shotLookAt(Level.OVERWORLD, x + 16, gy + 4, z + 14, x, gy + 13, z, "watchtower_sunset");
	}

	private void temple() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:plains", 5000, -400);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "temple", 30);
		int gy = ground(Level.OVERWORLD, x, z);
		time(1500);
		shotLookAt(Level.OVERWORLD, x + 24, gy + 12, z + 30, x, gy + 8, z, "temple_morning");
	}

	private void graveyard() {
		BlockPos at = findBiome(Level.OVERWORLD, "minecraft:plains", 6200, 400);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "graveyard", 28);
		int gy = ground(Level.OVERWORLD, x, z);
		time(13000);
		summon(Level.OVERWORLD, "herobrine:lost_soul", x + 4.5, gy + 1, z + 6.5, 200);
		shotLookAt(Level.OVERWORLD, x + 20, gy + 9, z + 22, x, gy + 2, z, "graveyard_dusk");
		kill();
	}

	/** A Fehér erdő belülről és a határán. */
	private void whiteForest() {
		BlockPos at = findBiome(Level.OVERWORLD, "herobrine:white_forest", 0, 0);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		// a határtól beljebb lépünk, a biom belsejébe
		BlockPos inner = server.computeOnServer(mc -> {
			ServerLevel level = mc.overworld();
			var key = ResourceKey.create(Registries.BIOME, Identifier.parse("herobrine:white_forest"));
			BlockPos best = null;
			int bestHits = -1;
			for (int dx = -48; dx <= 48; dx += 12) for (int dz = -48; dz <= 48; dz += 12) {
				int hits = 0;
				for (int ox = -16; ox <= 16; ox += 8) for (int oz = -16; oz <= 16; oz += 8)
					if (level.getBiome(new BlockPos(x + dx + ox, 70, z + dz + oz)).is(key)) hits++;
				if (hits > bestHits) {
					bestHits = hits;
					best = new BlockPos(x + dx, 70, z + dz);
				}
			}
			return best;
		});
		int ix = inner.getX(), iz = inner.getZ();
		load(Level.OVERWORLD, ix, iz);
		int gy = ground(Level.OVERWORLD, ix, iz);
		time(5000);
		shotLookAt(Level.OVERWORLD, ix + 20, gy + 14, iz + 20, ix, gy + 2, iz, "white_forest");
		time(13200);
		summon(Level.OVERWORLD, "herobrine:herobrine", ix + 0.5, ground(Level.OVERWORLD, ix, iz), iz + 0.5, 135);
		int cy = ground(Level.OVERWORLD, ix + 9, iz + 9);
		shotLookAt(Level.OVERWORLD, ix + 9.5, cy + 1.7, iz + 9.5, ix + 0.5, gy + 1.5, iz + 0.5, "white_forest_herobrine");
		kill();
	}

	private void nether() {
		BlockPos at = findBiome(Level.NETHER, "minecraft:soul_sand_valley", 0, 0);
		if (at == null) at = new BlockPos(0, 64, 0);
		int x = at.getX(), z = at.getZ();
		load(Level.NETHER, x, z);
		int gy = netherFloor(x, z);
		if (gy < 0) return;
		server.runCommand(in(Level.NETHER) + "positioned " + x + " " + gy + " " + z + " run herobrine build nether_altar");
		context.waitTicks(20);
		shotLookAt(Level.NETHER, x + 13, gy + 7, z + 13, x, gy + 3, z, "nether_altar");
		int tx = x + 80;
		load(Level.NETHER, tx, z);
		int ty = netherFloor(tx, z);
		if (ty < 0) return;
		server.runCommand(in(Level.NETHER) + "positioned " + tx + " " + ty + " " + z + " run herobrine build nether_tower");
		context.waitTicks(20);
		shotLookAt(Level.NETHER, tx + 22, ty + 6, z + 20, tx, ty + 14, z, "nether_tower");
	}

	private void end() {
		ResourceKey<Level> end = Level.END;
		server.runCommand(in(end) + "run kill @e[type=minecraft:ender_dragon]");
		int x = 0, z = -110;
		load(end, x, z);
		int gy = ground(end, x, z);
		if (gy <= 1) {
			x = 0;
			z = -70;
			load(end, x, z);
			gy = ground(end, x, z);
		}
		server.runCommand(in(end) + "positioned " + x + " " + gy + " " + z + " run herobrine build void_temple");
		context.waitTicks(20);
		summon(end, "herobrine:null", x + 0.5, gy, z + 12.5, 180);
		shotLookAt(end, x + 20, gy + 9, z + 26, x, gy + 7, z, "void_temple");
		kill();
	}

	/** A Sötétség: éjjellátással, néhány lakójával. */
	private void darkness() {
		ResourceKey<Level> dark = ResourceKey.create(Registries.DIMENSION, Identifier.parse("herobrine:the_darkness"));
		int x = 0, z = 0;
		load(dark, x, z);
		int gy = ground(dark, x, z);
		server.runCommand("effect give @p minecraft:night_vision 99999 0 true");
		String[] mobs = {"shadow_wolf", "night_strider", "light_hunter", "mute", "ash_wanderer"};
		for (int i = 0; i < mobs.length; i++) {
			double mx = x - 6 + i * 3 + 0.5, mz = z + 0.5 + (i % 2) * 2;
			summon(dark, "herobrine:" + mobs[i], mx, ground(dark, (int) Math.floor(mx), (int) Math.floor(mz)), mz, 0);
		}
		int cy = ground(dark, x, z + 12);
		shotLookAt(dark, x + 0.5, Math.max(cy, gy) + 3, z + 12.5, x + 0.5, gy + 1.5, z + 1, "darkness_creatures");
		shotLookAt(dark, x + 30.5, gy + 20, z + 30.5, x - 10, gy, z - 10, "darkness_landscape");
		kill();
		server.runCommand("effect clear @p minecraft:night_vision");
	}

	// ------------------------------------------------------------------ segédek

	private static String in(ResourceKey<Level> dim) {
		return "execute in " + dim.identifier() + " ";
	}

	private void time(int t) {
		server.runCommand("time set " + t);
	}

	private void kill() {
		for (String dim : new String[]{"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end", "herobrine:the_darkness"}) {
			server.runCommand("execute in " + dim + " run kill @e[type=!minecraft:player,type=!minecraft:item_frame,type=!minecraft:painting,type=!minecraft:armor_stand]");
		}
	}

	/** A legközelebbi adott biom a (cx, cz) pont körül. */
	private BlockPos findBiome(ResourceKey<Level> dim, String biome, int cx, int cz) {
		BlockPos found = server.computeOnServer(mc -> {
			ServerLevel level = mc.getLevel(dim);
			var key = ResourceKey.create(Registries.BIOME, Identifier.parse(biome));
			var pair = level.findClosestBiome3d(h -> h.is(key), new BlockPos(cx, 64, cz), 6400, 32, 64);
			return pair == null ? null : pair.getFirst();
		});
		System.out.println("[SHOWCASE] " + biome + " -> " + found);
		return found;
	}

	private void load(ResourceKey<Level> dim, int x, int z) {
		server.runCommand(in(dim) + "run forceload add " + (x - 48) + " " + (z - 48) + " " + (x + 48) + " " + (z + 48));
		server.runCommand(in(dim) + "run tp @p " + x + " " + (dim == Level.NETHER ? 100 : 200) + " " + z);
		context.waitTicks(100);
		sp.getConnection().waitForChunksRender();
	}

	/** A legfelső szilárd (nem lomb) blokk feletti szint. */
	private int ground(ResourceKey<Level> dim, int x, int z) {
		return server.computeOnServer(mc -> mc.getLevel(dim).getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
	}

	/** Nether: az első talaj alulról, ami fölött 6 blokk levegő van (a láva-tenger felett). */
	private int netherFloor(int x, int z) {
		return server.computeOnServer(mc -> {
			ServerLevel level = mc.getLevel(Level.NETHER);
			for (int y = 33; y < 110; y++) {
				BlockPos p = new BlockPos(x, y, z);
				if (!level.getBlockState(p).isSolid()) continue;
				boolean free = true;
				for (int h = 1; h <= 6; h++) if (!level.getBlockState(p.above(h)).isAir()) free = false;
				if (free) return y + 1;
			}
			return -1;
		});
	}

	/** Fák és bokrok eltávolítása egy körben, hogy semmi ne takarjon. */
	private void clearTrees(ResourceKey<Level> dim, int x, int z, int r) {
		server.runOnServer(mc -> {
			ServerLevel level = mc.getLevel(dim);
			for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
				int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x + dx, z + dz);
				int floor = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
				for (int y = floor; y <= top + 1; y++) {
					BlockPos p = new BlockPos(x + dx, y, z + dz);
					var st = level.getBlockState(p);
					if (st.is(net.minecraft.tags.BlockTags.LEAVES) || st.is(net.minecraft.tags.BlockTags.LOGS)) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
				}
				// a törzsek a talajszint alá is lenyúlhatnak a heightmap szerint
				for (int y = floor - 1; y > floor - 12; y--) {
					BlockPos p = new BlockPos(x + dx, y, z + dz);
					if (!level.getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS)) break;
					level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
				}
			}
		});
	}

	/** Épület a terepre: a helyét megtisztítjuk a fáktól, majd a középpontja talajszintjén felépítjük. */
	private void build(ResourceKey<Level> dim, int x, int z, String name, int r) {
		load(dim, x, z);
		clearTrees(dim, x, z, r);
		int gy = ground(dim, x, z);
		server.runCommand(in(dim) + "positioned " + x + " " + gy + " " + z + " run herobrine build " + name);
		context.waitTicks(40);
	}

	private void summon(ResourceKey<Level> dim, String id, double x, double y, double z, float yaw) {
		server.runCommand(in(dim) + "run summon " + id + " " + x + " " + y + " " + z
				+ " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[" + yaw + "f,0f]}");
	}

	private static float yawTo(double fx, double fz, double tx, double tz) {
		return (float) Math.toDegrees(Math.atan2(-(tx - fx), tz - fz));
	}

	private void shotLookAt(ResourceKey<Level> dim, double cx, double cy, double cz, double tx, double ty, double tz, String name) {
		float yaw = yawTo(cx, cz, tx, tz);
		double horiz = Math.sqrt((tx - cx) * (tx - cx) + (tz - cz) * (tz - cz));
		float pitch = (float) -Math.toDegrees(Math.atan2(ty - cy, horiz));
		server.runCommand(in(dim) + "run tp @p " + cx + " " + (cy - 1.62) + " " + cz + " " + yaw + " " + pitch);
		context.waitTicks(30);
		sp.getConnection().waitForChunksRender();
		context.waitTicks(10);
		context.takeScreenshot(TestScreenshotOptions.of("showcase_" + name).withSize(W, H));
	}
}
