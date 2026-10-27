package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Fehér Szem: egy pillanatra Herobrine szemével látsz. Minden élőlény felvillan 48 blokkon belül,
 * a falon át is, és éjjellátást kapsz.
 */
public class WhiteEyeItem extends Item {
	public WhiteEyeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(48.0),
					e -> e != player && e.isAlive())) {
				entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0), player);
			}
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WHISPER, SoundSource.PLAYERS, 1.0F, 1.3F);
		}
		player.getCooldowns().addCooldown(stack, 20 * 60);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine_visszateres.white_eye.desc").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
