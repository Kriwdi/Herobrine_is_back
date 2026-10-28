package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.ModSounds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;

/**
 * Harci zene a Sötétségben: az őrzők elleni harc témája, illetve a végső harc három fázisának zenéje.
 * Amíg szól, a vanilla és a kísértés-zene hallgat. (A biomok saját zenéje és ambientje adatból jön.)
 */
public final class DarknessMusic {
	private static SoundInstance playing;
	private static SoundEvent playingEvent;
	private static int started;

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(DarknessMusic::tick);
	}

	public static boolean active() {
		return playingEvent != null;
	}

	private static SoundEvent wanted(int flags) {
		int phase = (flags >> 10) & 3;
		if (phase > 0) return ModSounds.MUSIC_FINAL_BOSS[phase - 1];
		return (flags & 512) != 0 ? ModSounds.MUSIC_GUARDIAN : null;
	}

	private static void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			playing = null;
			playingEvent = null;
			return;
		}
		SoundEvent want = HauntHud.hasData() ? wanted(HauntHud.flags()) : null;
		if (want != playingEvent) {
			if (playing != null) mc.getSoundManager().stop(playing);
			playing = null;
			playingEvent = null;
		}
		if (want == null) return;
		mc.getMusicManager().stopPlaying();
		started++;
		if (playing == null || started > 40 && !mc.getSoundManager().isActive(playing)) {
			playing = SimpleSoundInstance.forMusic(want);
			playingEvent = want;
			started = 0;
			mc.getSoundManager().play(playing);
		}
	}

	private DarknessMusic() {
	}
}
