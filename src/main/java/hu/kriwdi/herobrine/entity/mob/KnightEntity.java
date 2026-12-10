package hu.kriwdi.herobrine.entity.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Herobrine lovagja: sötét páncélos harcos. Lassú, de nagyot üt, és nekiront a célpontjának.
 */
public class KnightEntity extends HeroMonster {
	private int chargeCooldown = 80;

	public KnightEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 25;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 60.0)
				.add(Attributes.MOVEMENT_SPEED, 0.26)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.ARMOR, 14.0)
				.add(Attributes.ARMOR_TOUGHNESS, 4.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data) {
		data = super.finalizeSpawn(level, difficulty, reason, data);
		this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
		if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.STRUCTURE || reason == EntitySpawnReason.CHUNK_GENERATION) {
			spawnSquad(level);
		}
		return data;
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextFloat() < 0.3F ? Items.NETHERITE_SWORD : Items.DIAMOND_SWORD));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.03F);
	}

	/** A lovag nem jár egyedül: 2-3 árnyék követi. */
	private void spawnSquad(ServerLevelAccessor level) {
		int count = 2 + level.getRandom().nextInt(2);
		for (int i = 0; i < count; i++) {
			ShadeEntity shade = hu.kriwdi.herobrine.entity.ModEntities.SHADE.create(level.getLevel(), EntitySpawnReason.REINFORCEMENT);
			if (shade == null) continue;
			double angle = Math.PI * 2 * i / count;
			shade.snapTo(this.getX() + Math.cos(angle) * 1.5, this.getY(), this.getZ() + Math.sin(angle) * 1.5, this.getYRot(), 0F);
			shade.followLeader(this);
			level.addFreshEntityWithPassengers(shade);
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel level) {
			for (ShadeEntity shade : level.getEntitiesOfClass(ShadeEntity.class, this.getBoundingBox().inflate(32), s -> s.isLedBy(this))) {
				shade.scatter(this.position());
			}
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		if (chargeCooldown > 0) {
			chargeCooldown--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target != null && this.tickCount % 20 == 0) {
			// Az osztag ugyanarra támad.
			for (ShadeEntity shade : aiLevel.getEntitiesOfClass(ShadeEntity.class, this.getBoundingBox().inflate(24), s -> s.isLedBy(this))) {
				if (shade.getTarget() == null) shade.setTarget(target);
			}
		}
		if (target != null && this.onGround() && this.distanceToSqr(target) > 16 && this.distanceToSqr(target) < 144
				&& this.hasLineOfSight(target)) {
			// Roham
			Vec3 dir = target.position().subtract(this.position()).normalize();
			this.setDeltaMovement(dir.x * 1.3, 0.25, dir.z * 1.3);
			this.playSound(SoundEvents.RAVAGER_ROAR, 0.6F, 1.4F);
			chargeCooldown = 120 + this.random.nextInt(60);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel hurtLevel, Entity target) {
		boolean hit = super.doHurtTarget(hurtLevel, target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
		}
		return hit;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("knight", "ambient");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("knight", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("knight", "death");
	}

	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
		this.playSound(SoundEvents.NETHERITE_BLOCK_STEP, 0.4F, 0.7F);
	}
}
