package hu.kriwdi.herobrine.entity.mob.nether;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Csontlovas (csak a Netherben): csontváz lovon vágtató lovag. Gyors, erős, sorvaszt.
 */
public class BoneRiderEntity extends HeroMonster {
	private static final String MOUNTED = "hb_mounted";

	public BoneRiderEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 14;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 40.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected double attackSpeed() {
		return 1.4;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && !Compat.tags(this).contains(MOUNTED) && this.tickCount > 1) {
			this.addTag(MOUNTED);
			if (!this.isPassenger()) {
				Compat.mountSkeletonHorse(level, this);
			}
		}
	}

	@Override
	protected void onMeleeHit(LivingEntity target) {
		target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WITHER_SKELETON_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.WITHER_SKELETON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WITHER_SKELETON_DEATH;
	}
}
