package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bámuló: magas, vékony, fekete alak, ami csak néz. Nem támad magától.
 * Ha sokáig nézed, felsikolt, elsötétíti a látásodat és eltűnik. Ha megütöd, visszaüt.
 */
public class StalkerEntity extends Monster implements HeroMob {
	private int staredTicks;

	public StalkerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 12;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 40.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 48.0F, 1.0F));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.4, 0.002F));
		// Csak akkor támad, ha bántják.
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		if (this.getTarget() != null || this.tickCount % 2 != 0) return;
		Player player = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 48.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
		if (!(player instanceof ServerPlayer serverPlayer) || !isLookedAtBy(player)) {
			staredTicks = Math.max(0, staredTicks - 1);
			// Amíg nem nézel rá, lassan közelebb lopakodik (de 10 blokknál nem jön közelebb).
			if (player != null && !this.getNavigation().isInProgress() && this.distanceToSqr(player) > 100 && this.random.nextInt(4) == 0) {
				this.getNavigation().moveTo(player, 0.55);
			} else if (player != null && this.distanceToSqr(player) <= 100) {
				this.getNavigation().stop();
			}
			return;
		}
		// Ha ránézel, mozdulatlanná dermed.
		this.getNavigation().stop();
		staredTicks += 2;
		if (staredTicks >= 60) {
			staredTicks = 0;
			scream((ServerLevel) this.level(), serverPlayer);
		}
	}

	private boolean isLookedAtBy(Player player) {
		Vec3 view = player.getViewVector(1.0F).normalize();
		Vec3 to = new Vec3(this.getX() - player.getX(), this.getEyeY() - player.getEyeY(), this.getZ() - player.getZ());
		double len = to.length();
		return view.dot(to.scale(1.0 / len)) > 1.0 - 0.04 / Math.max(1.0, len / 16.0) && player.hasLineOfSight(this);
	}

	private void scream(ServerLevel level, ServerPlayer player) {
		WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 1.3F);
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0), this);
		player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0), this);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 30, 0.3, 1.0, 0.3, 0.02);
		for (int i = 0; i < 16; i++) {
			BlockPos pos = this.blockPosition().offset(this.random.nextInt(49) - 24, this.random.nextInt(9) - 4, this.random.nextInt(49) - 24);
			if (WorldUtil.canStand(level, pos) && WorldUtil.isFree(level, pos.above(2))) {
				this.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
				return;
			}
		}
		this.discard();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("stalker", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("stalker", "death");
	}
}
