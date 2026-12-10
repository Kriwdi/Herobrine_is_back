package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.client.HauntHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Null-harc "rossz" UI-ja: a gyorssáv időnként tükrözve jelenik meg. */
@Mixin(Hud.class)
public class HudMirrorMixin {
	private boolean herobrine$mirrored;

	@Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"))
	private void herobrine$mirrorStart(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
		herobrine$mirrored = HauntHud.mirrorHud();
		if (herobrine$mirrored) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(graphics.guiWidth(), 0F);
			graphics.pose().scale(-1F, 1F);
		}
	}

	@Inject(method = "extractHotbarAndDecorations", at = @At("RETURN"))
	private void herobrine$mirrorEnd(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
		if (herobrine$mirrored) {
			graphics.pose().popMatrix();
			herobrine$mirrored = false;
		}
	}
}
