package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.HeroMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Null, a figyelő: fekete, arctalan alak az End szigetein. Csak néz. Ha sokáig nézel vissza, ha közel mész,
 * vagy ha megütöd, szétesik, mint egy hibás kép. (A harcos formája később érkezik.)
 */
public class NullEntity extends Monster implements HeroMob {
	private int life = 20 * 30;
	private int watched;
	private boolean decoy;

	public NullEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.0)
				.add(Attributes.FOLLOW_RANGE, 64.0);
	}

	/** Null harci klónja: nem tűnik el a közelségtől, csak ha megütik. */
	public void setDecoy() {
		this.decoy = true;
	}

	public void setLife(int ticks) {
		this.life = ticks;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 64.0F, 1.0F));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount % 6 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.25, 0.6, 0.25, 0.0);
		}
		if (this.isNoAi()) return;
		Player player = level.getNearestPlayer(this, 64.0);
		if (--life <= 0 || this.hurtTime > 0 || player == null) {
			vanish(level);
			return;
		}
		if (decoy) {
			if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.3, 0.7, 0.3, 0.0);
			return;
		}
		if (player.distanceTo(this) < 8.0) {
			vanish(level);
			return;
		}
		watched = EndMobs.isLookedAt(player, this) ? watched + 1 : Math.max(0, watched - 1);
		if (watched > 30) vanish(level);
	}

	public void vanish(ServerLevel level) {
		if (this.isRemoved()) return;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 60, 0.3, 0.9, 0.3, 0.1);
		level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.9, 0.3, 0.02);
		level.playSound(null, this.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 1.0F, 0.6F);
		this.discard();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}
}
