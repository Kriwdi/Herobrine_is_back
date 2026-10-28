package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.JournalBook;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Elveszett lap: elolvasva új feljegyzés kerül a Herobrine-naplóba. */
public class LostPageItem extends Item {
	public LostPageItem(Properties properties) {
		super(properties);
	}

	protected static boolean read(Level level, Player player, ItemStack stack) {
		if (!(player instanceof ServerPlayer sp)) return true;
		PlayerHaunt haunt = HauntData.get(sp.level().getServer()).player(sp.getUUID());
		if (haunt.bonusLore >= JournalBook.BONUS_LORE) {
			Compat.actionBar(sp, Component.translatable("item.herobrine.lost_page.known").withStyle(ChatFormatting.GRAY));
			return false;
		}
		haunt.bonusLore++;
		HauntData.get(sp.level().getServer()).setDirty();
		if (!sp.isCreative()) stack.shrink(1);
		level.playSound(null, sp.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);
		Compat.actionBar(sp, Component.translatable("item.herobrine.lost_page.read").withStyle(ChatFormatting.GOLD));
		return true;
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		return read(level, player, stack) ? net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide()) : net.minecraft.world.InteractionResultHolder.pass(stack);
	}
}
