package hu.kriwdi.herobrine.item;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = player.pick(48.0, 1.0F, false);
		if (hit.getType() == HitResult.Type.MISS) {
			return InteractionResult.FAIL;
		}
		if (level instanceof ServerLevel serverLevel) {
			LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(serverLevel, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (bolt != null) {
				Vec3 pos = hit.getLocation();
				bolt.snapTo(pos.x, pos.y, pos.z);
				if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
					bolt.setCause(serverPlayer);
				}
				serverLevel.addFreshEntity(bolt);
			}
			stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		}
		player.getCooldowns().addCooldown(stack, 80);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine_visszateres.thunder_staff.desc").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
