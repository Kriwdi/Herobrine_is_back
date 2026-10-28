package hu.kriwdi.herobrine.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Lélekkasza: suhint, és begyűjti a megölt lények lelkét; jobb klikkel elengedi őket. */
public class SoulScytheItem extends net.minecraft.world.item.SwordItem {
	public SoulScytheItem(net.minecraft.world.item.Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		WeaponLogic.scytheHit(stack, target, attacker);
		return super.hurtEnemy(stack, target, attacker);
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (WeaponLogic.souls(stack) <= 0) return net.minecraft.world.InteractionResultHolder.pass(stack);
		if (level instanceof ServerLevel server) WeaponLogic.releaseSouls(server, player, stack);
		return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.soul_scythe.desc").withStyle(ChatFormatting.DARK_AQUA));
		tooltip.add(Component.translatable("item.herobrine_visszateres.soul_scythe.souls", WeaponLogic.souls(stack), WeaponLogic.MAX_SOULS).withStyle(ChatFormatting.AQUA));
	}
}
