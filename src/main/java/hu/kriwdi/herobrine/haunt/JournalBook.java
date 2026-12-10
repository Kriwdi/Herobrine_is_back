package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/**
 * Herobrine naplója: magától töltődő könyv. Állapot, megismert lények (leírással), megtalált helyek,
 * szertartások és a fokozatosan feltáruló lore-lapok.
 */
public final class JournalBook {
	public static final String[] MOBS = {"herobrine", "herobrine_boss", "cultist", "shade", "crawler", "haunted_miner", "knight", "executioner", "stalker",
			"lost_soul", "cinder_wraith", "ash_crawler", "bone_rider", "basalt_golem", "null", "null_boss", "glitch", "void_walker", "fragment",
			"null_sentinel", "shadow_crow", "soul_companion", "soul_owl", "pale_trader", "twisted_villager", "ash_shepherd", "thousand_eyed", "glass_colossus", "beating_heart", "last_king", "bone_worm", "abyssal", "silent_one", "the_darkness", "light_moth", "lantern_fish", "shadow_wolf", "watching_eye", "ash_wanderer", "glass_spider", "heart_leech", "ghost_citizen", "bone_scorpion", "abyss_eel", "mute", "barkguard", "spiked_floater", "light_eater", "light_hunter", "echo", "night_strider"};
	public static final String[] PLACES = {"shrine", "cross", "watchtower", "village", "chamber", "graveyard", "obelisk", "haunted_mine", "temple",
			"camp", "well", "sunken_shrine", "soul_prison", "nether_tower", "nether_altar", "sacrifice_circle", "skull", "null_monolith", "broken_chunk", "void_temple", "twisted_village", "ancient_gate", "exit_gate", "citadel", "giant_statue", "great_bridge", "ziggurat", "shrine_ash_shepherd", "shrine_thousand_eyed", "shrine_glass_colossus", "shrine_beating_heart", "shrine_last_king", "shrine_bone_worm", "shrine_abyssal", "shrine_silent_one", "labyrinth"};
	private static final int LORE = 12;
	/** Ennyi lapot csak elveszett lapokból lehet megszerezni (8-12). */
	public static final int BONUS_LORE = 5;
	private static final String K = "journal.herobrine.";

	/** Két másodpercenként: a látott lények és a meglátogatott helyek feljegyzése. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) return;
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || !(player.level() instanceof ServerLevel level)) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			boolean changed = false;
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(20.0), e -> e != player && e.isAlive())) {
				String key = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
				if (!key.startsWith(HerobrineMod.MOD_ID + ":")) continue;
				String id = key.substring(HerobrineMod.MOD_ID.length() + 1);
				if (!haunt.seen.contains(id) && player.hasLineOfSight(e)) {
					haunt.seen.add(id);
					changed = true;
				}
			}
			for (String id : Compat.structuresAt(level, player.blockPosition())) {
				if (id.startsWith(HerobrineMod.MOD_ID + ":") && haunt.found.add(id.substring(HerobrineMod.MOD_ID.length() + 1))) changed = true;
			}
			if (changed) {
				data.setDirty();
				if (haunt.found.containsAll(java.util.List.of("citadel", "giant_statue", "great_bridge", "ziggurat"))) Achievements.award(player, "monument_tourist");
			}
		}
	}

	public static void open(ServerPlayer player, ItemStack stack, net.minecraft.world.InteractionHand hand) {
		List<String> art = new ArrayList<>();
		List<Component> list = pages(player, art);
		// Az illusztrált napló-képernyő (a kliens nyitja meg).
		if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, hu.kriwdi.herobrine.network.JournalPayload.TYPE)) {
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new hu.kriwdi.herobrine.network.JournalPayload(
					list.subList(0, Math.min(256, list.size())), art.subList(0, Math.min(256, art.size()))));
			return;
		}
		List<Filterable<Component>> pages = new ArrayList<>();
		for (Component page : list) pages.add(Filterable.passThrough(page));
		stack.set(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("Herobrine"), player.getName().getString(), 0, pages, true));
		player.containerMenu.broadcastChanges();
		player.openItemGui(stack, hand);
	}

	public static List<Component> pages(ServerPlayer player) {
		return pages(player, new ArrayList<>());
	}

	/** Naplótöredékek száma (elveszett lapokból). */
	/** Hírnév szóban: barátságos / semleges / ellenséges. */
	private static Component rep(int value) {
		String key = value >= Standing.FRIENDLY ? "friendly" : value <= Standing.HOSTILE ? "hostile" : "neutral";
		ChatFormatting color = value >= Standing.FRIENDLY ? ChatFormatting.DARK_GREEN : value <= Standing.HOSTILE ? ChatFormatting.DARK_RED : ChatFormatting.DARK_GRAY;
		return Component.translatable("standing.herobrine." + key).withStyle(color);
	}

