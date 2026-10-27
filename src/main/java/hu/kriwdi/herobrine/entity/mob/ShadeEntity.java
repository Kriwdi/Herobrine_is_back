package hu.kriwdi.herobrine.entity.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Árnyék: a leggyengébb szolga. Kicsi, gyors, csak sötétben él: fényben szétfoszlik.
 */
public class ShadeEntity extends HeroMonster {
	public ShadeEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 3;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 10.0)
				.add(Attributes.MOVEMENT_SPEED, 0.36)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected double attackSpeed() {
		return 1.3;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && this.tickCount % 20 == 0
				&& level.getMaxLocalRawBrightness(this.blockPosition()) > 11) {
			level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.2, 0.3, 0.2, 0.01);
			this.discard();
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.WHISPER;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 300;
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.STATIC;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.VANISH;
	}
}
