package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.entity.ShadowCrowEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Herobrine "lelke" játékosonként:
 * - fázis-emlék (aki egyszer elérte a Huntot, annál a nyugalomban is maradnak apró jelek),
 * - fázisváltó jelenetek (30: a fények egyszerre pislákolnak, 60: a neved suttogja, 90: villám az otthonod mellett),
 * - rejtett hangulat (kíváncsi, sértett, játékos, unatkozó), ami eldönti, milyen jelenségeket választ,
 * - unalom: akit "ignorál", azt jobban provokálja,
 * - a hangulat jelei a környezetben (varjak, felé forduló állatok, pattogó tűz, egy-egy hang),
 * - többjátékos szerepek: a kiválasztott mellett álló társ védelmező,
 * - közös mérő (config: sharedHaunt).
 */
public final class Moods {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Moods::reset);
	}

	public enum Mood {
		CURIOUS, OFFENDED, PLAYFUL, BORED
	}

	private static final Map<UUID, Long> NEXT_SIGN = new HashMap<>();
	private static final Map<UUID, Long> PROTECTOR_NOTE = new HashMap<>();
	private static final Map<UUID, Float> SHARED_SEEN = new HashMap<>();
	private static Float shared;

	public static Mood of(PlayerHaunt haunt) {
		Mood[] all = Mood.values();
		return all[Math.floorMod(haunt.mood, all.length)];
	}

	/** Unalom: aki nem veszi észre, azt gyakrabban provokálja. */
	public static float oddityMultiplier(PlayerHaunt haunt) {
		return of(haunt) == Mood.BORED ? 1.6F : 1F;
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		long now = server.getTickCount();
		long day = Compat.dayTime(server.overworld()) / 24000L;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			RandomSource random = player.getRandom();
			if (haunt.statDay != day) {
				haunt.statDay = day;
				haunt.dayAppear = 0;
				haunt.daySeen = 0;
				haunt.mood = random.nextBoolean() ? Mood.PLAYFUL.ordinal() : Mood.CURIOUS.ordinal();
				data.setDirty();
			}
			Phase phase = haunt.phase();
			int idx = phase.ordinal();
			if (haunt.lastPhase < 0 || idx < haunt.lastPhase) {
				haunt.lastPhase = idx;
			} else if (idx > haunt.lastPhase) {
				haunt.lastPhase = idx;
				if (!haunt.appeased && !haunt.optOut) transition(player, haunt, phase);
				data.setDirty();
			}
			if (idx > haunt.peakPhase) {
				haunt.peakPhase = idx;
				if (idx >= 1) Chronicle.note(player, "phase", phase.translationKey(), false);
				data.setDirty();
			}
			updateMood(server, haunt);
			if (haunt.appeased || haunt.optOut || !phase.atLeast(Phase.WATCHING) || hu.kriwdi.herobrine.darkness.Darkness.clean(player.level())) continue;
			if (now >= NEXT_SIGN.getOrDefault(player.getUUID(), 0L) && Tension.ready(player) && random.nextInt(120) == 0) {
				if (moodSign(player, haunt, random)) {
					NEXT_SIGN.put(player.getUUID(), now + 20L * 60 * (4 + random.nextInt(4)));
					Tension.record(player, "mood", Tension.Weight.SMALL, phase);
				}
			}
		}
		protectors(server, data, now);
		if (HerobrineConfig.get().sharedHaunt) sharedSync(server, data);
		else if (shared != null) {
			shared = null;
			SHARED_SEEN.clear();
		}
	}

	private static void updateMood(MinecraftServer server, PlayerHaunt haunt) {
		Mood mood;
		if (haunt.angry || server.getTickCount() - haunt.lootedTick < 20L * 60 * 10) mood = Mood.OFFENDED;
		else if (haunt.dayAppear - haunt.daySeen >= 3) mood = Mood.BORED;
		else if (haunt.daySeen >= 3) mood = Mood.CURIOUS;
		else {
			Mood current = of(haunt);
			mood = current == Mood.PLAYFUL || current == Mood.CURIOUS ? current : Mood.PLAYFUL;
		}
		haunt.mood = mood.ordinal();
	}

	// ---------------- Fázisváltó jelenetek ----------------

	private static void transition(ServerPlayer player, PlayerHaunt haunt, Phase phase) {
		ServerLevel level = player.level();
		switch (phase) {
			case MISCHIEF -> flicker(level, player);
			case HOSTILE -> whisperName(player);
			case HUNT -> homeLightning(level, player, haunt);
			default -> {
				return;
			}
		}
		Tension.record(player, "phase", Tension.Weight.MEDIUM, phase);
	}

	/** 30: minden fény egyszerre pislákol egyet (csak a játékos látja, a világ nem változik). */
	private static void flicker(ServerLevel level, ServerPlayer player) {
		BlockPos center = player.blockPosition();
		List<BlockPos> lights = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-14, -6, -14), center.offset(14, 6, 14))) {
			BlockState state = level.getBlockState(pos);
			if (state.getLightEmission() >= 10 && !state.isAir() && state.getFluidState().isEmpty()) {
				lights.add(pos.immutable());
				if (lights.size() >= 64) break;
			}
		}
		if (lights.isEmpty()) {
			WorldUtil.playTo(player, ModSounds.WHISPER, 0.5F, 0.8F);
			return;
		}
		for (int blink = 0; blink < 2; blink++) {
			int off = blink * 10;
			Scheduler.later(off, () -> {
				for (BlockPos pos : lights) player.connection.send(new ClientboundBlockUpdatePacket(pos, Blocks.AIR.defaultBlockState()));
			});
			Scheduler.later(off + 4, () -> {
				for (BlockPos pos : lights) player.connection.send(new ClientboundBlockUpdatePacket(pos, level.getBlockState(pos)));
			});
		}
		WorldUtil.playTo(player, SoundEvents.FIRE_EXTINGUISH, 0.4F, 0.5F);
	}

	/** 60: a nevedet suttogja. */
	private static void whisperName(ServerPlayer player) {
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("…" + player.getScoreboardName() + "…")
				.withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC)));
		WorldUtil.playBehind(player, ModSounds.WHISPER, 1.2, 1.0F, 0.6F);
	}

	/** 90: villám csap le az otthonod mellé (csak fény és hang, nem gyújt). */
	private static void homeLightning(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		BlockPos home = level.dimension() == Level.OVERWORLD ? Memory.homePos(haunt) : null;
		BlockPos base = home != null && home.distSqr(player.blockPosition().atY(0)) < 200 * 200 ? home : player.blockPosition();
		RandomSource random = player.getRandom();
		int x = base.getX() + random.nextInt(17) - 8, z = base.getZ() + random.nextInt(17) - 8;
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		LightningBolt bolt = Compat.lightning(level);
		if (bolt != null) {
			Compat.snap(bolt, x + 0.5, y, z + 0.5, 0F, 0F);
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		WorldUtil.playTo(player, ModSounds.STINGER, 0.8F, 0.6F);
	}

	// ---------------- A hangulat jelei ----------------

	private static boolean moodSign(ServerPlayer player, PlayerHaunt haunt, RandomSource random) {
		ServerLevel level = player.level();
		switch (of(haunt)) {
			case OFFENDED -> {
				// Sértett: a varjak közelebb gyűlnek.
				return level.canSeeSky(player.blockPosition()) && ShadowCrowEntity.omen(player, 2 + random.nextInt(2)) > 0;
			}
			case CURIOUS -> {
				// Kíváncsi: a környék állatai egy időre feléd fordulnak.
				List<Animal> animals = level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(16.0), Animal::isAlive);
				if (animals.isEmpty()) return false;
				for (int t = 0; t < 100; t += 4) {
					Scheduler.later(t, () -> {
						for (Animal animal : animals) {
							if (!animal.isAlive() || player.isRemoved()) continue;
							animal.getNavigation().stop();
							animal.getLookControl().setLookAt(player, 30F, 30F);
						}
					});
				}
				return true;
			}
			case BORED -> {
				// Unatkozik: a közelben pattog a tűz, pedig nincs ott tűz.
				for (int i = 0; i < 4; i++) {
					Scheduler.later(i * 12 + random.nextInt(8), () -> {
						if (!player.isRemoved()) WorldUtil.playBehind(player, SoundEvents.CAMPFIRE_CRACKLE, 3.0, 0.7F, 0.8F + random.nextFloat() * 0.3F);
					});
				}
				return true;
			}
			case PLAYFUL -> {
				// Játékos: egy hangjegy valahonnan mögüled.
				WorldUtil.playBehind(player, SoundEvents.NOTE_BLOCK_CHIME.value(), 4.0, 0.6F, 0.5F + random.nextInt(4) * 0.25F);
				return true;
			}
		}
		return false;
	}

	// ---------------- Többjátékos szerepek ----------------

	/** Aki a kiválasztott mellett áll, védelmező: Herobrine nehezebben fér a kiválasztotthoz, de a védelmező dühe lassan nő. */
	private static void protectors(MinecraftServer server, HauntData data, long now) {
		for (ServerPlayer chosen : server.getPlayerList().getPlayers()) {
			if (!Social.isChosen(chosen)) continue;
			for (ServerPlayer near : chosen.level().getEntitiesOfClass(ServerPlayer.class, chosen.getBoundingBox().inflate(16.0),
					p -> p != chosen && !p.isSpectator() && p.isAlive())) {
				PlayerHaunt haunt = data.player(near.getUUID());
				if (haunt.appeased || haunt.optOut) continue;
				haunt.add(0.5F / 60F);
				if (now - PROTECTOR_NOTE.getOrDefault(near.getUUID(), -100000L) > 20L * 90) {
					PROTECTOR_NOTE.put(near.getUUID(), now);
					Compat.actionBar(near, Component.translatable("social.herobrine.protector", chosen.getDisplayName()).withStyle(ChatFormatting.GOLD));
				}
			}
		}
	}

	/** Közös mérő: a játékosok változásai összeadódnak, és mindenki ugyanazt a szintet látja (a kiengeszteltek kimaradnak). */
	private static void sharedSync(MinecraftServer server, HauntData data) {
		List<PlayerHaunt> members = new ArrayList<>();
		List<UUID> ids = new ArrayList<>();
		float delta = 0F, sum = 0F;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			if (player.isSpectator() || haunt.appeased || haunt.optOut) continue;
			Float seen = SHARED_SEEN.get(player.getUUID());
			if (seen != null) delta += haunt.level() - seen;
			members.add(haunt);
			ids.add(player.getUUID());
			sum += haunt.level();
		}
		if (members.isEmpty()) return;
		if (shared == null) shared = sum / members.size();
		shared = Math.max(0F, Math.min(PlayerHaunt.MAX, shared + delta));
		for (int i = 0; i < members.size(); i++) {
			members.get(i).setLevel(shared);
			SHARED_SEEN.put(ids.get(i), members.get(i).level());
		}
		data.setDirty();
	}

	public static void reset() {
		NEXT_SIGN.clear();
		PROTECTOR_NOTE.clear();
		SHARED_SEEN.clear();
		shared = null;
	}

	private Moods() {
	}
}
