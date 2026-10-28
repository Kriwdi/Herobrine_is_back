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
public class SoulScytheItem extends Item {
	public SoulScytheItem(Properties properties) {
		super(properties);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		WeaponLogic.scytheHit(stack, target, attacker);
		super.hurtEnemy(stack, target, attacker);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (WeaponLogic.souls(stack) <= 0) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) WeaponLogic.releaseSouls(server, player, stack);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine_visszateres.soul_scythe.desc").withStyle(ChatFormatting.DARK_AQUA));
		tooltip.accept(Component.translatable("item.herobrine_visszateres.soul_scythe.souls", WeaponLogic.souls(stack), WeaponLogic.MAX_SOULS).withStyle(ChatFormatting.AQUA));
	}
}
