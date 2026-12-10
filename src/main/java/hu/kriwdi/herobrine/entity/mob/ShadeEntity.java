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

	private static final String LEAD_TAG = "hb_lead_";
	/** Szétszéledés: a lovag halála után menekül, majd szétfoszlik. */
	private int scatterTicks;
	private net.minecraft.world.phys.Vec3 scatterFrom;

	public void followLeader(KnightEntity knight) {
		this.addTag(LEAD_TAG + knight.getUUID());
	}

	public boolean isLedBy(KnightEntity knight) {
		return this.entityTags().contains(LEAD_TAG + knight.getUUID());
	}

	private java.util.UUID leader() {
		for (String tag : this.entityTags()) {
			if (tag.startsWith(LEAD_TAG)) {
				try {
					return java.util.UUID.fromString(tag.substring(LEAD_TAG.length()));
				} catch (IllegalArgumentException ignored) {
				}
			}
		}
		return null;
	}

	public void scatter(net.minecraft.world.phys.Vec3 from) {
		this.scatterTicks = 60 + this.random.nextInt(60);
		this.scatterFrom = from;
		this.setTarget(null);
		this.playSound(hu.kriwdi.herobrine.ModSounds.WHISPER, 0.6F, 1.6F);
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		if (scatterTicks > 0) {
			this.setTarget(null);
			if (--scatterTicks == 0) {
				aiLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.2, 0.3, 0.2, 0.01);
				this.discard();
				return;
			}
			if (this.tickCount % 10 == 0 && scatterFrom != null) {
				net.minecraft.world.phys.Vec3 away = this.position().subtract(scatterFrom).normalize().scale(12);
				this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, 1.6);
			}
			return;
		}
		// Követi a lovagját, ha nincs dolga.
		if (this.getTarget() == null && this.tickCount % 20 == 0) {
			java.util.UUID id = leader();
			if (id != null && aiLevel.getEntity(id) instanceof KnightEntity knight && knight.isAlive()) {
				if (this.distanceToSqr(knight) > 36) this.getNavigation().moveTo(knight, 1.1);
			}
		}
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
