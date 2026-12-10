package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Az ég és a térkép hazudik:
 * - rossz napfelkelte: hajnalban egy fél percig nyugaton kel a Nap (csak annak a játékosnak, akit kísért);
 * - fehér pont a térképeden, ami lassan a te jelölőd felé mászik, aztán eltűnik.
 */
public final class SkyTricks {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(SkyTricks::reset);
	}

	private static final Map<UUID, Long> WRONG_SUN = new HashMap<>();

	// ---------------- Rossz napfelkelte ----------------

	/** Hajnal van-e (a Nap épp kel). */
	public static boolean isDawn(ServerLevel level) {
		long time = Compat.dayTime(level) % 24000L;
		return time >= 22800L || time < 600L;
	}

	public static boolean wrongSunrise(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!isDawn(level) || !level.dimensionType().hasSkyLight() || WRONG_SUN.containsKey(player.getUUID())) return false;
		if (!level.canSeeSky(player.blockPosition().above())) return false;
		WRONG_SUN.put(player.getUUID(), level.getServer().getTickCount() + 20L * (30 + random.nextInt(16)));
		WorldUtil.playTo(player, ModSounds.DRONE, 0.4F, 0.6F);
		return true;
	}

	/** HUD-flag: épp fordítva kel-e a Nap ennek a játékosnak. */
	public static boolean wrongSun(ServerPlayer player) {
		Long until = WRONG_SUN.get(player.getUUID());
		if (until == null) return false;
		if (until < player.level().getServer().getTickCount()) {
			WRONG_SUN.remove(player.getUUID());
			return false;
		}
		return true;
	}

	// ---------------- Fehér pont a térképen ----------------

	public static boolean mapDot(ServerLevel level, ServerPlayer player, RandomSource random) {
		InteractionHand hand = mapHand(player);
		if (hand == null) return false;
		ItemStack stack = player.getItemInHand(hand);
		var id = stack.get(DataComponents.MAP_ID);
		MapItemSavedData data = MapItem.getSavedData(stack, level);
		if (id == null || data == null) return false;
		int span = 128 << data.scale;
		// A pont valahonnan a térkép széléről indul, a te jelölőd felé.
		double angle = random.nextDouble() * Math.PI * 2;
		double startX = player.getX() + Math.cos(angle) * span * 0.45;
		double startZ = player.getZ() + Math.sin(angle) * span * 0.45;
		int steps = 30;
		for (int i = 0; i <= steps; i++) {
			final float t = i / (float) steps;
			final boolean last = i == steps;
			Scheduler.later(i * 20, () -> {
				if (player.isRemoved() || player.level() != level) return;
				double x = Mth.lerp(t * 0.85, startX, player.getX());
				double z = Mth.lerp(t * 0.85, startZ, player.getZ());
				send(player, id, data, last ? null : new double[]{x, z});
			});
		}
		return true;
	}

	private static InteractionHand mapHand(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (player.getItemInHand(hand).has(DataComponents.MAP_ID)) return hand;
		}
		return null;
	}

	/** A térkép saját jelölői + (ha van) a fehér pont, csak ennek a játékosnak. */
	private static void send(ServerPlayer player, net.minecraft.world.level.saveddata.maps.MapId id, MapItemSavedData data, double[] dot) {
		List<MapDecoration> list = new ArrayList<>();
		for (MapDecoration decoration : data.getDecorations()) list.add(decoration);
		if (dot != null) {
			float scale = 1 << data.scale;
			int mx = (int) ((dot[0] - data.centerX) / scale * 2F);
			int mz = (int) ((dot[1] - data.centerZ) / scale * 2F);
			if (mx >= -128 && mx <= 127 && mz >= -128 && mz <= 127) {
				list.add(new MapDecoration(MapDecorationTypes.PLAYER_OFF_MAP, (byte) mx, (byte) mz, (byte) 0, Optional.empty()));
			}
		}
		player.connection.send(new ClientboundMapItemDataPacket(id, data.scale, data.locked, Optional.of(list), Optional.empty()));
	}

	public static void tick(MinecraftServer server) {
		if (WRONG_SUN.isEmpty()) return;
		long now = server.getTickCount();
		WRONG_SUN.values().removeIf(until -> until < now - 200);
	}

	public static void reset() {
		WRONG_SUN.clear();
	}

	private SkyTricks() {
	}
}
