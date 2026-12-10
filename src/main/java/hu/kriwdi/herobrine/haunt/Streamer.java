package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Streamer mód: időnként szavazás indul a nyilvános chatben a következő jelenségről (a streamer a nézői kérésére
 * kattint vagy beírja a számot), az ijesztések gyakoribbak, és a valódi játékosnevek álnév mögé kerülnek
 * (hamis chat, táblák, feliratok).
 */
public final class Streamer {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Streamer::reset);
	}

	private static final int VOTE_SECONDS = 45;

	private static UUID target;
	private static List<Phenomena.Type> options = List.of();
	private static final Map<UUID, Integer> VOTES = new HashMap<>();
	private static long voteEnds = -1;
	private static long nextVote = -1;

	public static boolean on() {
		return HerobrineConfig.get().streamerMode;
	}

	/** Megjelenítendő név: streamer módban álnév (a UUID-ból képezve, így egy játékosnak mindig ugyanaz). */
	public static String name(ServerPlayer player) {
		if (!on()) return player.getScoreboardName();
		return "Player" + (100 + Math.floorMod(player.getUUID().hashCode(), 900));
	}

	public static void init() {
		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
			String text = message.signedContent().trim();
			if (text.length() == 1 && Character.isDigit(text.charAt(0))) vote(sender, text.charAt(0) - '0');
		});
	}

	/** Szavazat (chatből vagy a /herobrine_vote paranccsal). Igaz, ha érvényes volt. */
	public static boolean vote(ServerPlayer player, int choice) {
		if (voteEnds < 0 || choice < 1 || choice > options.size()) return false;
		VOTES.put(player.getUUID(), choice);
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (!on()) {
			if (voteEnds >= 0) reset();
			return;
		}
		long now = server.getTickCount();
		if (voteEnds >= 0) {
			if (now >= voteEnds) finish(server);
			return;
		}
		if (nextVote < 0) nextVote = now + 20L * 60 * 2;
		if (now < nextVote) return;
		nextVote = now + 20L * 60 * Math.max(2, HerobrineConfig.get().streamerVoteMinutes);
		start(server);
	}

	private static void start(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		List<ServerPlayer> eligible = new ArrayList<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			if (!player.isSpectator() && !player.isCreative() && !haunt.optOut && haunt.phase().atLeast(Phase.WATCHING)) eligible.add(player);
		}
		if (eligible.isEmpty()) return;
		RandomSource random = server.overworld().getRandom();
		ServerPlayer player = eligible.get(random.nextInt(eligible.size()));
		if (!(player.level() instanceof ServerLevel level)) return;
		List<Phenomena.Type> pool = Phenomena.pool(level, player, data.player(player.getUUID()).phase());
		List<Phenomena.Type> picked = new ArrayList<>();
		for (int i = 0; i < 20 && picked.size() < 3 && !pool.isEmpty(); i++) {
			Phenomena.Type type = pool.get(random.nextInt(pool.size()));
			if (!picked.contains(type)) picked.add(type);
		}
		if (picked.size() < 2) return;
		target = player.getUUID();
		options = picked;
		VOTES.clear();
		voteEnds = server.getTickCount() + 20L * VOTE_SECONDS;
		MutableComponent message = Component.translatable("streamer.herobrine.vote", name(player), VOTE_SECONDS)
				.withStyle(ChatFormatting.DARK_RED);
		for (int i = 0; i < picked.size(); i++) {
			int n = i + 1;
			message.append(Component.literal("\n [" + n + "] ").withStyle(ChatFormatting.GRAY))
					.append(Component.translatable("streamer.herobrine.type." + picked.get(i).name().toLowerCase())
							.withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)
									.withClickEvent(new ClickEvent.RunCommand("herobrine_vote " + n))));
		}
		Whispers.broadcast(server, message);
	}

	private static void finish(MinecraftServer server) {
		int[] counts = new int[options.size()];
		for (int choice : VOTES.values()) counts[choice - 1]++;
		RandomSource random = server.overworld().getRandom();
		int best = random.nextInt(options.size());
		for (int i = 0; i < counts.length; i++) {
			if (counts[i] > counts[best]) best = i;
		}
		Phenomena.Type type = options.get(best);
		ServerPlayer player = target == null ? null : server.getPlayerList().getPlayer(target);
		int total = VOTES.size();
		reset();
		if (player == null || !(player.level() instanceof ServerLevel level)) return;
		Whispers.broadcast(server, Component.translatable("streamer.herobrine.result",
				Component.translatable("streamer.herobrine.type." + type.name().toLowerCase()), total).withStyle(ChatFormatting.DARK_RED));
		Phase phase = HauntData.get(server).player(player.getUUID()).phase();
		// Kis késleltetés, hogy a chat elolvasható legyen; a feszültség-görbe is tud róla.
		Scheduler.later(60 + random.nextInt(100), () -> {
			if (player.isRemoved()) return;
			if (Phenomena.run(level, player, type, level.getRandom())) {
				Tension.record(player, "p:" + type.name(), type.weight(), phase);
			}
		});
	}

	public static void reset() {
		target = null;
		options = List.of();
		VOTES.clear();
		voteEnds = -1;
		nextVote = -1;
	}

	private Streamer() {
	}
}
