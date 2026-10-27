package hu.kriwdi.herobrine.entity.mob.end;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Űrjáró (csak az Endben): magas, arctalan alak. Láthatatlan, amíg nem nézel rá; ha elfordulsz,
 * a hátad mögé villan és lecsap. Ha ránézel, megmerevedik egy pillanatra.
 */
public class VoidWalkerEntity extends HeroMonster {
	private int strikeCooldown = 80;

	public VoidWalkerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 15;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 40.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		if (!(this.level() instanceof ServerLevel level)) return;
		LivingEntity target = this.getTarget();
		if (strikeCooldown > 0) strikeCooldown--;
		if (!(target instanceof Player player)) {
			this.removeEffect(MobEffects.INVISIBILITY);
			return;
		}
		boolean watched = EndMobs.isLookedAt(player, this);
		if (watched) {
			this.removeEffect(MobEffects.INVISIBILITY);
			this.getNavigation().stop();
			if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 2.4, this.getZ(), 2, 0.1, 0.1, 0.1, 0.0);
		} else if (!this.hasEffect(MobEffects.INVISIBILITY)) {
			this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 60, 0, false, false));
		}
		if (!watched && strikeCooldown <= 0 && this.distanceToSqr(player) < 20 * 20) {
			Vec3 behind = player.position().subtract(player.getViewVector(1.0F).multiply(1, 0, 1).normalize().scale(2.5));
			BlockPos spot = EndMobs.safeSpot(level, behind, 4, 0.8);
			if (EndMobs.blink(level, this, spot)) {
				this.lookAt(player, 180F, 180F);
				strikeCooldown = 100 + this.random.nextInt(60);
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENDERMAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENDERMAN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.4F;
	}
}
