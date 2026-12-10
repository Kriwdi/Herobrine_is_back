package hu.kriwdi.herobrine.mixin;

import hu.kriwdi.herobrine.client.HauntHud;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Néma éjszaka: a világ hangjai elhallgatnak (a mod saját hangjai, a zene és a menü hangjai maradnak). */
@Mixin(SoundManager.class)
public class SilentNightMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void herobrine$silence(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (HauntHud.silentNight() && muted(sound)) cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
	}

	private static boolean muted(SoundInstance sound) {
		SoundSource source = sound.getSource();
		return source != SoundSource.MASTER && source != SoundSource.MUSIC && source != SoundSource.RECORDS && source != SoundSource.VOICE && source != SoundSource.UI
				&& !"herobrine".equals(sound.getIdentifier().getNamespace());
	}
}
