package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * "Ott van, ahol nem lehetne": hamis név a tablistán, hamis chatüzenetek (tőle vagy egy barátod nevében),
 * a saját lépteid visszhangja mögötted, és ismerős hangok olyan helyről, ahol nincs semmi.
 */
public final class Whispers {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Whispers::reset);
	}

	/** Herobrine tablista-azonosítója (állandó, hogy a kliens mindig ugyanazt a bejegyzést kapja). */
	private static final UUID GHOST_ID = UUID.fromString("f84c6a79-0a4e-45e0-879b-cd49ebd4c4e2");
	/** Herobrine sorai (chat.<X>.herobrine.N) és a "barát" nevében írt sorok (chat.<X>.friend.N). */
	private static final int HEROBRINE_LINES = 8;
	private static final int FRIEND_LINES = 6;

	private static final int DEATH_LINES = 6;
	private static final int ACCUSE_LINES = 6;

	private static final Map<UUID, Long> GHOST_UNTIL = new HashMap<>();
	/** Saját név másodszor a tablistán: játékos -> (hamis azonosító, lejárat). */
	private static final Map<UUID, Long> TWIN_UNTIL = new HashMap<>();
	private static final Map<UUID, Long> PUBLIC_COOLDOWN = new HashMap<>();

	// ---------------- Tablista ----------------

	/** Fél percig ott a neve a tablistán. Ha megnyomod a TAB-ot… */
	public static boolean tabGhost(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (GHOST_UNTIL.containsKey(player.getUUID())) return false;
		Compat.fakeTab(player, GHOST_ID, "Herobrine", true);
		long until = level.getServer().getTickCount() + 20L * (25 + random.nextInt(35));
		GHOST_UNTIL.put(player.getUUID(), until);
		return true;
	}

	/** A saját neved kétszer szerepel a tablistán. Ki a másik? */
	public static boolean tabTwin(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (TWIN_UNTIL.containsKey(player.getUUID())) return false;
		Compat.fakeTab(player, twinId(player), player.getScoreboardName(), true);
		TWIN_UNTIL.put(player.getUUID(), level.getServer().getTickCount() + 20L * (20 + random.nextInt(21)));
		return true;
	}

	private static UUID twinId(ServerPlayer player) {
		UUID id = player.getUUID();
		return new UUID(id.getMostSignificantBits() ^ 0x5EB0B1E5L, ~id.getLeastSignificantBits());
	}

	public static void tick(MinecraftServer server) {
		if (!TWIN_UNTIL.isEmpty()) {
			long now = server.getTickCount();
			var it = TWIN_UNTIL.entrySet().iterator();
			while (it.hasNext()) {
				var entry = it.next();
				if (entry.getValue() > now) continue;
				ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
				if (player != null) Compat.fakeTab(player, twinId(player), player.getScoreboardName(), false);
				it.remove();
			}
		}
		if (GHOST_UNTIL.isEmpty()) return;
		long now = server.getTickCount();
		var it = GHOST_UNTIL.entrySet().iterator();
		while (it.hasNext()) {
			var entry = it.next();
			if (entry.getValue() > now) continue;
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player != null) Compat.fakeTab(player, GHOST_ID, "Herobrine", false);
			it.remove();
		}
	}

	// ---------------- Chat ----------------

	/**
	 * Hamis chatüzenet a NYILVÁNOS chatben: mindenki látja, így egyértelmű, hogy nem egy valódi játékos írta.
	 * Többjátékos módban néha egy valódi társ nevében (aki persze semmit nem írt), egyébként Herobrine maga ír.
	 */
	public static boolean fakeChat(ServerLevel level, ServerPlayer player, RandomSource random) {
		List<ServerPlayer> others = new ArrayList<>();
		for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
			if (other != player && !other.isSpectator()) others.add(other);
		}
		Component message;
		if (!others.isEmpty() && random.nextFloat() < 0.4F) {
			ServerPlayer friend = others.get(random.nextInt(others.size()));
			Component line = Component.translatable("chat.herobrine.friend." + random.nextInt(FRIEND_LINES));
			message = Component.literal("<" + friend.getScoreboardName() + "> ").append(line);
		} else {
			message = Component.literal("<Herobrine> ").append(
					Component.translatable("chat.herobrine.herobrine." + random.nextInt(HEROBRINE_LINES)));
		}
		broadcast(level.getServer(), message);
		return true;
	}

	/** A nyilvános tréfák (halálüzenet, vád) ritkák: szerverenként legfeljebb 20 percenként egy. */
	private static boolean publicReady(MinecraftServer server) {
		UUID key = new UUID(0, 0);
		long now = server.getTickCount();
		Long last = PUBLIC_COOLDOWN.get(key);
		if (last != null && now - last < 20L * 60 * 20) return false;
		PUBLIC_COOLDOWN.put(key, now);
		return true;
	}

	/** Hamis halálüzenet a nyilvános chatben: a te neveddel, vagy egy társadéval. Közben mindenki él. */
	public static boolean fakeDeath(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!publicReady(level.getServer())) return false;
		List<ServerPlayer> others = new ArrayList<>();
		for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
			if (other != player && !other.isSpectator()) others.add(other);
		}
		ServerPlayer victim = !others.isEmpty() && random.nextFloat() < 0.35F ? others.get(random.nextInt(others.size())) : player;
		Component message = Component.translatable("death.herobrine.fake." + random.nextInt(DEATH_LINES), victim.getScoreboardName())
				.withStyle(ChatFormatting.WHITE);
		broadcast(level.getServer(), message);
		return true;
	}

	/** Herobrine nyilvánosan megvádol valakit (többjátékos módban): "Ő hagyta nyitva az ajtót." */
	public static boolean accuse(ServerLevel level, ServerPlayer player, RandomSource random) {
		List<ServerPlayer> others = new ArrayList<>();
		for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
			if (other != player && !other.isSpectator()) others.add(other);
		}
		if (others.isEmpty() || !publicReady(level.getServer())) return false;
		ServerPlayer accused = random.nextBoolean() ? player : others.get(random.nextInt(others.size()));
		Component message = Component.literal("<Herobrine> ").append(
				Component.translatable("chat.herobrine.accuse." + random.nextInt(ACCUSE_LINES), accused.getScoreboardName()));
		broadcast(level.getServer(), message);
		return true;
	}

	/** Mindenkinek a chatbe (rendszerüzenetként, így nem írható alá és nem jelenthető valódi játékosként). */
	public static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().broadcastSystemMessage(message, false);
	}

	// ---------------- Hangok ----------------

	/** A saját lépteid visszhangja, pár blokkal mögötted, kicsit késve. Csak ha mozogsz. */
	public static boolean echoSteps(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!player.onGround() || player.isShiftKeyDown()) return false;
		int steps = 5 + random.nextInt(5);
		for (int i = 0; i < steps; i++) {
			final boolean last = i == steps - 1;
			Scheduler.later(8 + i * 8, () -> {
				if (player.isRemoved()) return;
				Vec3 move = player.getDeltaMovement();
				boolean moving = move.x * move.x + move.z * move.z > 0.002;
				// Ha megállsz, a léptek is megállnak… egy kicsit később.
				if (!moving && !last) return;
				BlockPos below = player.blockPosition().below();
				BlockState ground = level.getBlockState(below);
				SoundEvent step = ground.isAir() ? SoundEvents.STONE_STEP : ground.getSoundType().getStepSound();
				WorldUtil.playBehind(player, step, 3.5 + random.nextDouble(), 0.35F, 0.95F + random.nextFloat() * 0.1F);
			});
		}
		return true;
	}

	/**
	 * A saját lépteid, visszafelé lejátszva: felerősödő, hirtelen elvágott ropogás, a te ritmusodban,
	 * egyre közelebbről. Ha megállsz, még egyet lép… pont mögötted.
	 */
	public static boolean reverseSteps(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!player.onGround()) return false;
		int steps = 6 + random.nextInt(4);
		for (int i = 0; i < steps; i++) {
			final int index = i;
			Scheduler.later(10 + i * 9, () -> {
				if (player.isRemoved()) return;
				double dist = 7.0 - 5.0 * index / (double) steps;
				WorldUtil.playBehind(player, hu.kriwdi.herobrine.ModSounds.REVERSE_STEP, dist,
						0.25F + 0.4F * index / steps, 0.85F + random.nextFloat() * 0.1F);
			});
		}
		return true;
	}

	/** Ismerős, hétköznapi hang onnan, ahol nincs semmi: ajtó, láda, bányászás, evés. */
	public static boolean mimic(ServerLevel level, ServerPlayer player, RandomSource random) {
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = 6 + random.nextDouble() * 6;
		double x = player.getX() + Math.cos(angle) * dist;
		double y = player.getY() + 1;
		double z = player.getZ() + Math.sin(angle) * dist;
		switch (random.nextInt(4)) {
			case 0 -> { // ajtó nyílik… és csukódik
				WorldUtil.playTo(player, SoundEvents.WOODEN_DOOR_OPEN, x, y, z, 0.8F, 0.9F);
				Scheduler.later(30 + random.nextInt(30), () -> WorldUtil.playTo(player, SoundEvents.WOODEN_DOOR_CLOSE, x, y, z, 0.8F, 0.9F));
			}
			case 1 -> { // valaki a ládádban turkál
				WorldUtil.playTo(player, SoundEvents.CHEST_OPEN, x, y, z, 0.7F, 0.9F);
				for (int i = 1; i <= 3; i++) {
					Scheduler.later(10 * i, () -> WorldUtil.playTo(player, SoundEvents.ITEM_PICKUP, x, y, z, 0.3F, 0.7F));
				}
				Scheduler.later(45, () -> WorldUtil.playTo(player, SoundEvents.CHEST_CLOSE, x, y, z, 0.7F, 0.9F));
			}
			case 2 -> { // bányászik a falban
				boolean deep = player.getY() < 0;
				SoundEvent hit = deep ? SoundEvents.DEEPSLATE_HIT : SoundEvents.STONE_HIT;
				SoundEvent brk = deep ? SoundEvents.DEEPSLATE_BREAK : SoundEvents.STONE_BREAK;
				int hits = 6 + random.nextInt(4);
				for (int i = 0; i < hits; i++) {
					Scheduler.later(i * 5, () -> WorldUtil.playTo(player, hit, x, y, z, 0.5F, 0.6F));
				}
				Scheduler.later(hits * 5 + 2, () -> WorldUtil.playTo(player, brk, x, y, z, 0.7F, 0.8F));
			}
			default -> { // valaki eszik a sötétben
				for (int i = 0; i < 5; i++) {
					Scheduler.later(i * 4, () -> WorldUtil.playTo(player, SoundEvents.FOX_EAT, x, y, z, 0.5F, 0.6F));
				}
				Scheduler.later(30, () -> WorldUtil.playTo(player, SoundEvents.PLAYER_BURP, x, y, z, 0.4F, 0.6F));
			}
		}
		return true;
	}

	public static void reset() {
		GHOST_UNTIL.clear();
		TWIN_UNTIL.clear();
		PUBLIC_COOLDOWN.clear();
	}

	private Whispers() {
	}
}
