package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * A Hóhér: Herobrine legerősebb szolgája, kis-boss. Óriási, bárddal üt, földet rengető csapásokat mér,
 * és árnyékokat hív segítségül. A kripták és a Nether mélyének őrzője.
 */
public class ExecutionerEntity extends HeroMonster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), Component.translatable("entity.herobrine.executioner"),
			BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_6);
	private int slamCooldown = 100;
	private int summonCooldown = 200;

	public ExecutionerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 150;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 250.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.ARMOR, 18.0)
				.add(Attributes.ARMOR_TOUGHNESS, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 40.0)
				.add(Attributes.STEP_HEIGHT, 1.2);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data) {
		data = super.finalizeSpawn(level, difficulty, reason, data);
		this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
		this.setPersistenceRequired();
		return data;
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.1F);
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		ServerLevel level = (ServerLevel) this.level();
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		boolean enraged = this.getHealth() < this.getMaxHealth() * 0.3F;
		if (slamCooldown > 0) slamCooldown--;
		if (summonCooldown > 0) summonCooldown--;
		boolean warden = hu.kriwdi.herobrine.compat.Compat.tags(this).contains(GateWarden.TAG);
		if (warden && this.bossEvent.getColor() != BossEvent.BossBarColor.RED) {
			this.bossEvent.setName(this.getDisplayName());
			this.bossEvent.setColor(BossEvent.BossBarColor.RED);
		}
		LivingEntity target = this.getTarget();
		if (target == null) return;
		if (warden) GateWarden.tick(this, level, target);

		if (slamCooldown <= 0 && this.distanceToSqr(target) < 36 && this.onGround()) {
			slam(level);
			slamCooldown = enraged ? 70 : 140;
		}
		if (summonCooldown <= 0) {
			for (int i = 0; i < (enraged ? 3 : 2); i++) {
				ShadeEntity shade = ModEntities.SHADE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
				if (shade == null) continue;
				BlockPos pos = this.blockPosition().offset(this.random.nextInt(7) - 3, 0, this.random.nextInt(7) - 3);
				shade.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
				shade.setTarget(target);
				level.addFreshEntity(shade);
				level.sendParticles(ParticleTypes.LARGE_SMOKE, shade.getX(), shade.getY() + 0.5, shade.getZ(), 10, 0.2, 0.3, 0.2, 0.01);
			}
			summonCooldown = enraged ? 240 : 400;
		}
		if (enraged && !this.hasEffect(MobEffects.SPEED)) {
			this.addEffect(new MobEffectInstance(MobEffects.SPEED, -1, 0, false, false));
		}
	}

	/** Földrengető csapás: sebez, lelassít és feldob mindenkit a közelben. */
	private void slam(ServerLevel level) {
		this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
		level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.2, this.getZ(), 8, 2.5, 0.1, 2.5, 0.1);
		level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2F, 0.6F);
		for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0, 2.0, 5.0),
				p -> !p.isCreative() && !p.isSpectator())) {
			player.hurtOrSimulate(this.damageSources().mobAttack(this), 10.0F);
			player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2), this);
			Vec3 push = player.position().subtract(this.position()).normalize().scale(0.9);
			player.setDeltaMovement(push.x, 0.8, push.z);
			player.needsSync = true;
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("executioner", "ambient");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("executioner", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("executioner", "death");
	}

	/** Nehéz, döngő léptek: por száll fel a talpa alól. */
	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
		this.playSound(SoundEvents.RAVAGER_STEP, 0.9F, 0.55F);
		if (this.level() instanceof ServerLevel level && !state.isAir()) {
			level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, state),
					this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.5, 0.05, 0.5, 0.05);
		}
	}
}
