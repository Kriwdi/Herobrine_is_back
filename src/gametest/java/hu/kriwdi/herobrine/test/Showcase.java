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

	private static final String HB = "herobrine:herobrine_boss";

	/** Herobrine egy erdő szélén áll naplementekor, és téged néz. */
	private void herobrineDusk() {
		BlockPos at = flatSite("minecraft:forest", 900, 0, 8);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		load(Level.OVERWORLD, x, z);
		clearTrees(Level.OVERWORLD, x, z + 5, 6);
		int gy = ground(Level.OVERWORLD, x, z);
		time(12700);
		summon(Level.OVERWORLD, HB, x + 0.5, gy, z + 0.5, 0);
		shotFrom(Level.OVERWORLD, x + 1.5, z + 11.5, 1.7, x + 0.5, gy + 1.5, z + 0.5, "herobrine_forest_dusk");
		time(14200);
		shotFrom(Level.OVERWORLD, x - 1.5, z + 7.5, 1.6, x + 0.5, gy + 1.7, z + 0.5, "herobrine_forest_night");
		kill();
	}

	/** A mod lényei sorban, egy mező közepén, alkonyatkor. */
	private void creatures() {
		BlockPos at = flatSite("minecraft:plains", 1400, 0, 12);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		load(Level.OVERWORLD, x, z);
		clearTrees(Level.OVERWORLD, x, z, 16);
		time(12400);
		String[] mobs = {"crawler", "cultist", "knight", "executioner", "herobrine_boss", "haunted_miner", "stalker", "lost_soul", "shade"};
		for (int i = 0; i < mobs.length; i++) {
			double a = Math.toRadians(-56 + 112.0 * i / (mobs.length - 1));
			double mx = x + 0.5 + Math.sin(a) * 6, mz = z + 0.5 - Math.cos(a) * 6 + 6;
			int my = ground(Level.OVERWORLD, (int) Math.floor(mx), (int) Math.floor(mz));
			summon(Level.OVERWORLD, "herobrine:" + mobs[i], mx, my, mz, yawTo(mx, mz, x + 0.5, z + 12.5));
		}
		int gy = ground(Level.OVERWORLD, x, z);
		shotFrom(Level.OVERWORLD, x + 0.5, z + 12.5, 2.2, x + 0.5, gy + 1.4, z + 2.5, "creatures_dusk");
		kill();
	}

	/** A kultista falu alkonyatkor és nappal, Herobrine az utcán. */
	private void village() {
		BlockPos at = flatSite("minecraft:plains", 2600, 0, 22);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "village", 34);
		int gy = ground(Level.OVERWORLD, x, z);
		time(12900);
		summon(Level.OVERWORLD, HB, x + 0.5, ground(Level.OVERWORLD, x, z + 4), z + 4.5, 135);
		shotFrom(Level.OVERWORLD, x + 24.5, z + 24.5, 14, x, gy + 3, z, "village_dusk");
		time(5500);
		shotFrom(Level.OVERWORLD, x - 22.5, z + 22.5, 12, x, gy + 3, z, "village_day");
		kill();
	}

	private void watchtower() {
		BlockPos at = flatSite("minecraft:plains", 3800, 400, 12);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "watchtower", 20);
		int gy = ground(Level.OVERWORLD, x, z);
		time(12300);
		shotFrom(Level.OVERWORLD, x + 15.5, z + 15.5, 3, x, gy + 12, z, "watchtower_sunset");
		time(18000);
		shotFrom(Level.OVERWORLD, x - 14.5, z + 16.5, 4, x, gy + 12, z, "watchtower_night");
	}

	private void temple() {
		BlockPos at = flatSite("minecraft:plains", 5000, -400, 20);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "temple", 30);
		int gy = ground(Level.OVERWORLD, x, z);
		time(1200);
		shotFrom(Level.OVERWORLD, x + 18.5, z + 26.5, 7, x, gy + 7, z, "temple_morning");
		time(13000);
		shotFrom(Level.OVERWORLD, x - 16.5, z + 24.5, 5, x, gy + 8, z, "temple_dusk");
	}

	private void graveyard() {
		BlockPos at = flatSite("minecraft:plains", 6200, 400, 16);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
		build(Level.OVERWORLD, x, z, "graveyard", 28);
		int gy = ground(Level.OVERWORLD, x, z);
		time(13100);
		summon(Level.OVERWORLD, "herobrine:lost_soul", x + 3.5, ground(Level.OVERWORLD, x + 3, z + 7) + 0.5, z + 7.5, 200);
		shotFrom(Level.OVERWORLD, x + 16.5, z + 19.5, 8, x, gy + 2, z, "graveyard_dusk");
		kill();
	}

	/** A Fehér erdő belülről, nappal és alkonyatkor Herobrine-nal. */
	private void whiteForest() {
		BlockPos at = findBiome(Level.OVERWORLD, "herobrine:white_forest", 0, 0);
		if (at == null) return;
		int x = at.getX(), z = at.getZ();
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
		shotFrom(Level.OVERWORLD, ix + 18.5, iz + 18.5, 12, ix, gy + 2, iz, "white_forest");
		time(12600);
		clearTrees(Level.OVERWORLD, ix + 4, iz + 4, 4);
		summon(Level.OVERWORLD, HB, ix + 0.5, gy, iz + 0.5, 135);
		shotFrom(Level.OVERWORLD, ix + 8.5, iz + 8.5, 1.7, ix + 0.5, gy + 1.5, iz + 0.5, "white_forest_herobrine");
		kill();
	}

	private void nether() {
		BlockPos at = findBiome(Level.NETHER, "minecraft:soul_sand_valley", 0, 0);
		if (at == null) at = new BlockPos(0, 64, 0);
		BlockPos site = netherSite(at.getX(), at.getZ());
		if (site == null) return;
		int x = site.getX(), gy = site.getY(), z = site.getZ();
		server.runCommand(in(Level.NETHER) + "positioned " + x + " " + gy + " " + z + " run herobrine build nether_altar");
		context.waitTicks(20);
		shotLookAt(Level.NETHER, x + 12.5, gy + 7, z + 12.5, x, gy + 3, z, "nether_altar");
		BlockPos t = netherSite(x + 90, z);
		if (t == null) return;
		server.runCommand(in(Level.NETHER) + "positioned " + t.getX() + " " + t.getY() + " " + t.getZ() + " run herobrine build nether_tower");
		context.waitTicks(20);
		shotLookAt(Level.NETHER, t.getX() + 22.5, t.getY() + 6, t.getZ() + 20.5, t.getX(), t.getY() + 14, t.getZ(), "nether_tower");
	}

	private void end() {
		ResourceKey<Level> end = Level.END;
		server.runCommand(in(end) + "run kill @e[type=minecraft:ender_dragon]");
		int x = 0, z = -90;
		load(end, x, z);
		int gy = ground(end, x, z);
		server.runCommand(in(end) + "positioned " + x + " " + gy + " " + z + " run herobrine build void_temple");
		context.waitTicks(20);
		summon(end, "herobrine:null", x + 0.5, ground(end, x, z + 12), z + 12.5, 180);
		shotFrom(end, x + 18.5, z + 24.5, 8, x, gy + 7, z, "void_temple");
		kill();
	}

	/** A Sötétség: kristálylámpák fényénél, néhány lakójával. */
	private void darkness() {
		ResourceKey<Level> dark = ResourceKey.create(Registries.DIMENSION, Identifier.parse("herobrine:the_darkness"));
		BlockPos at = findBiome(dark, "herobrine:ashen_plain", 0, 0);
		int x = at == null ? 0 : at.getX(), z = at == null ? 0 : at.getZ();
		load(dark, x, z);
		int gy = ground(dark, x, z);
		String[] mobs = {"shadow_wolf", "night_strider", "light_hunter", "mute", "ash_wanderer"};
		for (int i = 0; i < mobs.length; i++) {
			double mx = x - 6 + i * 3 + 0.5, mz = z + 0.5 + (i % 2) * 2;
			summon(dark, "herobrine:" + mobs[i], mx, ground(dark, (int) Math.floor(mx), (int) Math.floor(mz)), mz, 0);
		}
		for (int i = -1; i <= 1; i++) {
			int lx = x + i * 7, lz = z + 6;
			server.runCommand(in(dark) + "run setblock " + lx + " " + ground(dark, lx, lz) + " " + lz + " herobrine:crystal_lantern");
		}
		server.runCommand(in(dark) + "run setblock " + x + " " + ground(dark, x, z - 4) + " " + (z - 4) + " herobrine:crystal_lantern");
		context.waitTicks(20);
		shotFrom(dark, x + 0.5, z + 12.5, 3, x + 0.5, gy + 1.5, z + 1, "darkness_creatures");
		kill();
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

	/** Kamera a saját talaja fölött adott magasságban, a célpontra nézve. */
	private void shotFrom(ResourceKey<Level> dim, double cx, double cz, double above, double tx, double ty, double tz, String name) {
		int cg = ground(dim, (int) Math.floor(cx), (int) Math.floor(cz));
		shotLookAt(dim, cx, cg + above, cz, tx, ty, tz, name);
	}

	/** Sík, száraz terep a biomban: r sugarú körben legfeljebb 2 blokk szintkülönbség, víz nélkül. */
	private BlockPos flatSite(String biome, int cx, int cz, int r) {
		BlockPos b = findBiome(Level.OVERWORLD, biome, cx, cz);
		if (b == null) return null;
		BlockPos site = server.computeOnServer(mc -> {
			ServerLevel l = mc.overworld();
			var key = ResourceKey.create(Registries.BIOME, Identifier.parse(biome));
			for (int ring = 0; ring <= 10; ring++) {
				for (int dx = -ring; dx <= ring; dx++) for (int dz = -ring; dz <= ring; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
					int x = b.getX() + dx * 24, z = b.getZ() + dz * 24;
					if (!l.getBiome(new BlockPos(x, 70, z)).is(key)) continue;
					int h0 = surface(l, x, z);
					if (h0 < 0) continue;
					boolean ok = true;
					for (int ox = -r; ox <= r && ok; ox += Math.max(1, r / 3)) for (int oz = -r; oz <= r && ok; oz += Math.max(1, r / 3)) {
						int h = surface(l, x + ox, z + oz);
						if (h < 0 || Math.abs(h - h0) > 2) ok = false;
					}
					if (ok) return new BlockPos(x, h0, z);
				}
			}
			return b;
		});
		System.out.println("[SHOWCASE] flat " + biome + " -> " + site);
		return site;
	}

	/** Felszín (nem lomb) szintje, vagy -1, ha ott víz van. */
	private static int surface(ServerLevel l, int x, int z) {
		int h = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (!l.getFluidState(new BlockPos(x, h - 1, z)).isEmpty()) return -1;
		return h;
	}

	/** Nether: a ponthoz legközelebbi nyílt talaj (6 blokk levegő fölötte, a láva-tenger felett). */
	private BlockPos netherSite(int cx, int cz) {
		load(Level.NETHER, cx, cz);
		return server.computeOnServer(mc -> {
			ServerLevel level = mc.getLevel(Level.NETHER);
			for (int ring = 0; ring <= 6; ring++) {
				for (int dx = -ring; dx <= ring; dx++) for (int dz = -ring; dz <= ring; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
					int x = cx + dx * 6, z = cz + dz * 6;
					for (int y = 33; y < 110; y++) {
						BlockPos p = new BlockPos(x, y, z);
						if (!level.getBlockState(p).isSolid()) continue;
						boolean free = true;
						for (int h = 1; h <= 8; h++) if (!level.getBlockState(p.above(h)).isAir()) free = false;
						if (free) return p.above();
					}
				}
			}
			return null;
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
