package hu.kriwdi.herobrine.entity.mob.end;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.mob.HeroMonster;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * "Törölt": Null szolgája, akit nem lehet látni. Csak a nyomában "hiányzó" blokkok árulják el, merre jár:
 * a lába alatt a talaj egy pillanatra eltűnik (csak a képen, a világ valójában nem változik), aztán visszatér.
 */
public class DeletedEntity extends HeroMonster {
	public DeletedEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 12;
		this.setInvisible(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 24.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.FOLLOW_RANGE, 28.0);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.setInvisible(true);
		if (!(this.level() instanceof ServerLevel level) || this.tickCount % 4 != 0) return;
		// A nyom: a talp alatti blokkok a közeli játékosoknak egy időre "hiányoznak".
		BlockPos under = this.blockPosition().below();
		if (level.getBlockState(under).isAir()) return;
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 40 * 40)) {
			player.connection.send(new ClientboundBlockUpdatePacket(under, Blocks.AIR.defaultBlockState()));
		}
		final BlockPos pos = under.immutable();
		Scheduler.later(30 + this.random.nextInt(20), () -> {
			for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 48 * 48)) {
				player.connection.send(new ClientboundBlockUpdatePacket(pos, level.getBlockState(pos)));
			}
		});
		if (this.random.nextInt(6) == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.2, 0.0, 0.2, 0.0);
		}
	}

	@Override
	protected void onMeleeHit(LivingEntity target) {
		target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
		if (this.level() instanceof ServerLevel level) {
			level.playSound(null, target.getX(), target.getY(), target.getZ(), ModSounds.STATIC, SoundSource.HOSTILE, 0.8F, 1.7F);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt) {
			// Ha megsebzik, egy pillanatra kirajzolódik a körvonala.
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1, this.getZ(), 20, 0.3, 0.9, 0.3, 0.02);
			this.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20, 0, false, false));
		}
		return hurt;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.STATIC;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.VANISH;
	}
}
