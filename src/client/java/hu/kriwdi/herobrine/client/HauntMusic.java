package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;

/**
 * Kísértés-zene: a düh fázisától függően egyre torzabb aláfestés (1-4). Időnként szól, nem folyamatosan;
 * amíg szól, a vanilla zene szünetel. Kiengesztelve és csendben nem szól. Kikapcsolható: hauntMusic.
 */
public final class HauntMusic {
	private static SoundInstance playing;
	private static int playingPhase;
	private static int cooldown = 20 * 40;

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(HauntMusic::tick);
	}

	private static void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			playing = null;
			return;
		}
		boolean allowed = HerobrineConfig.get().hauntMusic && HauntHud.hasData() && !HauntHud.quiet() && !DarknessMusic.active();
		int phase = allowed ? Math.min(4, HauntHud.phaseIndex() + (HauntHud.hunted() ? 1 : 0)) : 0;
		boolean active = playing != null && mc.getSoundManager().isActive(playing);
		if (active) {
			// Ha megszűnt az ok, vagy két fázist ugrott, váltunk
			if (phase == 0 || Math.abs(phase - playingPhase) >= 2) {
				mc.getSoundManager().stop(playing);
				playing = null;
				cooldown = 20 * 5;
				return;
			}
			mc.getMusicManager().stopPlaying();
			return;
		}
		if (playing != null) {
			playing = null;
			cooldown = 20 * (90 + mc.level.getRandom().nextInt(150));
		}
		if (phase == 0) return;
		if (cooldown > 0) {
			cooldown -= phase >= 3 ? 2 : 1;
			return;
		}
		mc.getMusicManager().stopPlaying();
		// A fázison belül fokozatosan torzul: minél közelebb a következő fázishoz, annál mélyebb és lassabb.
		float within = (HauntHud.levelValue() % 30F) / 30F;
		float pitch = 1F - 0.12F * net.minecraft.util.Mth.clamp(within, 0F, 1F);
		playing = new SimpleSoundInstance(ModSounds.HAUNT_MUSIC[phase - 1].location(), net.minecraft.sounds.SoundSource.MUSIC,
				1F, pitch, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
		playingPhase = phase;
		mc.getSoundManager().play(playing);
	}

	private HauntMusic() {
	}
}
