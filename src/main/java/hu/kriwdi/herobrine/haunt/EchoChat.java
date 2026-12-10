package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * Visszhang a chatben: amit írtál, pár másodperc múlva újra megjelenik a neveddel, de egy szó más benne.
 * Mischief fázistól, ritkán, a feszültség-görbe szerint.
 */
public final class EchoChat {
	private static final int WORDS = 12;

	public static void init() {
		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> onChat(sender, message.signedContent()));
	}

	private static void onChat(ServerPlayer sender, String text) {
		if (!HerobrineConfig.get().naturalHaunting || text == null || text.isBlank() || text.startsWith("/")) return;
		var server = sender.level().getServer();
		PlayerHaunt haunt = HauntData.get(server).player(sender.getUUID());
		if (haunt.appeased || haunt.optOut || !haunt.phase().atLeast(Phase.MISCHIEF)) return;
		RandomSource random = sender.getRandom();
		if (random.nextInt(12) != 0) return;
		if (!Tension.ready(sender) || !Tension.allows(sender, "p:ECHO_CHAT", Tension.Weight.MEDIUM)) return;
		String[] words = text.trim().split("\\s+");
		if (words.length < 2) return;
		int index = random.nextInt(words.length);
		words[index] = ServerLang.get(sender, "echo.herobrine.word." + random.nextInt(WORDS));
		String echoed = String.join(" ", words);
		String name = sender.getScoreboardName();
		Tension.record(sender, "p:ECHO_CHAT", Tension.Weight.MEDIUM, haunt.phase());
		Scheduler.later(60 + random.nextInt(80), () ->
				Whispers.broadcast(server, Component.literal("<" + name + "> " + echoed)));
	}

	private EchoChat() {
	}
}
