package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.NamespaceMigration;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Régi világok átvezetése: minden "herobrine_visszateres:..." azonosító
 * (tárgyak, blokkok, lények, achievementek, parancsok) automatikusan "herobrine:..." lesz.
 */
@Mixin(ResourceLocation.class)
public class ResourceLocationMixin {
	@Mutable @Final @Shadow private String namespace;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void herobrine$migrateNamespace(String ns, String path, CallbackInfo ci) {
		if (NamespaceMigration.OLD.equals(ns)) {
			this.namespace = NamespaceMigration.NEW;
		}
	}
}
