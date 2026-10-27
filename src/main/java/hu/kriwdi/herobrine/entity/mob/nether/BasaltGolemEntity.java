package hu.kriwdi.herobrine.entity.mob.nether;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Bazaltkolosszus (csak a Netherben): lassú, hatalmas, páncélos. A földbe csapva megrázza a környéket.
 */
public class BasaltGolemEntity extends HeroMonster {
	private int slamCooldown = 60;

	public BasaltGolemEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 25;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 90.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.ATTACK_DAMAGE, 12.0)
				.add(Attributes.ARMOR, 14.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected double attackSpeed() {
		return 1.0;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		LivingEntity target = this.getTarget();
		if (slamCooldown > 0) slamCooldown--;
		if (target != null && slamCooldown <= 0 && this.distanceToSqr(target) < 4.5 * 4.5 && this.onGround()) {
			slamCooldown = 100;
			Compat.swing(this);
			level.playSound(null, this.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.5F, 0.5F);
			level.playSound(null, this.blockPosition(), ModSounds.RUMBLE, SoundSource.HOSTILE, 1.5F, 0.6F);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BASALT.defaultBlockState()),
					this.getX(), this.getY() + 0.1, this.getZ(), 80, 2.5, 0.1, 2.5, 0.1);
			for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0))) {
				if (player.isSpectator() || player.isCreative()) continue;
				Compat.hurt(player, this.damageSources().mobAttack(this), 8.0F);
				Vec3 push = player.position().subtract(this.position()).normalize().scale(1.4);
				player.setDeltaMovement(push.x, 0.55, push.z);
				Compat.needsSync(player);
				player.addEffect(new MobEffectInstance(Compat.SLOWNESS, 60, 1), this);
			}
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.BASALT_BREAK;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.IRON_GOLEM_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F;
	}

	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
		this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 0.6F);
	}
}
