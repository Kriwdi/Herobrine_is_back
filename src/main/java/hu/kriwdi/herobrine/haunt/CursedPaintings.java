package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.phys.Vec3;

/** Az elátkozott festmények: éjjel a rajtuk lévő alak szeme néha felvillan, és suttogás hallatszik. */
public final class CursedPaintings {

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!(player.level() instanceof ServerLevel level) || !Compat.isDark(level) && level.getMaxLocalRawBrightness(player.blockPosition()) > 6) continue;
			for (Painting painting : level.getEntitiesOfClass(Painting.class, player.getBoundingBox().inflate(12.0), CursedPaintings::isCursed)) {
				if (player.getRandom().nextInt(5) != 0) continue;
				Vec3 c = painting.position().add(new Vec3(painting.getDirection().getStepX(), 0, painting.getDirection().getStepZ()).scale(0.08));
				Vec3 side = new Vec3(painting.getDirection().getClockWise().getStepX(), 0, painting.getDirection().getClockWise().getStepZ());
				for (int i = -1; i <= 1; i += 2) {
					Vec3 eye = c.add(side.scale(0.12 * i)).add(0, 0.18, 0);
					level.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 1, 0, 0, 0, 0.0);
				}
				level.playSound(null, painting.blockPosition(), ModSounds.WHISPER, SoundSource.AMBIENT, 0.3F, 1.3F);
			}
		}
	}

	// ---------------- "A közeledő" sorozat ----------------

	private static final String APPROACH = HerobrineMod.MOD_ID + ":the_approach_";
	private static final String DAY_TAG = "hb_day_";

	/**
	 * "A közeledő": minden éjjel egy lépéssel közelebb jön az alak a képen, de csak ha épp senki sem nézi.
	 * A végén üres a mező… pár nappal később pedig újra a távolban áll.
	 */
	public static void tickApproach(MinecraftServer server) {
		if (server.getTickCount() % 100 != 60) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!(player.level() instanceof ServerLevel level)) continue;
			long day = Compat.dayTime(level) / 24000L;
			long time = Compat.dayTime(level) % 24000L;
			boolean night = time > 13000L && time < 23000L;
			for (Painting painting : level.getEntitiesOfClass(Painting.class, player.getBoundingBox().inflate(48.0),
					p -> p.getVariant().getRegisteredName().startsWith(APPROACH))) {
				int stage = painting.getVariant().getRegisteredName().charAt(APPROACH.length()) - '0';
				long since = recordedDay(painting, day);
				boolean due = stage == 5 ? day - since >= 3 : night && day > since;
				if (!due || watched(level, painting)) continue;
				int next = stage == 5 ? 0 : stage + 1;
				replace(level, painting, next, day);
				if (next == 5) {
					ServerPlayer nearest = (ServerPlayer) level.getNearestPlayer(painting, 32);
					if (nearest != null) {
						WorldUtil.playBehind(nearest, ModSounds.STINGER, 2.5, 0.5F, 0.8F);
						WorldUtil.playTo(nearest, ModSounds.WHISPER, 0.6F, 0.7F);
					}
				}
			}
		}
	}

	private static long recordedDay(Painting painting, long today) {
		for (String tag : painting.entityTags()) {
			if (tag.startsWith(DAY_TAG)) {
				try {
					return Long.parseLong(tag.substring(DAY_TAG.length()));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		painting.addTag(DAY_TAG + today);
		return today;
	}

	/** Látja-e valaki (a képre néz, vagy közvetlenül mellette áll). */
	private static boolean watched(ServerLevel level, Painting painting) {
		Vec3 center = painting.getBoundingBox().getCenter();
		for (ServerPlayer p : level.players()) {
			double d = p.position().distanceToSqr(center);
			if (d < 16) return true;
			if (d > 40 * 40) continue;
			Vec3 to = center.subtract(p.getEyePosition()).normalize();
			if (p.getViewVector(1F).dot(to) > 0.5 && p.hasLineOfSight(painting)) return true;
		}
		return false;
	}

	private static void replace(ServerLevel level, Painting old, int stage, long day) {
		var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PAINTING_VARIANT,
				HerobrineMod.id("the_approach_" + stage));
		var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PAINTING_VARIANT).get(key);
		if (holder.isEmpty()) return;
		Painting fresh = new Painting(level, old.getPos(), old.getDirection(), holder.get());
		fresh.addTag(DAY_TAG + day);
		old.discard();
		level.addFreshEntity(fresh);
	}

	public static boolean isCursed(Painting painting) {
		return painting.getVariant().getRegisteredName().startsWith(HerobrineMod.MOD_ID + ":");
	}

	private CursedPaintings() {
	}
}
