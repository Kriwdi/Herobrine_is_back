package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.item.SoulLightLanternItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Kooperatív boss-mechanikák (egyedül nem büntetnek, csak csapatban adnak előnyt):
 * - Bekerítés: ha egy másik játékos a boss túloldalán áll (120°-nál nagyobb szögben), a támadás 30%-kal erősebb.
 * - Fényhordozó (The Darkness): ha egy MÁSIK játékos égő Lélekfény-lámpást tart a boss közelében, 50%-kal erősebb.
 */
public final class Coop {
	private Coop() {
	}

	public static float flank(ServerLevel level, LivingEntity boss, DamageSource source, float amount) {
		if (!(source.getEntity() instanceof Player attacker)) return amount;
		Vec3 a = attacker.position().subtract(boss.position()).multiply(1, 0, 1);
		if (a.lengthSqr() < 1.0E-4) return amount;
		for (Player other : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(20),
				p -> p != attacker && p.isAlive() && !p.isSpectator())) {
			Vec3 b = other.position().subtract(boss.position()).multiply(1, 0, 1);
			if (b.lengthSqr() < 1.0E-4) continue;
			double cos = a.normalize().dot(b.normalize());
			if (cos < -0.5) {
				level.sendParticles(ParticleTypes.CRIT, boss.getX(), boss.getY() + boss.getBbHeight() * 0.6, boss.getZ(), 8, 0.4, 0.4, 0.4, 0.2);
				return amount * 1.3F;
			}
		}
		return amount;
	}

	public static float lightBearer(ServerLevel level, LivingEntity boss, DamageSource source, float amount) {
		if (!(source.getEntity() instanceof Player attacker)) return amount;
		for (Player other : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(16),
				p -> p != attacker && p.isAlive() && !p.isSpectator())) {
			if (lit(other.getMainHandItem()) || lit(other.getOffhandItem())) {
				level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY() + boss.getBbHeight() * 0.5, boss.getZ(), 12, 0.6, 0.8, 0.6, 0.03);
				return amount * 1.5F;
			}
		}
		return amount;
	}

	private static boolean lit(ItemStack stack) {
		return stack.is(ModItems.SOUL_LIGHT_LANTERN) && SoulLightLanternItem.fuel(stack) > 0;
	}
}
