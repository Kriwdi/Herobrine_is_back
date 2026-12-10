package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Csontgyűjtő: ha a halálod után nem érsz vissza időben, eljön a földön maradt holmidért, összeszedi,
 * és elmenekül vele. Nem támad. Ha utolérted és legyőzted, mindent visszaad. Nem ég el a napon.
 */
public class BoneCollectorEntity extends Skeleton {
	public static final String TAG = "hb_bone_collector";
	private final List<ItemStack> loot = new ArrayList<>();
	private BlockPos target;

	public BoneCollectorEntity(EntityType<? extends Skeleton> type, Level level) {
		super(type, level);
		this.xpReward = 10;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 30.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 0.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.1, 1.45, p -> !this.loot.isEmpty() && this.target == null));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
	}

	@Override
	public void reassessWeaponGoal() {
		// Nincs fegyvere, nem támad.
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
	}

	public void collectAt(BlockPos pos) {
		this.target = pos.immutable();
		this.addTag(TAG);
	}

	public boolean carrying() {
		return !loot.isEmpty();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount % 10 == 0 && !loot.isEmpty()) {
			level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0.2, 0.3, 0.2, 0.01);
		}
		if (target == null || this.tickCount % 10 != 0) return;
		if (this.blockPosition().distSqr(target) > 4) {
			this.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.15);
		}
		boolean took = false;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(2.0), ItemEntity::isAlive)) {
			loot.add(item.getItem().copy());
			item.discard();
			took = true;
		}
		if (took) this.playSound(SoundEvents.ITEM_PICKUP, 0.6F, 0.6F);
		boolean left = !level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(target).inflate(5.0), ItemEntity::isAlive).isEmpty();
		if (!left && this.blockPosition().distSqr(target) <= 9) {
			target = null;
			this.playSound(hu.kriwdi.herobrine.ModSounds.mob("bone_collector", "ambient"), 1.0F, 0.8F);
		}
		if (this.tickCount > 20 * 60 * 10 && loot.isEmpty()) this.discard();
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);
		for (ItemStack stack : loot) Compat.drop(this, stack);
		loot.clear();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.store("Loot", ItemStack.CODEC.listOf(), List.copyOf(loot));
		if (target != null) output.putLong("Target", target.asLong());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		loot.clear();
		input.read("Loot", ItemStack.CODEC.listOf()).ifPresent(loot::addAll);
		long t = input.getLongOr("Target", Long.MIN_VALUE);
		target = t == Long.MIN_VALUE ? null : BlockPos.of(t);
	}

	@Override
	protected net.minecraft.sounds.SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("bone_collector", "ambient");
	}

	@Override
	protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("bone_collector", "hurt");
	}

	@Override
	protected net.minecraft.sounds.SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("bone_collector", "death");
	}

	@Override
	protected net.minecraft.sounds.SoundEvent getStepSound() {
		return SoundEvents.SKELETON_STEP;
	}
}
