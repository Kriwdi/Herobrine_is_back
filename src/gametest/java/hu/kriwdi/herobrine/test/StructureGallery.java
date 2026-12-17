package hu.kriwdi.herobrine.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Struktúra-galéria (HB_GALLERY=1 környezeti változóval): minden épületet egy sík területen felépít, és
 * két képet készít róla: egy közeli, ferde légifotót és egy szemmagasságú nézetet. HB_GALLERY=név1,név2 csak ezeket.
 */
final class StructureGallery {
	private static final String OW = "execute in minecraft:overworld ";
	/** név, dimenzió, talajblokk, talajszint, mód (s = felszín, u = föld alatt, w = víz alatt), méret (kamera-távolság). */
	private static final String[][] ALL = {
			{"shrine", "overworld", "grass_block", "100", "s", "20", "8"},
			{"cross", "overworld", "grass_block", "100", "s", "16", "8"},
			{"watchtower", "overworld", "grass_block", "100", "s", "24", "26"},
			{"village", "overworld", "grass_block", "100", "s", "34", "12"},
			{"graveyard", "overworld", "grass_block", "100", "s", "30", "12"},
			{"obelisk", "overworld", "grass_block", "100", "s", "24", "24"},
			{"temple", "overworld", "grass_block", "100", "s", "30", "20"},
			{"camp", "overworld", "grass_block", "100", "s", "18", "6"},
			{"well", "overworld", "grass_block", "100", "s", "16", "8"},
			{"twisted_village", "overworld", "grass_block", "100", "s", "34", "10"},
			{"white_forest", "overworld", "grass_block", "100", "s", "26", "12"},
			{"sunken_shrine", "overworld", "stone", "100", "w", "24", "12"},
			{"chamber", "overworld", "stone", "60", "u", "22", "10"},
			{"haunted_mine", "overworld", "stone", "60", "u", "26", "8"},
			{"labyrinth", "overworld", "stone", "60", "u", "30", "6"},
			{"nether_altar", "the_nether", "netherrack", "60", "s", "20", "10"},
			{"nether_tower", "the_nether", "netherrack", "60", "s", "28", "30"},
			{"sacrifice_circle", "the_nether", "netherrack", "60", "s", "22", "8"},
			{"soul_prison", "the_nether", "netherrack", "60", "s", "26", "16"},
			{"skull", "the_nether", "netherrack", "60", "s", "26", "20"},
			{"null_monolith", "the_end", "end_stone", "60", "s", "22", "24"},
			{"broken_chunk", "the_end", "end_stone", "60", "s", "22", "16"},
			{"void_temple", "the_end", "end_stone", "60", "s", "26", "18"},
			{"ancient_gate", "the_end", "end_stone", "60", "s", "24", "14"},
	};

