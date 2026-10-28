package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A Sötétségben nincs Herobrine-mérő: ott maga a létezés a küzdelem.
 * - Egy felsőbb erő időnként "rád néz": elhalványul a kép, suttogás, a közeli fények kialszanak, pánik.
 * - Kimerülés: gyorsabban éhezel, és magától nem töltődik az életerőd (csak a Sötétség saját ételeitől).
 * - Lelki terhek: nyomasztó gondolatok, torzuló látás, a felszín elmosódó emlékei.
 */
public final class DarkStruggle {
	private static final Map<UUID, Long> PRESENCE = new HashMap<>();
	private static final Map<UUID, Long> BURDEN = new HashMap<>();
	private static final Map<UUID, Long> NOURISHED = new HashMap<>();
	private static final Map<UUID, Long> GAZE = new HashMap<>();
	private static final int BURDEN_LINES = 12;
	private static final SoundEvent[] MEMORIES = {SoundEvents.WEATHER_RAIN, SoundEvents.VILLAGER_AMBIENT,
			SoundEvents.BELL_BLOCK, SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.WOODEN_DOOR_CLOSE};

	/** A Sötétség ételei: ennyi ideig újra töltődik az életerő (másodperc). */
	public static void nourish(ServerPlayer player, int seconds) {
		long until = player.level().getServer().getTickCount() + seconds * 20L;
		NOURISHED.merge(player.getUUID(), until, Math::max);
	}

	public static boolean nourished(ServerPlayer player) {
		return NOURISHED.getOrDefault(player.getUUID(), 0L) > player.level().getServer().getTickCount();
	}

	/** A felsőbb erő épp "ránéz"-e (a kliens elsötétíti a képet). */
	public static boolean gazing(ServerPlayer player) {
		return GAZE.getOrDefault(player.getUUID(), 0L) > player.level().getServer().getTickCount();
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		long now = server.getTickCount();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!Darkness.isIn(player.level()) || player.isCreative() || player.isSpectator() || !player.isAlive()) continue;
			ServerLevel level = (ServerLevel) player.level();
			RandomSource random = player.getRandom();
			exhaustion(player);
			if (now >= PRESENCE.computeIfAbsent(player.getUUID(), id -> now + 20L * (180 + random.nextInt(180)))) {
				PRESENCE.put(player.getUUID(), now + 20L * (180 + random.nextInt(180)));
				presence(level, player, random);
			}
			if (now >= BURDEN.computeIfAbsent(player.getUUID(), id -> now + 20L * (120 + random.nextInt(120)))) {
				BURDEN.put(player.getUUID(), now + 20L * (120 + random.nextInt(120)));
				burden(level, player, random);
			}
		}
	}

	/** Kimerülés: gyorsabban éhezel; a természetes gyógyulás leáll (17-nél több étel nem marad meg). */
	private static void exhaustion(ServerPlayer player) {
		player.causeFoodExhaustion(0.3F);
		if (nourished(player)) return;
		FoodData food = player.getFoodData();
		if (food.getFoodLevel() > 17) food.setFoodLevel(17);
		if (food.getSaturationLevel() > 0F) food.setSaturation(0F);
	}

	/** Egy felsőbb erő rád néz. */
	private static void presence(ServerLevel level, ServerPlayer player, RandomSource random) {
		GAZE.put(player.getUUID(), (long) level.getServer().getTickCount() + 20 * 6);
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 7, 0, false, false));
		player.addEffect(new MobEffectInstance(Compat.SLOWNESS, 20 * 4, 1, false, false));
		WorldUtil.playTo(player, ModSounds.WHISPER, 1.0F, 0.45F);
		WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 1.2F);
		Compat.actionBar(player, Component.translatable("darkness.herobrine.gaze").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		// A közeli fények kialszanak (kiesnek, újra lerakhatók)
		BlockPos me = player.blockPosition();
		int done = 0;
		for (BlockPos p : BlockPos.betweenClosed(me.offset(-9, -3, -9), me.offset(9, 4, 9))) {
			BlockState s = level.getBlockState(p);
			if (s.getLightEmission() <= 0 || !s.is(Darkness.LIGHTS) || s.is(DarkBlocks.DARK_PYLON) || s.is(DarkBlocks.GUARDIAN_SEAL)
					|| s.is(DarkBlocks.BROKEN_SEAL) || s.is(DarkBlocks.THRONE_SEAL) || s.getDestroySpeed(level, p) < 0) continue;
			if (random.nextInt(3) != 0) continue;
			level.destroyBlock(p, true);
			level.sendParticles(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
			if (++done >= 3) break;
		}
	}

	/** Lelki terhek: nyomasztó gondolatok, torzuló látás, a felszín emlékei. */
	private static void burden(ServerLevel level, ServerPlayer player, RandomSource random) {
		int roll = random.nextInt(3);
		if (roll == 0) {
			player.sendSystemMessage(Component.translatable("darkness.herobrine.burden." + random.nextInt(BURDEN_LINES)).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		} else if (roll == 1) {
			player.addEffect(new MobEffectInstance(Compat.NAUSEA, 20 * 6, 0, false, false));
			Compat.actionBar(player, Component.translatable("darkness.herobrine.blur").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		} else {
			// Emlék a felszínről: egy ismerős hang, távolról és torzan
			SoundEvent memory = MEMORIES[random.nextInt(MEMORIES.length)];
			WorldUtil.playBehind(player, memory, 10.0, 0.6F, 0.55F);
			Compat.actionBar(player, Component.translatable("darkness.herobrine.memory." + random.nextInt(4)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}

	public static void reset() {
		PRESENCE.clear();
		BURDEN.clear();
		NOURISHED.clear();
		GAZE.clear();
	}

	private DarkStruggle() {
	}
}
