package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Herobrine napló: megmutatja, hol tartasz.
 */
public class JournalItem extends Item {
	public JournalItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer serverPlayer) {
			PlayerHaunt haunt = HauntData.get(serverPlayer.getServer()).player(player.getUUID());
			Phase phase = haunt.phase();
			int bars = Math.round(haunt.level() / 10F);
			String bar = "█".repeat(bars) + "░".repeat(10 - bars);
			ChatFormatting color = switch (phase) {
				case NONE -> ChatFormatting.GRAY;
				case WATCHING -> ChatFormatting.YELLOW;
				case MISCHIEF -> ChatFormatting.GOLD;
				case HOSTILE -> ChatFormatting.RED;
				case HUNT -> ChatFormatting.DARK_RED;
			};
			player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
			player.sendSystemMessage(Component.translatable(phase.translationKey()).withStyle(color)
					.append(Component.literal("  " + bar).withStyle(color)));
			player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.stats", haunt.appearances, haunt.sightings)
					.withStyle(ChatFormatting.GRAY));
			if (hu.kriwdi.herobrine.haunt.Wards.isSacred(serverPlayer.serverLevel(), player.blockPosition())) {
				player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.sacred").withStyle(ChatFormatting.AQUA));
			}
			if (haunt.appeased) {
				player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.appeased").withStyle(ChatFormatting.GOLD));
				player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.bond",
						"I".repeat(hu.kriwdi.herobrine.haunt.Friendship.tier(haunt)), Math.round(haunt.bond)).withStyle(ChatFormatting.GOLD));
				Component quest = hu.kriwdi.herobrine.haunt.Quests.description(haunt);
				if (quest != null) player.sendSystemMessage(quest);
			} else if (haunt.betrayed) {
				player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.betrayed").withStyle(ChatFormatting.DARK_RED));
			}
			if (haunt.angry) {
				player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.angry").withStyle(ChatFormatting.RED));
			}
			player.sendSystemMessage(Component.translatable("journal.herobrine_visszateres.hint." + phase.name().toLowerCase())
					.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
