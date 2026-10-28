package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.darkness.NightstoneArmor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Az éjkő-sisak halvány éjjellátása: a jelölt hatás csak tompított fényt ad. */
@Mixin(GameRenderer.class)
public class NightVisionMixin {
	@Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
	private static void herobrine$dimVision(LivingEntity entity, float partialTicks, CallbackInfoReturnable<Float> cir) {
		MobEffectInstance effect = entity.getEffect(MobEffects.NIGHT_VISION);
		if (effect != null && effect.getAmplifier() == NightstoneArmor.DIM_VISION) cir.setReturnValue(0.32F);
	}
}
