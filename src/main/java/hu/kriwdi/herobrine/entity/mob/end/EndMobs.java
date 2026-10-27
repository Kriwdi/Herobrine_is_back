package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Közös segédek a Null-féle End-teremtményekhez: villanásszerű teleport biztonságos helyre, "rád néz-e". */
public final class EndMobs {

	/** Biztonságos hely (szilárd talaj, két blokk levegő) a megadott pont körül; null, ha nincs (pl. üresség). */
	public static BlockPos safeSpot(ServerLevel level, Vec3 around, int tries, double spread) {
		for (int i = 0; i < tries; i++) {
			double x = around.x + (level.getRandom().nextDouble() * 2 - 1) * spread;
			double z = around.z + (level.getRandom().nextDouble() * 2 - 1) * spread;
			BlockPos column = BlockPos.containing(x, around.y + 3, z);
			for (int dy = 0; dy < 8; dy++) {
				BlockPos pos = column.below(dy);
				if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && Compat.solid(level, pos.below(), level.getBlockState(pos.below()))) {
					return pos;
				}
			}
		}
		return null;
	}

	/** Villanás: részecskék az indulásnál és az érkezésnél, aztán áthelyezés. */
	public static boolean blink(ServerLevel level, Entity entity, BlockPos to) {
		if (to == null) return false;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + 1, entity.getZ(), 24, 0.3, 0.6, 0.3, 0.05);
		Compat.snap(entity, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, entity.getYRot(), entity.getXRot());
		level.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1, entity.getZ(), 24, 0.3, 0.6, 0.3, 0.3);
		level.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.6F, 0.4F);
		return true;
	}

	/** Néz-e a játékos az entitásra (kb. 25 fokon belül). */
	public static boolean isLookedAt(Player player, LivingEntity entity) {
		Vec3 view = player.getViewVector(1.0F).normalize();
		Vec3 to = entity.getEyePosition().subtract(player.getEyePosition()).normalize();
		return view.dot(to) > 0.9 && player.hasLineOfSight(entity);
	}

	private EndMobs() {
	}
}
