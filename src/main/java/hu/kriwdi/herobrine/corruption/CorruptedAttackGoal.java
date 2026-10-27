package hu.kriwdi.herobrine.corruption;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * Olyan moboknak, amik maguktól nem tudnak támadni (tehén, birka, csirke...):
 * Herobrine akaratából üldözik és megütik a játékost.
 */
public class CorruptedAttackGoal extends Goal {
	private final Mob mob;
	private final float damage;
	private final double speed;
	private Player target;
	private int cooldown;
	private int repath;

	public CorruptedAttackGoal(Mob mob, float damage, double speed) {
		this.mob = mob;
		this.damage = damage;
		this.speed = speed;
		this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		Player player = mob.level().getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 24.0,
				EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(entity -> !(entity instanceof net.minecraft.world.entity.LivingEntity living)
						|| !hu.kriwdi.herobrine.haunt.Appeasement.isAppeased(living)));
		if (player == null) {
			return false;
		}
		target = player;
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		return target != null && target.isAlive() && !target.isCreative() && !target.isSpectator()
				&& mob.distanceToSqr(target) < 32 * 32;
	}

	@Override
	public void start() {
		repath = 0;
	}

	@Override
	public void stop() {
		target = null;
		mob.getNavigation().stop();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (target == null) {
			return;
		}
		mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
		if (--repath <= 0) {
			repath = 10;
			mob.getNavigation().moveTo(target, speed);
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		double reach = mob.getBbWidth() * 0.5 + 1.4;
		if (mob.distanceToSqr(target) <= reach * reach && mob.hasLineOfSight(target)) {
			mob.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
			target.hurtOrSimulate(mob.damageSources().mobAttack(mob), damage);
			cooldown = 20;
		}
	}
}
