package hu.kriwdi.herobrine.entity.mob.nether;

import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Hamu-mászó (csak a Netherben): falon is felmászik, és a hamuja megvakítja, akit elkap.
 */
public class AshCrawlerEntity extends HeroMonster {
	public AshCrawlerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 7;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.34)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 28.0);
	}

	@Override
	protected double attackSpeed() {
		return 1.3;
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WallClimberNavigation(this, level);
	}

	@Override
	public boolean onClimbable() {
		return this.horizontalCollision;
	}

	@Override
	protected void onMeleeHit(LivingEntity target) {
		target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 70, 0), this);
		if (this.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.WHITE_ASH, target.getX(), target.getEyeY(), target.getZ(), 40, 0.4, 0.3, 0.4, 0.02);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && this.tickCount % 6 == 0) {
			level.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.4, this.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SPIDER_AMBIENT;
	}

	@Override
	public float getVoicePitch() {
		return 0.55F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SPIDER_DEATH;
	}

	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
		this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.5F);
	}
}