	public static final int FRAGMENTS = 12;

	private static void add(List<Component> pages, List<String> art, Component page, String tag) {
		pages.add(page);
		art.add(tag);
	}

	public static List<Component> pages(ServerPlayer player, List<String> art) {
		PlayerHaunt haunt = HauntData.get(player.level().getServer()).player(player.getUUID());
		List<Component> pages = new ArrayList<>();
		// 1) Állapot
		Phase phase = haunt.phase();
		int bars = Math.round(haunt.level() / 10F);
		ChatFormatting color = switch (phase) {
			case NONE -> ChatFormatting.DARK_GRAY;
			case WATCHING -> ChatFormatting.GOLD;
			case MISCHIEF -> ChatFormatting.GOLD;
			case HOSTILE -> ChatFormatting.RED;
			case HUNT -> ChatFormatting.DARK_RED;
		};
		MutableComponent status = Component.translatable(K + "title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).append("\n\n");
		status.append(Component.translatable(phase.translationKey()).withStyle(color)).append("\n");
		status.append(Component.literal("■".repeat(bars)).withStyle(color)).append(Component.literal("■".repeat(10 - bars)).withStyle(ChatFormatting.GRAY))
				.append(Component.literal(" " + Math.round(haunt.level()) + "/100\n\n").withStyle(ChatFormatting.BLACK));
		status.append(Component.translatable(K + "stats", haunt.appearances, haunt.sightings).withStyle(ChatFormatting.BLACK)).append("\n\n");
		if (haunt.appeased) {
			status.append(Component.translatable(K + "appeased").withStyle(ChatFormatting.GOLD)).append("\n");
			status.append(Component.translatable(K + "bond", "I".repeat(Friendship.tier(haunt)), Math.round(haunt.bond)).withStyle(ChatFormatting.GOLD)).append("\n");
		} else if (haunt.betrayed) {
			status.append(Component.translatable(K + "betrayed").withStyle(ChatFormatting.DARK_RED)).append("\n");
		}
		if (haunt.angry) status.append(Component.translatable(K + "angry").withStyle(ChatFormatting.RED)).append("\n");
		status.append(Component.translatable(K + "standing", rep(haunt.repCult), rep(haunt.repSouls), rep(haunt.repVillagers)).withStyle(ChatFormatting.DARK_GRAY)).append("\n");
		status.append(Component.translatable(K + "hint." + phase.name().toLowerCase()).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		add(pages, art, status, "status");
		// 2) Tartalom
		add(pages, art, Component.translatable(K + "contents").withStyle(ChatFormatting.BOLD).append("\n\n")
				.append(Component.translatable(K + "contents.creatures", haunt.seen.size(), MOBS.length).withStyle(ChatFormatting.BLACK)).append("\n")
				.append(Component.translatable(K + "contents.places", haunt.found.size(), PLACES.length).withStyle(ChatFormatting.BLACK)).append("\n")
				.append(Component.translatable(K + "contents.rituals").withStyle(ChatFormatting.BLACK)).append("\n")
				.append(Component.translatable(K + "contents.lore", loreCount(haunt), LORE).withStyle(ChatFormatting.BLACK)).append("\n")
				.append(Component.translatable(K + "contents.fragments", Integer.bitCount(haunt.fragments), FRAGMENTS).withStyle(ChatFormatting.BLACK)), "contents");
		// 2b) Krónika: a saját történeted
		for (Component page : Chronicle.pages(haunt)) add(pages, art, page, "chronicle");
		// 3) Lények
		for (String mob : MOBS) {
			if (!haunt.seen.contains(mob)) continue;
			add(pages, art, Component.translatable("entity.herobrine." + mob).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).append("\n\n")
					.append(Component.translatable(K + "mob." + mob).withStyle(ChatFormatting.BLACK)), "mob:" + mob);
		}
		if (haunt.seen.size() < MOBS.length) {
			add(pages, art, Component.translatable(K + "unknown_creatures", MOBS.length - haunt.seen.size()).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC), "");
		}
		// 4) Helyek
		MutableComponent places = Component.translatable(K + "places").withStyle(ChatFormatting.BOLD).append("\n\n");
		int shown = 0;
		String firstOnPage = "";
		for (String place : PLACES) {
			if (!haunt.found.contains(place)) continue;
			if (firstOnPage.isEmpty()) firstOnPage = place;
			places.append(Component.literal("• ").withStyle(ChatFormatting.DARK_GRAY)).append(Component.translatable(K + "place." + place).withStyle(ChatFormatting.BLACK)).append("\n");
			if (++shown % 11 == 0) {
				add(pages, art, places, "place:" + firstOnPage);
				places = Component.empty();
				firstOnPage = "";
			}
		}
		if (shown == 0) places.append(Component.translatable(K + "places.none").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		if (shown == 0 || shown % 11 != 0) add(pages, art, places, firstOnPage.isEmpty() ? "" : "place:" + firstOnPage);
		// 5) Szertartások
		MutableComponent rituals = Component.translatable(K + "rituals").withStyle(ChatFormatting.BOLD).append("\n\n");
		for (Rituals.Ritual ritual : Rituals.ALL) {
			rituals.append(Component.translatable("ritual.herobrine.recipe." + ritual.id()).withStyle(ChatFormatting.BLACK)).append("\n");
		}
		add(pages, art, rituals, "ritual");
		// 5b) Megváltott lelkek: név + emlék
		if (!haunt.souls.isEmpty()) {
			MutableComponent souls = Component.translatable(K + "souls").withStyle(ChatFormatting.BOLD).append("\n\n");
			int count = 0;
			for (String entry : haunt.souls) {
				String[] parts = entry.split(":");
				if (parts.length != 2) continue;
				souls.append(Component.translatable("soul.herobrine.name." + parts[0]).withStyle(ChatFormatting.DARK_AQUA)).append("\n")
						.append(Component.translatable("soul.herobrine.memory." + parts[1]).withStyle(ChatFormatting.BLACK, ChatFormatting.ITALIC)).append("\n\n");
				if (++count % 3 == 0) {
					add(pages, art, souls, "soul");
					souls = Component.empty();
				}
			}
			if (count % 3 != 0) add(pages, art, souls, "soul");
		}
		// 6) Lore
		int normal = Math.min(LORE - BONUS_LORE, 1 + haunt.found.size() / 2 + haunt.seen.size() / 4);
		for (int i = 1; i <= normal; i++) add(pages, art, Component.translatable("lore.herobrine." + i), "lore");
		for (int i = 1; i <= Math.min(BONUS_LORE, haunt.bonusLore); i++) add(pages, art, Component.translatable("lore.herobrine." + (LORE - BONUS_LORE + i)), "lore");
		// 7) Naplótöredékek: a hiányzó lapok helyén szakadt szél
		if (haunt.fragments != 0) {
			for (int i = 1; i <= FRAGMENTS; i++) {
				boolean have = (haunt.fragments & (1 << (i - 1))) != 0;
				add(pages, art, have
						? Component.translatable("fragment.herobrine." + i).withStyle(ChatFormatting.BLACK)
						: Component.translatable(K + "fragment_missing", i).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC),
						have ? "fragment:" + i : "torn");
			}
		}
		return pages;
	}

	private static int loreCount(PlayerHaunt haunt) {
		return Math.min(LORE - BONUS_LORE, 1 + haunt.found.size() / 2 + haunt.seen.size() / 4) + Math.min(BONUS_LORE, haunt.bonusLore);
	}

	private JournalBook() {
	}
}
