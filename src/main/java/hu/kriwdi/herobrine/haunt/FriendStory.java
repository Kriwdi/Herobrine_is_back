package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.item.OldPickaxeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A barátság története:
 * - Ajándékcsere: ha egy napon belül viszonzod az ajándékát (áldozókútba dobott értékes tárgy), gyorsabban nő a kötelék.
 * - Szívességek lánca: a II. szinttől teljesített kérések egy történetet raknak össze, a végén a régi csákányával.
 * - Rejtett IV. szint: III. szint, teljes kötelék, kész lánc, éjjel a szent földön — megtudod a nevét és a történetét.
 * - Árulás: a kutya fehér szemű ellenséggé válik, a csákány elátkozódik.
 */
public final class FriendStory {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(FriendStory::reset);
	}

	public static final int CHAIN_STEPS = 4;
	private static final int STORY_PAGES = 5;
	private static final Set<UUID> IN_SCENE = new HashSet<>();

	private FriendStory() {
	}

	public static void reset() {
		IN_SCENE.clear();
	}

	// ---------------- Ajándékcsere ----------------

	public static void onGiftGiven(MinecraftServer server, PlayerHaunt haunt) {
		haunt.giftAt = server.overworld().getGameTime();
		HauntData.get(server).setDirty();
	}

	/** Áldozókútba dobott értékes tárgy egy napon belül az ő ajándéka után: viszonzott ajándék. */
	public static boolean onReturnGift(ServerLevel level, ServerPlayer player, PlayerHaunt haunt, float value) {
		if (!haunt.appeased || value < 4F) return false;
		long now = level.getServer().overworld().getGameTime();
		if (now - haunt.giftAt > 24000L) return false;
		haunt.giftAt = -1_000_000L;
		// A napi plafonon felül: a viszonzás külön számít.
		haunt.bond = Math.min(Friendship.MAX_BOND, haunt.bond + 12F);
		HauntData.get(level.getServer()).setDirty();
		WorldUtil.playTo(player, ModSounds.CHIME, 0.9F, 1.3F);
		Compat.actionBar(player, Component.translatable("friend.herobrine.gift_returned").withStyle(ChatFormatting.GOLD));
		Achievements.award(player, "gift_exchange");
		return true;
	}

	// ---------------- Szívességek lánca ----------------

	/** Kérés teljesítésekor (II. szinttől): a lánc egy lépéssel halad. */
	public static void onQuestDone(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		if (Friendship.tier(haunt) < 2 || haunt.chain >= CHAIN_STEPS) return;
		haunt.chain++;
		HauntData.get(level.getServer()).setDirty();
		final int step = haunt.chain;
		Scheduler.later(80, () -> {
			if (player.isRemoved()) return;
			player.sendSystemMessage(Component.translatable("chain.herobrine." + step).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			if (step >= CHAIN_STEPS) {
				ItemStack pickaxe = new ItemStack(ModItems.OLD_PICKAXE);
				if (!player.getInventory().add(pickaxe)) Compat.drop(player, pickaxe);
				WorldUtil.playTo(player, ModSounds.CHIME, 1.0F, 0.6F);
				Achievements.award(player, "old_pickaxe");
				Chronicle.first(player, "old_pickaxe");
			}
		});
	}

	// ---------------- Rejtett IV. szint ----------------

	public static boolean readyForTruth(PlayerHaunt haunt) {
		return !haunt.trueFriend && haunt.appeased && Friendship.tier(haunt) >= Friendship.MAX_TIER
				&& haunt.bond >= Friendship.MAX_BOND - 1F && haunt.chain >= CHAIN_STEPS;
	}

	/** A barátság tickjéből (2 mp-enként). */
	public static void tick(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		if (!readyForTruth(haunt) || IN_SCENE.contains(player.getUUID()) || !Compat.isDark(level)
				|| !Wards.isSacred(level, player.blockPosition())) {
			return;
		}
		IN_SCENE.add(player.getUUID());
		BlockPos stand = WorldUtil.findStandPos(level, player, 4, 7, false, false);
		if (stand != null) {
			HauntDirector.spawnAt(level, player, stand, HerobrineEntity.Mode.FRIENDLY, Phase.WATCHING, 20 * 45);
		}
		for (int line = 1; line <= 6; line++) {
			final int l = line;
			Scheduler.later(line * 90, () -> {
				if (player.isRemoved()) return;
				player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
				player.connection.send(new ClientboundSetSubtitleTextPacket(
						Component.translatable("truth.herobrine." + l).withStyle(ChatFormatting.WHITE)));
				WorldUtil.playTo(player, ModSounds.WHISPER, 0.5F, 1.1F);
			});
		}
		Scheduler.later(7 * 90, () -> {
			IN_SCENE.remove(player.getUUID());
			if (player.isRemoved()) return;
			HauntData data = HauntData.get(level.getServer());
			PlayerHaunt h = data.player(player.getUUID());
			h.trueFriend = true;
			h.friendTier = Friendship.MAX_TIER + 1;
			data.setDirty();
			ItemStack book = story();
			if (!player.getInventory().add(book)) Compat.drop(player, book);
			player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("truth.herobrine.title").withStyle(ChatFormatting.GOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("truth.herobrine.subtitle").withStyle(ChatFormatting.GRAY)));
			level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 60, 1.5, 1.0, 1.5, 0.03);
			WorldUtil.playTo(player, ModSounds.CHIME, 1.0F, 0.8F);
			Achievements.award(player, "true_friend");
			Chronicle.note(player, "true_friend", null, true);
		});
	}

	public static ItemStack story() {
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= STORY_PAGES; page++) {
			pages.add(Filterable.passThrough(Component.translatable("story.herobrine." + page)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("Bram"), "Bram", 0, pages, true));
		return stack;
	}

	// ---------------- Árulás ----------------

	/** Árulás után a régi ajándékai ellened fordulnak. */
	public static void onBetrayed(ServerPlayer player, PlayerHaunt haunt) {
		MinecraftServer server = player.level().getServer();
		if (!haunt.wolf.isEmpty() && !haunt.wolfDead) {
			try {
				UUID id = UUID.fromString(haunt.wolf);
				for (ServerLevel level : server.getAllLevels()) {
					Entity entity = level.getEntity(id);
					if (entity instanceof TamableAnimal wolf && wolf.isAlive()) {
						wolf.setTame(false, true);
						wolf.setOwnerReference(null);
						wolf.removeTag("hb_loyal");
						Corruption.corrupt(level, (Mob) wolf);
						wolf.setTarget(player);
						level.sendParticles(ParticleTypes.LARGE_SMOKE, wolf.getX(), wolf.getY() + 0.6, wolf.getZ(), 20, 0.3, 0.3, 0.3, 0.02);
						break;
					}
				}
			} catch (IllegalArgumentException ignored) {
			}
		}
		haunt.wolf = "";
		haunt.wolfDead = false;
		boolean cursed = false;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(ModItems.OLD_PICKAXE) && !OldPickaxeItem.isCursed(stack)) {
				Compat.setCustomInt(stack, OldPickaxeItem.CURSED, 1);
				cursed = true;
			}
		}
		haunt.chain = 0;
		haunt.trueFriend = false;
		if (cursed) {
			Scheduler.later(60, () -> Compat.actionBar(player,
					Component.translatable("item.herobrine.old_pickaxe.cursed").withStyle(ChatFormatting.DARK_RED)));
		}
	}
}
