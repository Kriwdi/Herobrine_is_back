package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.mob.BoneCollectorEntity;
import hu.kriwdi.herobrine.entity.mob.end.DeletedEntity;
import hu.kriwdi.herobrine.haunt.FogWalkers;
import hu.kriwdi.herobrine.haunt.Lurkers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.function.Consumer;

/**
 * Az Igazság Lámpása: kézben tartva megmutatja, ami rejtőzik: a láthatatlan és álcázott lényeket
 * (Törölt, Másolat, Visszhang-denevér, Ködjáró, Csontgyűjtő, megszállt mobok) és az utánzó ládákat.
 * Csak akkor fogy, ha valóban talál valamit.
 */
public class LanternOfTruthItem extends Item {
	private static final double RANGE = 24.0;

	public LanternOfTruthItem(Properties properties) {
		super(properties);
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) continue;
			InteractionHand hand = player.getMainHandItem().is(ModItems.LANTERN_OF_TRUTH) ? InteractionHand.MAIN_HAND
					: player.getOffhandItem().is(ModItems.LANTERN_OF_TRUTH) ? InteractionHand.OFF_HAND : null;
			if (hand == null) continue;
			ServerLevel level = (ServerLevel) player.level();
			int found = 0;
			for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RANGE), LanternOfTruthItem::hidden)) {
				found++;
				if (entity instanceof DeletedEntity || entity.isInvisible()) {
					Compat.particlesTo(level, player, ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ(),
							6, entity.getBbWidth() / 2, entity.getBbHeight() / 2, entity.getBbWidth() / 2, 0.0);
				}
				entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
			}
			for (BlockPos pos : Lurkers.mimicsNear(level, player.blockPosition(), 12)) {
				found++;
				Compat.particlesTo(level, player, ParticleTypes.DAMAGE_INDICATOR, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.0);
			}
			if (found > 0 && player.tickCount % 100 < 20 && !player.isCreative()) {
				ItemStack stack = player.getItemInHand(hand);
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
			}
		}
	}

	private static boolean hidden(LivingEntity entity) {
		if (!entity.isAlive()) return false;
		var tags = entity.entityTags();
		return entity instanceof DeletedEntity || entity instanceof BoneCollectorEntity
				|| tags.contains(Lurkers.TAG_COPY) || tags.contains(Lurkers.TAG_ECHO) || tags.contains(FogWalkers.TAG)
				|| tags.contains(Corruption.TAG_POSSESSED) || (entity instanceof Mob && entity.isInvisible());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.herobrine.lantern_of_truth.desc").withStyle(ChatFormatting.GOLD));
	}
}
