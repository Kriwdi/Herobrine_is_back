package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Null-őrszem (csak az Endben): nehéz, lassú őr. Üresség-csapása körben sebez, elszívja az erőt (gyengeség, sötétség);
 * időnként "pajzs-lüktetéssel" ellöki a közelieket, és pár másodpercig alig sebezhető.
 */
public class SentinelEntity extends HeroMonster {
	private int slamCooldown = 80;
	private int pulseCooldown = 160;

	public SentinelEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 40;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 120.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.ATTACK_DAMAGE, 11.0)
				.add(Attributes.ARMOR, 16.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 28.0);
	}

	@Override
	protected double attackSpeed() {
		return 0.9;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		if (!(this.level() instanceof ServerLevel level)) return;
		LivingEntity target = this.getTarget();
		if (slamCooldown > 0) slamCooldown--;
		if (pulseCooldown > 0) pulseCooldown--;
		if (target == null) return;
		double dist = this.distanceToSqr(target);
		if (slamCooldown <= 0 && dist < 5 * 5 && this.onGround()) {
			slamCooldown = 120;
			Compat.swing(this);
			level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.2, this.getZ(), 120, 3.0, 0.2, 3.0, 0.4);
			level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 0.2, this.getZ(), 40, 3.0, 0.1, 3.0, 0.02);
			level.playSound(null, this.blockPosition(), ModSounds.RUMBLE, SoundSource.HOSTILE, 1.5F, 0.5F);
			for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0))) {
				if (player.isSpectator() || player.isCreative()) continue;
				Compat.hurt(player, this.damageSources().mobAttack(this), 7F);
				player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 6, 1), this);
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 5, 0), this);
			}
		}
		if (pulseCooldown <= 0 && dist < 7 * 7) {
			pulseCooldown = 220;
			this.addEffect(new MobEffectInstance(Compat.RESISTANCE, 20 * 4, 3, false, true));
			level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.5, this.getZ(), 60, 1.2, 1.2, 1.2, 0.08);
			level.playSound(null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 0.5F);
			for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(6.0))) {
				if (player.isSpectator() || player.isCreative()) continue;
				Vec3 push = player.position().subtract(this.position()).normalize().scale(1.6);
				player.setDeltaMovement(push.x, 0.4, push.z);
				Compat.needsSync(player);
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WARDEN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WARDEN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F;
	}
}
