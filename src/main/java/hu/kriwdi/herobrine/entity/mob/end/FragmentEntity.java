package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Töredék (csak az Endben): lebegő, szaggatottan rángatózó darab. Távolságot tart, és követő "üresség-lövedékeket"
 * lő (lebegtető shulker-lövedék). Időnként fél blokkot "ugrik", mintha akadozna a valóság.
 */
public class FragmentEntity extends HeroMonster {
	public FragmentEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 12, true);
		this.setNoGravity(true);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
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
		this.goalSelector.addGoal(2, new BoltGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, Compat.playerTarget(this, 10, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount % 3 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.2, 0.2, 0.2, 0.0);
		}
		// Akadozás: néha fél blokkot ugrik
		if (this.random.nextInt(60) == 0) {
			Compat.snap(this, this.getX() + this.random.nextGaussian() * 0.5, this.getY() + this.random.nextGaussian() * 0.3,
					this.getZ() + this.random.nextGaussian() * 0.5, this.getYRot(), this.getXRot());
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SHULKER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SHULKER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SHULKER_DEATH;
	}

	/** Távolságot tart és üresség-lövedékeket lő. */
	static class BoltGoal extends Goal {
		private final FragmentEntity fragment;
		private int cooldown = 40;

		BoltGoal(FragmentEntity fragment) {
			this.fragment = fragment;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = fragment.getTarget();
			return target != null && target.isAlive();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			LivingEntity target = fragment.getTarget();
			if (target == null || !(fragment.level() instanceof ServerLevel level)) return;
			fragment.getLookControl().setLookAt(target, 30F, 30F);
			double dist = fragment.distanceToSqr(target);
			if (fragment.tickCount % 10 == 0) {
				Vec3 away = fragment.position().subtract(target.position()).normalize();
				Vec3 goal = target.position().add(away.scale(dist < 49 ? 10 : 7)).add(0, 3, 0);
				fragment.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
			}
			if (--cooldown > 0 || dist > 18 * 18 || !fragment.hasLineOfSight(target)) return;
			cooldown = 70 + level.getRandom().nextInt(30);
			level.addFreshEntity(new ShulkerBullet(level, fragment, target, Direction.Axis.Y));
			level.playSound(null, fragment.blockPosition(), SoundEvents.SHULKER_SHOOT, fragment.getSoundSource(), 1.0F, 0.6F);
		}
	}
}
