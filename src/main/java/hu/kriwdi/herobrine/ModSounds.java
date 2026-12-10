package hu.kriwdi.herobrine;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent DRONE = register("ambient.drone");
	public static final SoundEvent WHISPER = register("ambient.whisper");
	public static final SoundEvent HEARTBEAT = register("ambient.heartbeat");
	public static final SoundEvent BREATH = register("ambient.breath");
	public static final SoundEvent KNOCK = register("ambient.knock");
	public static final SoundEvent RUMBLE = register("ambient.rumble");
	public static final SoundEvent CHIME = register("ambient.chime");
	public static final SoundEvent STATIC = register("ambient.static");
	public static final SoundEvent APPEAR = register("herobrine.appear");
	public static final SoundEvent VANISH = register("herobrine.vanish");
	public static final SoundEvent STINGER = register("herobrine.stinger");
	public static final SoundEvent ATTACK = register("herobrine.attack");
	public static final SoundEvent ALTAR = register("altar.ignite");
	public static final SoundEvent BOSS_THEME = register("boss.theme");
	public static final SoundEvent BOSS_DEATH = register("boss.death");
	public static final SoundEvent BOSS_GROWL = register("boss.growl");
	public static final SoundEvent BOSS_HURT = register("boss.hurt");
	public static final SoundEvent BOSS_LAUGH = register("boss.laugh");
	/** Kísértés-zene fázisonként (1-4). */
	public static final SoundEvent[] HAUNT_MUSIC = {register("music.haunt_1"), register("music.haunt_2"), register("music.haunt_3"), register("music.haunt_4")};
	public static final SoundEvent BOSS_ROAR = register("boss.roar");
	public static final SoundEvent CHILDREN = register("ambient.children");
	public static final SoundEvent SCRATCH = register("ambient.scratch");
	public static final SoundEvent REVERSE_STEP = register("ambient.reverse_step");
	public static final SoundEvent CREAK = register("ambient.creak");
	public static final SoundEvent SCREAM = register("ambient.scream");
	public static final SoundEvent MUSIC_DISC = register("music.herobrine");
	public static final SoundEvent OWL_HOOT = register("entity.owl_hoot");
	public static final SoundEvent MUSIC_DARKNESS = register("music.darkness");
	public static final SoundEvent MUSIC_GUARDIAN = register("music.guardian");
	public static final SoundEvent[] MUSIC_FINAL_BOSS = {register("music.final_boss_1"), register("music.final_boss_2"), register("music.final_boss_3")};
	static {
		for (String b : new String[]{"ashen_plain", "shadow_forest", "field_of_eyes", "glass_spikes", "heartbeat_swamp", "ruin_city", "bone_desert", "black_ocean", "silence_zone", "dream"}) {
			register("ambient.darkness." + b + ".loop");
			register("ambient.darkness." + b + ".additions");
		}
	}

	/** A Sötétség lényeinek saját hangjai: dark.<lény>.<ambient|hurt|death>. */
	public static final java.util.Map<String, SoundEvent> DARK_CREATURES = new java.util.HashMap<>();
	static {
		for (String mob : new String[]{"light_moth", "lantern_fish", "abyss_eel", "shadow_wolf", "watching_eye", "ash_wanderer", "glass_spider", "heart_leech", "ghost_citizen", "bone_scorpion", "mute", "barkguard", "spiked_floater", "light_eater", "light_hunter", "echo", "night_strider"}) {
			for (String kind : new String[]{"ambient", "hurt", "death"}) DARK_CREATURES.put(mob + "." + kind, register("dark." + mob + "." + kind));
		}
	}

	/** A felszíni mobok saját, szintetizált hangjai: mob.<mob>.<ambient|hurt|death>. */
	public static final java.util.Map<String, SoundEvent> MOBS = new java.util.HashMap<>();
	static {
		for (String mob : new String[]{"crawler", "stalker", "knight", "executioner", "haunted_miner", "lost_soul", "bone_collector", "cultist"}) {
			for (String kind : new String[]{"ambient", "hurt", "death"}) {
				if (mob.equals("stalker") && kind.equals("ambient")) continue;
				MOBS.put(mob + "." + kind, register("mob." + mob + "." + kind));
			}
		}
	}

	public static SoundEvent mob(String mob, String kind) {
		return MOBS.get(mob + "." + kind);
	}

	public static SoundEvent dark(String mob, String kind) {
		return DARK_CREATURES.get(mob + "." + kind);
	}

	private static SoundEvent register(String name) {
		Identifier id = HerobrineMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {
	}

	private ModSounds() {
	}
}
