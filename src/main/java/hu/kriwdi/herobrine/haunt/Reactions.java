package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Az élőlények érzik: Ellenséges fázistól a falusiak elfordulnak tőled, a kutyák a semmibe morognak és nyüszítenek,
 * a macskák egy üres pontra fújnak. Ritkán (játékosonként 4-8 percenként legfeljebb egyszer).
 */
public final class Reactions {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Reactions::reset);
	}

	private static final Map<UUID, Long> NEXT = new HashMap<>();

	public static void tick(MinecraftServer server) {
		long now = server.getTickCount();
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (haunt.appeased || haunt.optOut || !haunt.phase().atLeast(Phase.HOSTILE)) continue;
			Long next = NEXT.get(player.getUUID());
			if (next == null) {
				NEXT.put(player.getUUID(), now + 20L * 60 * (2 + server.overworld().getRandom().nextInt(4)));
				continue;
			}
			if (now < next) continue;
			ServerLevel level = player.level();
			RandomSource random = level.getRandom();
			if (random.nextInt(30) != 0) continue;
			if (react(level, player, random)) {
				NEXT.put(player.getUUID(), now + 20L * 60 * (4 + random.nextInt(5)));
			}
		}
	}

	private static boolean react(ServerLevel level, ServerPlayer player, RandomSource random) {
		var box = player.getBoundingBox().inflate(24);
		List<Villager> villagers = level.getEntitiesOfClass(Villager.class, box, v -> !v.isSleeping() && !v.isBaby());
		List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class, box, w -> !w.isInSittingPose() || random.nextBoolean());
		List<Cat> cats = level.getEntitiesOfClass(Cat.class, box, c -> true);
		int options = (villagers.isEmpty() ? 0 : 1) + (wolves.isEmpty() ? 0 : 1) + (cats.isEmpty() ? 0 : 1);
		if (options == 0) return false;
		int pick = random.nextInt(options);
		if (!villagers.isEmpty() && pick-- == 0) {
			// Elfordulnak és megállnak; némelyik halkan tiltakozik.
			for (Villager villager : villagers) {
				villager.getNavigation().stop();
				Vec3 away = villager.position().subtract(player.position());
				float yaw = (float) (Mth.atan2(away.z, away.x) * (180.0 / Math.PI)) - 90.0F;
				villager.setYRot(yaw);
				villager.setYHeadRot(yaw);
				villager.yBodyRot = yaw;
				villager.getLookControl().setLookAt(villager.getX() + away.x, villager.getEyeY(), villager.getZ() + away.z);
				if (random.nextInt(3) == 0) {
					level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.6F, 0.8F);
				}
			}
			return true;
		}
		Vec3 spot = emptySpot(level, player, random);
		if (!wolves.isEmpty() && pick-- == 0) {
			var sounds = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds();
			for (Wolf wolf : wolves) {
				lookAt(wolf, spot);
				level.playSound(null, wolf.getX(), wolf.getY(), wolf.getZ(), sounds.growlSound().value(), SoundSource.NEUTRAL, 0.9F, 0.8F + random.nextFloat() * 0.1F);
				Scheduler.later(30 + random.nextInt(20), () -> {
					if (!wolf.isRemoved()) {
						lookAt(wolf, spot);
						level.playSound(null, wolf.getX(), wolf.getY(), wolf.getZ(), sounds.whineSound().value(), SoundSource.NEUTRAL, 1.0F, 0.7F);
					}
				});
			}
			return true;
		}
		if (!cats.isEmpty()) {
			var sounds = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds();
			for (Cat cat : cats) {
				lookAt(cat, spot);
				level.playSound(null, cat.getX(), cat.getY(), cat.getZ(), sounds.hissSound().value(), SoundSource.NEUTRAL, 1.0F, 0.9F);
			}
			return true;
		}
		return false;
	}

	/** Egy pont pár blokkra a játékos mögött, ahol nincs semmi. */
	private static Vec3 emptySpot(ServerLevel level, ServerPlayer player, RandomSource random) {
		Vec3 back = player.getViewVector(1F).multiply(-1, 0, -1).normalize().scale(4 + random.nextInt(4));
		return player.position().add(back).add(0, 1, 0);
	}

	private static void lookAt(Mob mob, Vec3 spot) {
		mob.getNavigation().stop();
		mob.getLookControl().setLookAt(spot.x, spot.y, spot.z, 30F, 30F);
		double dx = spot.x - mob.getX(), dz = spot.z - mob.getZ();
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		mob.setYRot(yaw);
		mob.yBodyRot = yaw;
		mob.setYHeadRot(yaw);
	}

	public static void reset() {
		NEXT.clear();
	}

	private Reactions() {
	}
}
