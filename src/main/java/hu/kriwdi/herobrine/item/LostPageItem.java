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
		int all = (1 << JournalBook.FRAGMENTS) - 1;
		if (haunt.bonusLore >= JournalBook.BONUS_LORE && haunt.fragments == all) {
			Compat.actionBar(sp, Component.translatable("item.herobrine.lost_page.known").withStyle(ChatFormatting.GRAY));
			return false;
		}
		// Egy még hiányzó naplótöredék (véletlen sorrendben kerülnek elő), és ha van még, egy lore-lap.
		if (haunt.fragments != all) {
			java.util.List<Integer> missing = new java.util.ArrayList<>();
			for (int i = 0; i < JournalBook.FRAGMENTS; i++) if ((haunt.fragments & (1 << i)) == 0) missing.add(i);
			int pick = missing.get(sp.getRandom().nextInt(missing.size()));
			haunt.fragments |= 1 << pick;
			if (haunt.fragments == all) hu.kriwdi.herobrine.haunt.Achievements.award(sp, "all_fragments");
		}
		if (haunt.bonusLore < JournalBook.BONUS_LORE) haunt.bonusLore++;
		HauntData.get(sp.level().getServer()).setDirty();
		if (!sp.isCreative()) stack.shrink(1);
		level.playSound(null, sp.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);
		Compat.actionBar(sp, Component.translatable("item.herobrine.lost_page.read").withStyle(ChatFormatting.GOLD));
		return true;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return read(level, player, player.getItemInHand(hand)) ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}
}
