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

/** Herobrine maszk: a fejre vehető; amíg viseled, a szolgái nem támadnak, de ő dühösebb lesz rád. */
public class HerobrineMaskItem extends Item implements net.minecraft.world.item.Equipable {
	public HerobrineMaskItem(Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.herobrine_mask.desc").withStyle(ChatFormatting.DARK_RED));
	}

	@Override
	public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
		return net.minecraft.world.entity.EquipmentSlot.HEAD;
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return this.swapWithEquipmentSlot(this, level, player, hand);
	}
}
