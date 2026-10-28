package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Hiba (csak az Endben, Null ébredése után): apró, szaggatott mozgású lény. Rövid villanásokkal ugrál a célpont körül,
 * és akit megüt, annak "megakad" a világ: hányinger, egy pillanatnyi vakság, vagy pár blokkal arrébb kerül.
 */
public class GlitchEntity extends HeroMonster {
	private int blinkCooldown = 40;

	public GlitchEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 8;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 14.0)
				.add(Attributes.MOVEMENT_SPEED, 0.38)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected double attackSpeed() {
		return 1.4;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount % 4 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.4, this.getZ(), 1, 0.2, 0.2, 0.2, 0.0);
		}
		// Szándékos "hiba": néha szikrázva szétcsúszik a valóság körülötte.
		if (this.tickCount % 23 == 0) {
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.5, this.getZ(), 6, 0.3, 0.4, 0.3, 0.05);
		}
		LivingEntity target = this.getTarget();
		if (blinkCooldown > 0) blinkCooldown--;
		if (target != null && blinkCooldown <= 0 && this.distanceToSqr(target) < 16 * 16) {
			BlockPos spot = EndMobs.safeSpot(level, target.position(), 6, 3.5);
			if (EndMobs.blink(level, this, spot)) blinkCooldown = 40 + this.random.nextInt(40);
		}
	}

	@Override
	protected void onMeleeHit(LivingEntity target) {
		if (!(this.level() instanceof ServerLevel level)) return;
		switch (this.random.nextInt(3)) {
			case 0 -> target.addEffect(new MobEffectInstance(Compat.NAUSEA, 20 * 4, 0), this);
			case 1 -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0), this);
			default -> EndMobs.blink(level, target, EndMobs.safeSpot(level, target.position(), 6, 2.5));
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENDERMITE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENDERMITE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENDERMITE_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F + this.random.nextFloat() * 1.2F;
	}
}
