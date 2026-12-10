package hu.kriwdi.herobrine.entity.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Kúszó: négykézláb, hason csúszó alak a barlangokban. Gyors, és a karmai lelassítanak.
 */
public class CrawlerEntity extends HeroMonster {
	public CrawlerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 6;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.MOVEMENT_SPEED, 0.38)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 28.0);
	}

	/** Falon mászás (mint a pók), és szaggatott, megtorpanó-előrelendülő mozgás üldözés közben. */
	private boolean climbing;
	private int freeze;

	@Override
	protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
		return new net.minecraft.world.entity.ai.navigation.WallClimberNavigation(this, level);
	}

	@Override
	public boolean onClimbable() {
		return climbing || super.onClimbable();
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) climbing = this.horizontalCollision;
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		LivingEntity target = this.getTarget();
		if (target == null) return;
		if (freeze > 0) {
			// Megdermed, aztán hirtelen előrelendül.
			this.getNavigation().stop();
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
			if (--freeze == 0 && this.onGround() && this.distanceToSqr(target) < 100) {
				net.minecraft.world.phys.Vec3 dir = target.position().subtract(this.position()).normalize();
				this.setDeltaMovement(dir.x * 0.9, 0.15, dir.z * 0.9);
			}
			return;
		}
		if (this.distanceToSqr(target) > 9 && this.random.nextInt(50) == 0) freeze = 6 + this.random.nextInt(10);
	}

	@Override
	protected double attackSpeed() {
		return 1.35;
	}

	@Override
	public boolean doHurtTarget(ServerLevel hurtLevel, Entity target) {
		boolean hit = super.doHurtTarget(hurtLevel, target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
		}
		return hit;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("crawler", "ambient");
	}

	@Override
	protected float getSoundVolume() {
		return 0.5F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("crawler", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("crawler", "death");
	}

	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
		this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.6F);
	}
}
