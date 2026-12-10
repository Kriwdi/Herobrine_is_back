package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Játékos-specifikus krónika: a fontos pillanatok a világ napjával együtt kerülnek a Journalba
 * ("A 12. napon láttad először..."). Az "első" események csak egyszer íródnak be.
 */
public final class Chronicle {
	private static final int MAX = 60;

	private Chronicle() {
	}

	/** Bejegyzés; ha once, csak akkor, ha ez a kulcs még nem szerepel. */
	public static void note(ServerPlayer player, String key, String arg, boolean once) {
		HauntData data = HauntData.get(player.level().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (once) {
			for (String e : haunt.chronicle) {
				String[] p = e.split("\\|", 3);
				if (p.length >= 2 && p[1].equals(key)) return;
			}
		}
		long day = Compat.dayTime(player.level().getServer().overworld()) / 24000L + 1;
		haunt.chronicle.add(day + "|" + key + "|" + (arg == null ? "" : arg.replace("|", "").replace(";", "")));
		while (haunt.chronicle.size() > MAX) haunt.chronicle.remove(1);
		data.setDirty();
	}

	public static void first(ServerPlayer player, String key) {
		note(player, key, null, true);
	}

	/** A krónika oldalai (oldalanként legfeljebb 5 bejegyzés). */
	public static List<Component> pages(PlayerHaunt haunt) {
		List<Component> pages = new ArrayList<>();
		if (haunt.chronicle.isEmpty()) return pages;
		MutableComponent page = Component.translatable("journal.herobrine.chronicle").withStyle(ChatFormatting.BOLD).append("\n\n");
		int count = 0;
		for (String e : haunt.chronicle) {
			String[] p = e.split("\\|", 3);
			if (p.length < 2) continue;
			Component arg = p.length > 2 && !p[2].isEmpty()
					? (p[2].contains(".") ? Component.translatable(p[2]) : Component.literal(p[2])) : Component.empty();
			page.append(Component.translatable("chronicle.herobrine.day", p[0]).withStyle(ChatFormatting.DARK_RED))
					.append(Component.literal(" "))
					.append(Component.translatable("chronicle.herobrine." + p[1], arg).withStyle(ChatFormatting.BLACK)).append("\n\n");
			if (++count % 5 == 0) {
				pages.add(page);
				page = Component.empty();
			}
		}
		if (count % 5 != 0) pages.add(page);
		return pages;
	}
}
