package hu.kriwdi.herobrine.entity.mob.nether;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import hu.kriwdi.herobrine.haunt.Appeasement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Hamvadt lélek (csak a Netherben): parázsló, lebegő kísértet, ami távolról tűzgolyókat lő.
 */
public class CinderWraithEntity extends HeroMonster {
	public CinderWraithEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 12, true);
		this.setNoGravity(true);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 24.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new FireballGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
				(target, lvl) -> Appeasement.NOT_APPEASED.test(target)));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && this.tickCount % 3 == 0) {
			level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.25, 0.5, 0.25, 0.01);
			if (this.tickCount % 9 == 0) {
				level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.4, this.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
			}
		}
		// lassan száll lefelé, ha nincs célja
		if (this.getTarget() == null && !this.onGround() && this.tickCount % 40 == 0) {
			this.setDeltaMovement(this.getDeltaMovement().add(0, -0.02, 0));
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.BLAZE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.BLAZE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.VANISH;
	}

	@Override
	public float getVoicePitch() {
		return 0.6F;
	}

	/** Távolságot tart, és tűzgolyósorozatot lő. */
	static class FireballGoal extends Goal {
		private final CinderWraithEntity wraith;
		private int cooldown;
		private int shots;

		FireballGoal(CinderWraithEntity wraith) {
			this.wraith = wraith;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = wraith.getTarget();
			return target != null && target.isAlive();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			LivingEntity target = wraith.getTarget();
			if (target == null || !(wraith.level() instanceof ServerLevel level)) return;
			wraith.getLookControl().setLookAt(target, 30F, 30F);
			double dist = wraith.distanceToSqr(target);
			if (wraith.tickCount % 10 == 0) {
				Vec3 away = wraith.position().subtract(target.position()).normalize();
				Vec3 goal = dist < 36 ? target.position().add(away.scale(9)).add(0, 3, 0)
						: target.position().add(away.scale(6)).add(0, 3.5, 0);
				wraith.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
			}
			if (--cooldown > 0 || dist > 22 * 22 || !wraith.hasLineOfSight(target)) return;
			if (shots < 3) {
				shots++;
				cooldown = 8;
				Vec3 dir = target.getEyePosition().subtract(wraith.getEyePosition());
				Compat.shootSmallFireball(level, wraith, dir.add(level.getRandom().nextGaussian() * 0.6, 0, level.getRandom().nextGaussian() * 0.6));
				level.playSound(null, wraith.blockPosition(), SoundEvents.BLAZE_SHOOT, wraith.getSoundSource(), 1.0F, 0.7F);
			} else {
				shots = 0;
				cooldown = 70;
			}
		}
	}
}
