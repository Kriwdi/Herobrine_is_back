package hu.kriwdi.herobrine.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraft.world.item.Item;
import java.util.List;

/**
 * Árnyékpenge: csak Herobrine legyőzésével szerezhető. Sorvaszt és elsötétíti a célpont látását.
 */
public class ShadowBladeItem extends Item {
	public ShadowBladeItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), attacker);
		target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), attacker);
		target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), attacker);
		super.hurtEnemy(stack, target, attacker);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine_visszateres.shadow_blade.desc").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
