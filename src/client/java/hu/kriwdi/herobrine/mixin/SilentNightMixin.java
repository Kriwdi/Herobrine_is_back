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
		if (HauntHud.silentNight() && muted(sound)) ci.cancel();
	}

	private static boolean muted(SoundInstance sound) {
		SoundSource source = sound.getSource();
		return source != SoundSource.MASTER && source != SoundSource.MUSIC && source != SoundSource.RECORDS && source != SoundSource.VOICE
				&& !"herobrine".equals(sound.getLocation().getNamespace());
	}
}
