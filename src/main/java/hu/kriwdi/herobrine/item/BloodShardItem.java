package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Vérszilánk: csak Vér-hold alatt esik. Éjjel összetörve egy percre erőt és gyógyulást ad. Értékes felajánlás is. */
public class BloodShardItem extends Item {
	public BloodShardItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
		if (!Compat.isDark(level)) {
			Compat.actionBar(sp, Component.translatable("item.herobrine.blood_shard.day").withStyle(ChatFormatting.GRAY));
			return InteractionResult.PASS;
		}
		sp.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 20 * 60, 0));
		sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 0));
		level.playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F);
		if (!sp.isCreative()) stack.shrink(1);
		sp.getCooldowns().addCooldown(stack, 20 * 30);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine.blood_shard.desc").withStyle(ChatFormatting.DARK_RED));
	}
}
