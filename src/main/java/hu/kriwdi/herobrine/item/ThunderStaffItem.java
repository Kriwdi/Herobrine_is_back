package hu.kriwdi.herobrine.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Villámhívó: oda csap le a villám, ahová nézel (max. 48 blokk).
 */
public class ThunderStaffItem extends Item {
	public ThunderStaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = player.pick(48.0, 1.0F, false);
		if (hit.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.fail(stack);
		}
		if (level instanceof ServerLevel serverLevel) {
			LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
			if (bolt != null) {
				Vec3 pos = hit.getLocation();
				bolt.moveTo(pos.x, pos.y, pos.z);
				if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
					bolt.setCause(serverPlayer);
				}
				serverLevel.addFreshEntity(bolt);
			}
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
		}
		player.getCooldowns().addCooldown(this, 80);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.thunder_staff.desc").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
