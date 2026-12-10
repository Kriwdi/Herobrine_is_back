package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

/**
 * Kiengesztelés: egy enchantolt aranyalma az áldozati kútban barátságossá teszi Herobrine-t.
 * Barátságos állapotban:
 * - nem nő a kísértés, nincsenek ijesztő jelenségek, és a hívei, fehér szemű mobjai nem támadnak rád,
 * - néha meglátogat, int, és ajándékot hagy.
 * Visszabillenthető: ha megütöd, oltárt gyújtasz (azonnal), vagy háromszor megsérted
 * (híveit ölöd, a ládáit fosztod, szemetet dobsz a kútba).
 */
public final class Appeasement {
	/** Alapesetben ennyi sértés után ér véget a béke; magasabb barátsági szinten több (lásd Friendship.maxOffenses). */
	public static final int MAX_OFFENSES = 3;

	/** Célpont-szűrő a mobokhoz: a kiengesztelt játékost nem támadják. */
	public static final Predicate<LivingEntity> NOT_APPEASED = entity -> !isAppeased(entity) && !Relics.wearsMask(entity)
			&& !(entity.level() instanceof net.minecraft.server.level.ServerLevel level && Wards.isSacred(level, entity.blockPosition()));

	public static boolean isAppeased(LivingEntity entity) {
		if (!(entity instanceof ServerPlayer player) || player.level().getServer() == null) {
			return false;
		}
		return HauntData.get(player.level().getServer()).player(player.getUUID()).appeased;
	}

	public static void appease(ServerPlayer player) {
		HauntData data = HauntData.get(player.level().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.setLevel(0F);
		haunt.angry = false;
		haunt.appeased = true;
		haunt.offenses = 0;
		haunt.warned = false;
		haunt.rising = false;
		haunt.betrayed = false;
		Friendship.onAppeased(player.level().getServer(), haunt);
		data.setDirty();
		Achievements.award(player, "peace");
		Chronicle.note(player, "appeased", null, false);
		Standing.onAppeased(player);
		WorldUtil.playTo(player, ModSounds.CHIME, 1.0F, 0.9F);
		title(player, "appease.herobrine.title", "appease.herobrine.subtitle", ChatFormatting.GOLD);
	}

	/**
	 * Sértés. Ha {@code betrayal}, azonnal vége a békének, különben csak egy "strigula".
	 */
	public static void offend(ServerPlayer player, boolean betrayal) {
		HauntData data = HauntData.get(player.level().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (!haunt.appeased) {
			return;
		}
		haunt.offenses++;
		int max = Friendship.maxOffenses(haunt);
		if (betrayal || haunt.offenses >= max) {
			haunt.appeased = false;
			haunt.offenses = 0;
			haunt.angry = true;
			haunt.betrayed = true;
			haunt.bond = 0F;
			haunt.friendTier = 0;
			haunt.hits = 0;
			haunt.quest = 0;
			FriendStory.onBetrayed(player, haunt);
			Chronicle.note(player, "betrayed", null, false);
			haunt.setLevel(Math.max(haunt.level(), betrayal ? 50F : 35F));
			data.setDirty();
			Achievements.award(player, "traitor");
			WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.7F);
			title(player, "appease.herobrine.broken", "appease.herobrine.broken_sub", ChatFormatting.DARK_RED);
			return;
		}
		Friendship.loseBond(haunt, 20F);
		data.setDirty();
		WorldUtil.playTo(player, ModSounds.WHISPER, 0.8F, 0.7F);
		player.sendOverlayMessage(Component.translatable("appease.herobrine.warning", haunt.offenses, max)
				.withStyle(ChatFormatting.RED));
	}

	private static void title(ServerPlayer player, String title, String subtitle, ChatFormatting color) {
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(title).withStyle(color)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(subtitle).withStyle(ChatFormatting.GRAY)));
	}

	private Appeasement() {
	}
}
