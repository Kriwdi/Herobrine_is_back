package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.haunt.Relics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Áldott harang: elűzi Herobrine-t, és visszaveri a teremtményeit. */
public class BlessedBellItem extends Item {
	public BlessedBellItem(Properties properties) {
		super(properties);
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
			Relics.ringBell(server, serverPlayer);
		}
		player.getCooldowns().addCooldown(this, 20 * 90);
		return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.blessed_bell.desc").withStyle(ChatFormatting.AQUA));
	}
}