	static void run(ClientGameTestContext context, String filter) {
		if (filter.startsWith("showcase")) {
			Showcase.run(context, filter);
			return;
		}
		if (filter.equals("palette")) {
			palette(context);
			return;
		}
		java.util.List<String> biomes = new java.util.ArrayList<>();
		for (String name : filter.split(",")) if (name.startsWith("biome:")) biomes.add(name.substring(6));
		if (!biomes.isEmpty()) {
			// Biom-nézetekhez valódi (nem sík) világ kell, rögzített maggal
			try (TestSingleplayerContext sp = context.worldBuilder().setUseConsistentSettings(false)
					.adjustSettings(ui -> ui.setSeed("herobrine")).create()) {
				sp.getConnection().waitForChunksRender();
				var server = sp.getServer();
				server.runCommand("gamemode spectator @a");
				server.runCommand("herobrine level @p set 0");
				context.getInput().pressKey(options -> options.keyToggleGui);
				for (String b : biomes) biome(context, sp, server, b);
				context.getInput().pressKey(options -> options.keyToggleGui);
			}
			if (biomes.size() == filter.split(",").length) return;
		}
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			var server = singleplayer.getServer();
			server.runCommand("gamemode spectator @a");
			server.runCommand("herobrine level @p set 0");
			context.getInput().pressKey(options -> options.keyToggleGui);
			java.util.Set<String> only = filter.equals("1") ? null : java.util.Set.of(filter.split(","));
			int index = 0;
			for (String[] s : ALL) {
				index++;
				if (only != null && !only.contains(s[0])) continue;
				String in = "execute in minecraft:" + s[1] + " ";
				int bx = 20000 + index * 160, y = Integer.parseInt(s[3]), size = Integer.parseInt(s[5]);
				boolean under = s[4].equals("u"), water = s[4].equals("w");
				server.runCommand(in + "run tp @p " + bx + " " + (y + 30) + " " + size + " 180 40");
				context.waitTicks(10);
				singleplayer.getConnection().waitForChunksRender();
				server.runCommand(in + "run forceload add " + (bx - 32) + " -32 " + (bx + 32) + " 32");
				int top = under ? y + 24 : y;
				fill(server, in, bx - 30, y - 12, -30, bx + 30, top, 30, s[2]);
				fill(server, in, bx - 30, top + 1, -30, bx + 30, top + 60, 30, "air");
				if (!under && s[2].equals("grass_block")) fill(server, in, bx - 30, y - 12, -30, bx + 30, y - 1, 30, "dirt");
				if (water) fill(server, in, bx - 30, y + 1, -30, bx + 30, y + 22, 30, "water");
				server.runCommand(in + "positioned " + bx + " " + (under ? y : y + 1) + " 0 run herobrine build " + s[0]);
				if (under) {
					// Kivágás: a déli felét és a tetejét eltávolítjuk, hogy belelássunk (csak a sima kő tűnik el).
					fill(server, in, bx - 30, y - 12, 1, bx + 30, top + 2, 30, "air");
				}
				server.runCommand("time set noon");
				server.runCommand("weather clear");
				if (water || under || !s[1].equals("overworld")) server.runCommand("effect give @p minecraft:night_vision 99999 0 true");
				else server.runCommand("effect clear @p minecraft:night_vision");
				context.waitTicks(40);
				int h = Integer.parseInt(s[6]);
				double r = Math.max(size, h) * 0.95;
				double camY = y + h * 0.5 + r * 0.42;
				float pitch = (float) Math.toDegrees(Math.atan2(camY - (y + h * 0.4), r));
				if (water) { camY = y + 10; pitch = 18; r = size * 0.8; }
				double dd = r / Math.sqrt(2);
				shot(context, singleplayer, server, in, bx + dd, camY, dd, 135, pitch, s[0] + "_a");
				shot(context, singleplayer, server, in, bx - dd, camY, -dd, -45, pitch, s[0] + "_b");
				double er = Math.max(size * 0.75, h * 0.9);
				float epitch = (float) Math.toDegrees(Math.atan2(-(h * 0.35 - 2), er));
				shot(context, singleplayer, server, in, bx, y + (water ? 6 : 3), er, 180, water ? 5 : epitch, s[0] + "_c");
				server.runCommand(in + "run forceload remove " + (bx - 32) + " -32 " + (bx + 32) + " 32");
			}
		}
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext sp, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server,
			String in, double x, double y, double z, float yaw, float pitch, String name) {
		server.runCommand(in + "run tp @p " + x + " " + y + " " + z + " " + yaw + " " + pitch);
		context.waitTicks(15);
		sp.getConnection().waitForChunksRender();
		context.takeScreenshot("gallery_" + name);
	}

	private static void fill(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String in,
			int x1, int y1, int z1, int x2, int y2, int z2, String block) {
		// A fill legfeljebb 32768 blokkot enged: vízszintes szeletekben töltünk.
		for (int y = y1; y <= y2; y += 8) {
			int yy = Math.min(y2, y + 7);
			server.runCommand(in + "run fill " + x1 + " " + y + " " + z1 + " " + x2 + " " + yy + " " + z2 + " minecraft:" + block);
		}
	}

	/** Biom-nézet: megkeresi a legközelebbi pontot a megadott biomból (ez jellemzően a határán van), és fentről lefotózza. */
	private static void biome(ClientGameTestContext context, TestSingleplayerContext sp,
			net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String id) {
		net.minecraft.core.BlockPos found = server.computeOnServer(mc -> {
			var level = mc.overworld();
			var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, hu.kriwdi.herobrine.HerobrineMod.id(id));
			var pair = level.findClosestBiome3d(h -> h.is(key), new net.minecraft.core.BlockPos(0, 80, 0), 6400, 32, 64);
			return pair == null ? null : pair.getFirst();
		});
		if (found == null) return;
		int x = found.getX(), z = found.getZ();
		server.runCommand("time set noon");
		server.runCommand("weather clear");
		server.runCommand("effect clear @p minecraft:night_vision");
		server.runCommand("forceload add " + (x - 100) + " " + (z - 100) + " " + (x + 100) + " " + (z + 100));
		server.runCommand("tp @p " + x + " 200 " + z);
		context.waitTicks(200);
		sp.getConnection().waitForChunksRender();
		int y = server.computeOnServer(mc -> mc.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z));
		System.out.println("[GALLERY] biome " + id + " at " + x + " " + y + " " + z);
		// Felülnézeti térkép (a legfelső blokk térképszíne) + a biom határa, a kliens renderelésétől függetlenül
		server.runOnServer(mc -> {
			var level = mc.overworld();
			var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, hu.kriwdi.herobrine.HerobrineMod.id(id));
			int R = 96, S = 4;
			var img = new java.awt.image.BufferedImage((2 * R) * S, (2 * R) * S, java.awt.image.BufferedImage.TYPE_INT_RGB);
			for (int dx = -R; dx < R; dx++) {
				for (int dz = -R; dz < R; dz++) {
					int bx = x + dx, bz = z + dz;
					int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bx, bz);
					var pos = new net.minecraft.core.BlockPos(bx, top - 1, bz);
					var state = level.getBlockState(pos);
					int rgb = state.getMapColor(level, pos).calculateARGBColor(net.minecraft.world.level.material.MapColor.Brightness.NORMAL);
					int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
					boolean in = level.getBiome(pos).is(key);
					boolean edge = in != level.getBiome(pos.east()).is(key) || in != level.getBiome(pos.south()).is(key);
					int col = (r << 16) | (g << 8) | b;
					for (int i = 0; i < S; i++) for (int j = 0; j < S; j++) img.setRGB((dx + R) * S + i, (dz + R) * S + j, col);
					if (edge) img.setRGB((dx + R) * S + S / 2, (dz + R) * S + S / 2, 0xFF0000); // a biom határa: piros pont
				}
			}
			java.util.Map<String, Integer> hist = new java.util.TreeMap<>();
			for (int dx = -R; dx < R; dx += 2) for (int dz = -R; dz < R; dz += 2) {
				int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x + dx, z + dz);
				hist.merge(level.getBlockState(new net.minecraft.core.BlockPos(x + dx, top - 1, z + dz)).getBlock().toString(), 1, Integer::sum);
			}
			System.out.println("[GALLERY] top blocks " + hist);
			try {
				var dir = mc.getServerDirectory().resolve("screenshots");
				java.nio.file.Files.createDirectories(dir);
				javax.imageio.ImageIO.write(img, "png", dir.resolve("map_" + id + ".png").toFile());
			} catch (java.io.IOException e) {
				throw new RuntimeException(e);
			}
		});
		String n = id + "_biome";
		shot(context, sp, server, OW, x, y + 26, z, 0, 90, n + "_top");
		for (int i = 0; i < 4; i++) {
			float yaw = i * 90;
			double rad = Math.toRadians(yaw);
			double cx = x + Math.sin(rad) * 18, cz = z - Math.cos(rad) * 18;
			shot(context, sp, server, OW, cx, y + 10, cz, yaw, 28, n + "_" + i);
		}
	}

	/** Blokkpaletta: a mod összes (teli) blokkja egy falon, nappal, két szögből. */
	private static void palette(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getConnection().waitForChunksRender();
			var server = sp.getServer();
			server.runCommand("gamemode spectator @a");
			server.runCommand("herobrine level @p set 0");
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			context.getInput().pressKey(options -> options.keyToggleGui);
			java.util.List<String> ids = server.computeOnServer(mc -> {
				java.util.List<String> out = new java.util.ArrayList<>();
				for (var e : net.minecraft.core.registries.BuiltInRegistries.BLOCK.entrySet()) {
					var id = e.getKey().identifier();
					if (!id.getNamespace().equals("herobrine")) continue;
					var st = e.getValue().defaultBlockState();
					if (!st.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO)) continue;
					if (e.getValue() instanceof net.minecraft.world.level.block.EntityBlock) continue;
					out.add(id.toString());
				}
				java.util.Collections.sort(out);
				return out;
			});
			int perRow = 12;
			int x0 = 30000, y0 = 100;
			server.runCommand("forceload add " + (x0 - 16) + " -16 " + (x0 + 48) + " 16");
			fill(server, OW, x0 - 4, y0 - 2, -6, x0 + perRow * 2 + 4, y0 - 1, 6, "smooth_stone");
			fill(server, OW, x0 - 4, y0, -6, x0 + perRow * 2 + 4, y0 + 30, 6, "air");
			for (int i = 0; i < ids.size(); i++) {
				int col = i % perRow, row = i / perRow;
				server.runCommand(OW + "run setblock " + (x0 + col * 2) + " " + (y0 + row * 2) + " 0 " + ids.get(i));
			}
			int rows = (ids.size() + perRow - 1) / perRow;
			double cx = x0 + perRow - 1, cy = y0 + rows - 0.5;
			context.waitTicks(20);
			shot(context, sp, server, OW, cx, cy, 15, 180, 0, "palette_front");
			shot(context, sp, server, OW, cx - 10, cy + 6, 11, 140, 22, "palette_angle");
		}
	}

	private StructureGallery() {
	}
}
