package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Herobrine szíve: elfogyasztva véglegesen +2 szívvel több életerőd lesz (egyszer).
 */
public class HerobrineHeartItem extends Item {
	private static final ResourceLocation MODIFIER = HerobrineMod.id("herobrine_heart");

	public HerobrineHeartItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null || health.hasModifier(MODIFIER)) {
			if (!level.isClientSide) {
				player.displayClientMessage(Component.translatable("item.herobrine_visszateres.herobrine_heart.already").withStyle(ChatFormatting.GRAY), true);
			}
			return InteractionResultHolder.fail(stack);
		}
		if (!level.isClientSide) {
			health.addPermanentModifier(new AttributeModifier(MODIFIER, 4.0, AttributeModifier.Operation.ADD_VALUE));
			player.heal(4.0F);
			((ServerLevel) level).sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1, player.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7F, 0.6F);
			player.sendSystemMessage(Component.translatable("item.herobrine_visszateres.herobrine_heart.used").withStyle(ChatFormatting.DARK_RED));
			hu.kriwdi.herobrine.haunt.Achievements.award((net.minecraft.server.level.ServerPlayer) player, "heart");
			stack.consume(1, player);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.herobrine_heart.desc").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
