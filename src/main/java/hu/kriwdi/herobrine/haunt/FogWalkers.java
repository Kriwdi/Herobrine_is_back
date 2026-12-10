package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.mob.StalkerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Ködjárók: a fehér ködben magas alakok sétálnak el a játékos előtt, 12-18 blokkra. Nem támadnak,
 * nem lehet megütni őket; ha közel mész hozzájuk, vagy elmúlik a köd, szétfoszlanak.
 */
public final class FogWalkers {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(FogWalkers::reset);
	}

	public static final String TAG = "hb_fogwalker";
	private static final Map<UUID, Walk> WALKS = new HashMap<>();

	private record Walk(ServerLevel level, Mob mob, UUID watcher, Vec3 from, Vec3 to, int length, int[] age) {
	}

	private FogWalkers() {
	}

	public static void reset() {
		WALKS.clear();
	}

	public static void tick(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		boolean fog = Omens.active() == Omens.Kind.WHITE_FOG;
		if (server.getTickCount() % 20 == 0) {
			cleanupOrphans(overworld);
			if (fog) spawnRound(overworld);
		}
		for (Iterator<Walk> it = WALKS.values().iterator(); it.hasNext(); ) {
			Walk walk = it.next();
			if (step(walk, fog)) {
				fade(walk.level, walk.mob);
				it.remove();
			}
		}
	}

	private static void spawnRound(ServerLevel level) {
		HauntData data = HauntData.get(level.getServer());
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (HauntDirector.isSilent(data, haunt) || Wards.isWarded(level, player.blockPosition())) continue;
			long mine = WALKS.values().stream().filter(w -> w.watcher.equals(player.getUUID())).count();
			int cap = haunt.phase().atLeast(Phase.HOSTILE) ? 2 : 1;
			if (mine >= cap || player.getRandom().nextFloat() > 0.07F) continue;
			start(level, player, player.getRandom());
		}
	}

	private static void start(ServerLevel level, ServerPlayer player, RandomSource random) {
		Vec3 look = player.getLookAngle().multiply(1, 0, 1);
		if (look.lengthSqr() < 1.0E-4) look = new Vec3(1, 0, 0);
		look = look.normalize();
		Vec3 side = new Vec3(-look.z, 0, look.x);
		double dist = 12 + random.nextDouble() * 6;
		Vec3 mid = player.position().add(look.scale(dist));
		double half = 10 + random.nextDouble() * 6;
		if (random.nextBoolean()) side = side.scale(-1);
		Vec3 from = ground(level, mid.subtract(side.scale(half)));
		Vec3 to = ground(level, mid.add(side.scale(half)));
		if (from == null || to == null || Math.abs(from.y - player.getY()) > 8) return;
		StalkerEntity mob = ModEntities.STALKER.create(level, EntitySpawnReason.EVENT);
		if (mob == null) return;
		mob.setNoAi(true);
		mob.setPermanentlyInvulnerable(true);
		mob.setSilent(true);
		mob.addTag(TAG);
		float yaw = (float) (Mth.atan2(to.z - from.z, to.x - from.x) * (180F / Math.PI)) - 90F;
		Compat.snap(mob, from.x, from.y, from.z, yaw, 0F);
		mob.setYHeadRot(yaw);
		level.addFreshEntity(mob);
		int length = (int) Math.max(60, from.distanceTo(to) / 0.11);
		WALKS.put(mob.getUUID(), new Walk(level, mob, player.getUUID(), from, to, length, new int[1]));
	}

	private static Vec3 ground(ServerLevel level, Vec3 at) {
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(at.x, 0, at.z));
		if (!level.getBlockState(pos.below()).isSolid()) return null;
		return new Vec3(at.x, pos.getY(), at.z);
	}

	/** Igaz, ha a séta véget ért. */
	private static boolean step(Walk walk, boolean fog) {
		Mob mob = walk.mob;
		if (!mob.isAlive() || !fog) return true;
		int age = ++walk.age[0];
		if (age >= walk.length) return true;
		ServerPlayer watcher = walk.level.getServer().getPlayerList().getPlayer(walk.watcher);
		if (watcher == null || watcher.level() != walk.level) return true;
		if (watcher.distanceToSqr(mob) < 36.0) return true;
		double f = age / (double) walk.length;
		double x = Mth.lerp(f, walk.from.x, walk.to.x), z = Mth.lerp(f, walk.from.z, walk.to.z);
		BlockPos pos = walk.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, 0, z));
		double y = Math.abs(pos.getY() - mob.getY()) <= 1.5 ? pos.getY() : mob.getY();
		mob.setPos(x, y, z);
		// Néha megáll és odanéz.
		if (age % 80 == 40 && watcher.getRandom().nextInt(3) == 0) {
			mob.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, watcher.getEyePosition());
		}
		return false;
	}

	private static void fade(ServerLevel level, Mob mob) {
		if (mob.isAlive()) {
			level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mob.getX(), mob.getY() + 1.2, mob.getZ(), 12, 0.3, 0.8, 0.3, 0.01);
			mob.discard();
		}
	}

	/** Mentés/újratöltés után ottmaradt ködjárók eltüntetése. */
	private static void cleanupOrphans(ServerLevel level) {
		for (ServerPlayer player : level.players()) {
			for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64.0),
					m -> m.entityTags().contains(TAG) && !WALKS.containsKey(m.getUUID()))) {
				mob.discard();
			}
		}
	}
}
