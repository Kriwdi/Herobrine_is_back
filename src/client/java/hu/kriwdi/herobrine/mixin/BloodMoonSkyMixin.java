package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.client.HauntHud;
import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Vérhold: a Hold tényleg vörös az égen (a színmodulátort festjük át, a textúra marad). */
@Mixin(SkyRenderer.class)
public class BloodMoonSkyMixin {
	@ModifyArg(method = "renderMoon", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"), index = 1)
	private Vector4f herobrine$redMoon(Vector4f color) {
		if (!HauntHud.bloodMoon()) return color;
		return new Vector4f(color.x() * 1.0F, color.y() * 0.22F, color.z() * 0.16F, color.w());
	}
}
