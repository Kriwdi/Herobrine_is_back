package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.client.HauntHud;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Néma éjszaka: a világ hangjai elhallgatnak (a mod saját hangjai és a zene maradnak). */
@Mixin(SoundManager.class)
public class SilentNightMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void herobrine$silence(SoundInstance sound, CallbackInfo ci) {
		
	}

	private static boolean muted(SoundInstance sound) {
		
	}
}
