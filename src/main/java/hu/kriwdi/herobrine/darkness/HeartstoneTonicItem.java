package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.haunt.HauntData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Szívkő-tonik: azonnal gyógyít, regenerál, és kiűzi a sötétség egy részét (a mérő 60 mp-et esik). */
public class HeartstoneTonicItem extends Item {
	public HeartstoneTonicItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (level instanceof ServerLevel server) {
			entity.heal(10.0F);
			entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 8, 1));
			entity.removeEffect(MobEffects.DARKNESS);
			server.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + 1.2, entity.getZ(), 6, 0.4, 0.4, 0.4, 0.0);
			if (entity instanceof ServerPlayer player) {
				var haunt = HauntData.get(server.getServer()).player(player.getUUID());
				haunt.darkness = Math.max(0, haunt.darkness - 60);
			}
		}
		return super.finishUsingItem(stack, level, entity);
	}
}
