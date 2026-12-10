package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Rémálmok: alvás közben Herobrine belép az álmodba. Ébredéskor valami megváltozott:
 * máshol ébredsz, ő áll az ágyad mellett, vagy csak a rémálom emléke marad (vakság, szívdobogás).
 */
public final class Nightmares {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Nightmares::reset);
	}

	private enum Kind { MOVED, BESIDE, VISION }

	private static final Map<UUID, Kind> PENDING = new HashMap<>();

	public static void onSleep(LivingEntity entity, BlockPos bed) {
		if (!(entity instanceof ServerPlayer player) || player.level().dimension() == Level.END) return;
		if (hu.kriwdi.herobrine.darkness.Darkness.isIn(player.level())) {
			// A Sötétségben az ágy működik, de minden álom rémálom.
			Scheduler.later(50, () -> {
				if (player.isSleeping() && player.isAlive() && Dreams.enter(player, bed)) Achievements.award(player, "nightmare_within");
			});
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (haunt.appeased || HauntDirector.isSilent(data, haunt) || !haunt.phase().atLeast(Phase.MISCHIEF)
				|| Wards.isWarded(level, bed) || Wards.isSacred(level, bed)) return;
		RandomSource random = player.getRandom();
		float chance = haunt.phase().atLeast(Phase.HOSTILE) ? 0.4F : 0.22F;
		if (random.nextFloat() > chance) return;
		// Néha nem csak rémálom: átkerülsz az álomvilágba.
		if (hu.kriwdi.herobrine.config.HerobrineConfig.get().dreams && random.nextFloat() < 0.4F) {
			ServerPlayer dreamer = player;
			Scheduler.later(50, () -> {
				if (dreamer.isSleeping() && dreamer.isAlive()) Dreams.enter(dreamer, bed);
			});
			return;
		}
		Kind kind = Kind.values()[random.nextInt(Kind.values().length)];
		PENDING.put(player.getUUID(), kind);
		// Álom közben: suttogás és szívdobogás
		for (int i = 1; i <= 3; i++) {
			final net.minecraft.sounds.SoundEvent sound = i % 2 == 0 ? ModSounds.HEARTBEAT : ModSounds.WHISPER;
			Scheduler.later(15 * i, () -> {
				if (player.isSleeping()) WorldUtil.playTo(player, sound, 0.7F, 0.8F);
			});
		}
	}

	public static void onWake(LivingEntity entity, BlockPos bed) {
		if (!(entity instanceof ServerPlayer player)) return;
		Kind kind = PENDING.remove(player.getUUID());
		if (kind == null || player.isRemoved() || !player.isAlive()) return;
		Achievements.award(player, "bad_dream");
		ServerLevel level = (ServerLevel) player.level();
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		player.connection.send(new ClientboundSetSubtitleTextPacket(
				Component.translatable("nightmare.herobrine." + kind.name().toLowerCase()).withStyle(ChatFormatting.DARK_RED)));
		switch (kind) {
			case MOVED -> {
				RandomSource random = player.getRandom();
				for (int i = 0; i < 10; i++) {
					double angle = random.nextDouble() * Math.PI * 2;
					double dist = 20 + random.nextDouble() * 25;
					BlockPos pos = WorldUtil.findGround(level, (int) (bed.getX() + Math.cos(angle) * dist), bed.getY() + 6,
							(int) (bed.getZ() + Math.sin(angle) * dist), 16);
					if (pos != null && WorldUtil.canStand(level, pos) && level.getFluidState(pos.below()).isEmpty()) {
						player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
						break;
					}
				}
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
				WorldUtil.playTo(player, ModSounds.DRONE, 0.8F, 0.8F);
			}
			case BESIDE -> {
				BlockPos pos = WorldUtil.findStandPos(level, player, 2, 4, false, false);
				if (pos != null) {
					HauntDirector.spawnAt(level, player, pos, HerobrineEntity.Mode.STALK, Phase.HOSTILE, 50);
				}
				WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.9F);
			}
			case VISION -> {
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
				player.addEffect(new MobEffectInstance(Compat.NAUSEA, 120, 0));
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
				WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.7F);
				Scheduler.later(40, () -> WorldUtil.playBehind(player, ModSounds.WHISPER, 1.0, 1.0F, 0.6F));
			}
		}
	}

	public static void reset() {
		PENDING.clear();
	}

	private Nightmares() {
	}
}
