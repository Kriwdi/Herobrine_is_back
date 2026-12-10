package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.client.HauntHud;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Rossz napfelkelte: az égitestek forgatását tükrözzük, így a Nap (és a Hold, a csillagok) nyugaton kel. */
@Mixin(SkyRenderer.class)
public class WrongSunMixin {
	@ModifyArg(method = "renderSunMoonAndStars", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V", ordinal = 0), index = 1)
	private float herobrine$wrongSun(float degrees) {
		return HauntHud.wrongSun() ? -degrees : degrees;
	}
}
