package hu.kriwdi.herobrine.entity.dark;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.darkness.Darkness;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.item.SoulLightLanternItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * A Sötétség lényei. Mindegyiknek saját modellje és animációja van (client/rig).
 */
public final class DarkCreatures {

	static AttributeSupplier.Builder monster(double health, double speed, double damage, double armor) {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed)
				.add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, 32.0);
	}

	static boolean holdsLight(Player player) {
		return player.getMainHandItem().is(Darkness.HANDHELD_LIGHTS) || player.getOffhandItem().is(Darkness.HANDHELD_LIGHTS)
				|| !SoulLightLanternItem.litLantern(player).isEmpty();
	}

	// ======================= Békés fénylények =======================

	/** Fénymoly: világító, békés rovar; körbe-körbe száll, és a fényforrásokhoz vonzódik. */
	public static class LightMoth extends PathfinderMob {
		private Vec3 home;

		public LightMoth(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
			this.setNoGravity(true);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.25);
		}

		@Override
		protected void registerGoals() {
		}

		@Override
		public void tick() {
			super.tick();
			this.setNoGravity(true);
			this.resetFallDistance();
			if (!(this.level() instanceof ServerLevel)) {
				if (this.random.nextInt(8) == 0) this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.2, this.getZ(), 0, -0.01, 0);
				return;
			}
			if (home == null || this.tickCount % 200 == 0) home = this.position().add(this.random.nextInt(9) - 4, this.random.nextInt(5) - 2, this.random.nextInt(9) - 4);
			double a = this.tickCount * 0.12 + this.getId();
			Vec3 desired = home.add(Math.cos(a) * 2.0, Math.sin(this.tickCount * 0.07) * 0.8, Math.sin(a) * 2.0);
			Vec3 motion = this.getDeltaMovement().scale(0.8).add(desired.subtract(this.position()).scale(0.02));
			if (motion.length() > 0.25) motion = motion.normalize().scale(0.25);
			this.setDeltaMovement(motion);
			float yaw = (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0F;
			this.setYRot(yaw);
			this.yBodyRot = yaw;
		}

		@Override
		public boolean isPushable() {
			return false;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("light_moth", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_moth", "death");
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_moth", "ambient");
		}
	}

	/** Közös úszás a vízi lényeknek (a fekete óceánban). */
	public abstract static class Swimmer extends PathfinderMob {
		protected Vec3 swimTarget;
		private int dryTicks;

		protected Swimmer(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
		}

		@Override
		protected void registerGoals() {
		}

		@Override
		public boolean canBreatheUnderwater() {
			return true;
		}

		@Override
		public boolean isPushedByFluid() {
			return false;
		}

		protected double swimSpeed() {
			return 0.08;
		}

		/** Úszás közben: ha ad vissza célt, oda úszik. */
		protected Vec3 chase(ServerLevel level) {
			return null;
		}

		@Override
		public void tick() {
			super.tick();
			if (!(this.level() instanceof ServerLevel level)) return;
			if (this.isInWater()) {
				dryTicks = 0;
				this.setNoGravity(true);
				Vec3 target = chase(level);
				if (target == null) {
					if (swimTarget == null || this.position().distanceToSqr(swimTarget) < 2 || this.random.nextInt(120) == 0) {
						BlockPos p = this.blockPosition().offset(this.random.nextInt(13) - 6, this.random.nextInt(7) - 3, this.random.nextInt(13) - 6);
						if (level.getFluidState(p).is(FluidTags.WATER)) swimTarget = Vec3.atCenterOf(p);
					}
					target = swimTarget;
				}
				if (target != null) {
					Vec3 dir = target.subtract(this.position());
					Vec3 motion = this.getDeltaMovement().scale(0.85).add(dir.normalize().scale(swimSpeed() * 0.25));
					if (motion.length() > swimSpeed() * 3) motion = motion.normalize().scale(swimSpeed() * 3);
					this.setDeltaMovement(motion);
					float yaw = (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0F;
					this.setYRot(yaw);
					this.yBodyRot = yaw;
				}
			} else {
				this.setNoGravity(false);
				if (this.onGround() && this.random.nextInt(10) == 0) {
					this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextDouble() - 0.5) * 0.3, 0.35, (this.random.nextDouble() - 0.5) * 0.3));
				}
				if (++dryTicks % 40 == 0) Compat.hurt(this, level.damageSources().dryOut(), 1.0F);
			}
		}
	}

	/** Lámpáshal: békés, világító csalija van. */
	public static class LanternFish extends Swimmer {
		public LanternFish(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.6);
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("lantern_fish", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("lantern_fish", "death");
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("lantern_fish", "ambient");
		}
	}

	/** Mélységi angolna: a vízben lévő játékosra rátámad. */
	public static class AbyssEel extends Swimmer {
		private int biteCooldown;

		public AbyssEel(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.MOVEMENT_SPEED, 0.7)
					.add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 24.0);
		}

		@Override
		protected double swimSpeed() {
			return 0.13;
		}

		@Override
		protected Vec3 chase(ServerLevel level) {
			if (biteCooldown > 0) biteCooldown--;
			Player prey = level.getNearestPlayer(this, 20.0);
			if (prey == null || !prey.isInWater() || prey.isCreative() || prey.isSpectator()) return null;
			this.setTarget(prey);
			if (biteCooldown <= 0 && this.distanceToSqr(prey) < 3.0) {
				Compat.swing(this);
				Compat.meleeHit(this, prey);
				biteCooldown = 25;
			}
			return prey.position().add(0, 0.6, 0);
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("abyss_eel", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("abyss_eel", "death");
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("abyss_eel", "ambient");
		}
	}

	// ======================= Ellenséges lények =======================

	/** Árnyfarkas: falkában vadászó, gyors ragadozó. */
	public static class ShadowWolf extends DarkMonster {
		public ShadowWolf(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 8;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(24.0, 0.38, 5.0, 2.0);
		}

		@Override
		protected double attackSpeed() {
			return 1.35;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("shadow_wolf", "ambient");
		}

		@Override
		public float getVoicePitch() {
			return 0.6F;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("shadow_wolf", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("shadow_wolf", "death");
		}
	}

	/** Leselkedő szem: nem mozdul; ha meglát, megjelöl, és minden közeli lényt rád uszít. */
	public static class WatchingEye extends DarkMonster {
		private int alarmCooldown;

		public WatchingEye(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 10;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(30.0, 0.0, 0.0, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20.0F, 1.0F));
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (!(this.level() instanceof ServerLevel level)) return;
			if (alarmCooldown > 0) alarmCooldown--;
			if (alarmCooldown > 0 || this.tickCount % 10 != 0) return;
			Player seen = level.getNearestPlayer(this, 16.0);
			if (seen == null || seen.isCreative() || seen.isSpectator() || seen.isShiftKeyDown() || !this.hasLineOfSight(seen)) return;
			alarmCooldown = 100;
			seen.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
			level.playSound(null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.0F, 0.6F);
			for (Mob mob : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(28.0), m -> m instanceof DarkMonster && m != this)) {
				mob.setTarget(seen);
			}
		}

		@Override
		public boolean isPushable() {
			return false;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("watching_eye", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("watching_eye", "death");
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("watching_eye", "ambient");
		}
	}

	/** Hamvas vándor: lassú, csoszogó; ütése legyengít. */
	public static class AshWanderer extends DarkMonster {
		public AshWanderer(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 6;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(28.0, 0.22, 5.0, 3.0);
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (this.level() instanceof ServerLevel level && this.tickCount % 8 == 0) {
				level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 1.0, this.getZ(), 3, 0.3, 0.5, 0.3, 0.0);
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("ash_wanderer", "ambient");
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("ash_wanderer", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("ash_wanderer", "death");
		}

		@Override
		protected boolean freezesWhenWatched() {
			return true;
		}
	}

	/** Üvegpók: falra mászik, csípése lelassít. */
	public static class GlassSpider extends DarkMonster {
		public GlassSpider(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 7;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(22.0, 0.33, 4.0, 4.0);
		}

		@Override
		protected PathNavigation createNavigation(Level level) {
			return new WallClimberNavigation(this, level);
		}

		@Override
		public boolean onClimbable() {
			return this.horizontalCollision;
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 80, 1), this);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("glass_spider", "ambient");
		}

		@Override
		public float getVoicePitch() {
			return 1.4F;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("glass_spider", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("glass_spider", "death");
		}
	}

	/** Szívpióca: apró, gyors; amit kiszív, azzal gyógyul. */
	public static class HeartLeech extends DarkMonster {
		public HeartLeech(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 4;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(10.0, 0.36, 2.0, 0.0);
		}

		@Override
		protected double attackSpeed() {
			return 1.5;
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			this.heal(2.0F);
			if (this.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + 1, target.getZ(), 3, 0.2, 0.2, 0.2, 0.0);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("heart_leech", "ambient");
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("heart_leech", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("heart_leech", "death");
		}
	}

	/** Kísértetpolgár: a romváros egykori lakója; csak akkor támad, ha bántják. */
	public static class GhostCitizen extends DarkMonster {
		public GhostCitizen(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 5;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(20.0, 0.24, 4.0, 0.0);
		}

		@Override
		protected boolean hunts() {
			return false;
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 60, 0), this);
		}

		@Override
		public void tick() {
			super.tick();
			this.resetFallDistance();
			if (this.level().isClientSide() && this.random.nextInt(12) == 0) {
				this.level().addParticle(ParticleTypes.SOUL, this.getX(), this.getY() + 1.2, this.getZ(), 0, 0.02, 0);
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("ghost_citizen", "ambient");
		}

		@Override
		public float getVoicePitch() {
			return 0.5F;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("ghost_citizen", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("ghost_citizen", "death");
		}

		@Override
		protected boolean freezesWhenWatched() {
			return true;
		}
	}

	/** Csontskorpió: páncélos; a fullánkja megmérgez. */
	public static class BoneScorpion extends DarkMonster {
		public BoneScorpion(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 8;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(26.0, 0.3, 4.0, 7.0);
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("bone_scorpion", "ambient");
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("bone_scorpion", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("bone_scorpion", "death");
		}
	}

	/** A Néma: vak; csak a mozgást hallja. Aki lopakodik, mellette is elsétálhat. */
	public static class Mute extends DarkMonster {
		public Mute(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 30;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(90.0, 0.32, 12.0, 6.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
		}

		@Override
		protected boolean canTarget(LivingEntity target) {
			return !target.isShiftKeyDown() && target.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (this.level() instanceof ServerLevel && this.tickCount % 10 == 0) {
				LivingEntity target = this.getTarget();
				if (target != null && target.isShiftKeyDown() && this.distanceToSqr(target) > 16.0) this.setTarget(null);
			}
		}

		@Override
		public boolean isSilent() {
			return true;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return null;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("mute", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("mute", "death");
		}
	}

	/** Kéregőr: élő árnyfa; lassú, de a gyökerei a földhöz szögezik, akit elér. */
	public static class Barkguard extends DarkMonster {
		public Barkguard(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 20;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(90.0, 0.2, 10.0, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
		}

		@Override
		protected void onMeleeHit(LivingEntity target) {
			target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 60, 3), this);
			if (this.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, target.getX(), target.getY(), target.getZ(), 12, 0.4, 0.1, 0.4, 0.0);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("barkguard", "ambient");
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("barkguard", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("barkguard", "death");
		}

		@Override
		protected boolean freezesWhenWatched() {
			return true;
		}
	}

	/** Tüskés lebegő: távolról tüskéket lő, és lebegve tartja a távolságot. */
	public static class SpikedFloater extends DarkMonster implements RangedAttackMob {
		private int shootCooldown = 40;

		public SpikedFloater(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 12;
			this.setNoGravity(true);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(24.0, 0.25, 3.0, 2.0);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
		}

		@Override
		public void tick() {
			super.tick();
			this.setNoGravity(true);
			this.resetFallDistance();
			if (!(this.level() instanceof ServerLevel)) return;
			LivingEntity target = this.getTarget();
			this.getNavigation().stop();
			Vec3 desired;
			if (target != null && target.isAlive()) {
				Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
				if (away.lengthSqr() < 1e-3) away = new Vec3(1, 0, 0);
				desired = target.position().add(away.normalize().scale(8.0)).add(0, 4.0 + Math.sin(this.tickCount * 0.05), 0);
				if (--shootCooldown <= 0 && this.hasLineOfSight(target)) {
					performRangedAttack(target, 1.0F);
					shootCooldown = 30 + this.random.nextInt(20);
				}
				this.getLookControl().setLookAt(target, 30F, 30F);
			} else {
				desired = this.position().add(Math.cos(this.tickCount * 0.02) * 0.5, Math.sin(this.tickCount * 0.04) * 0.3, Math.sin(this.tickCount * 0.02) * 0.5);
			}
			Vec3 motion = this.getDeltaMovement().scale(0.85).add(desired.subtract(this.position()).normalize().scale(0.02));
			if (motion.length() > 0.3) motion = motion.normalize().scale(0.3);
			this.setDeltaMovement(motion);
		}

		@Override
		public void performRangedAttack(LivingEntity target, float power) {
			if (!(this.level() instanceof ServerLevel level)) return;
			Vec3 from = this.position().add(0, 0.6, 0);
			Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from);
			Compat.shootArrow(level, from.add(dir.normalize().scale(0.8)), dir, 1.6F, 4.0F, 4.0);
			level.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.0F, 1.4F);
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("spiked_floater", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("spiked_floater", "death");
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("spiked_floater", "ambient");
		}
	}

	/** Fényfaló: a játékosoktól fél, de a lerakott fényeket felfalja. */
	public static class LightEater extends PathfinderMob {
		private BlockPos meal;

		public LightEater(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.3);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.0, 1.4));
			this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (!(this.level() instanceof ServerLevel level) || this.tickCount % 10 != 0) return;
			if (meal == null || !isFood(level.getBlockState(meal))) {
				meal = null;
				BlockPos me = this.blockPosition();
				for (BlockPos p : BlockPos.betweenClosed(me.offset(-10, -3, -10), me.offset(10, 3, 10))) {
					if (isFood(level.getBlockState(p))) {
						meal = p.immutable();
						break;
					}
				}
			}
			if (meal == null) return;
			if (this.distanceToSqr(Vec3.atCenterOf(meal)) < 4.0) {
				level.destroyBlock(meal, false);
				level.playSound(null, meal, SoundEvents.PLAYER_BURP, SoundSource.HOSTILE, 1.0F, 0.5F);
				level.sendParticles(ParticleTypes.SMOKE, meal.getX() + 0.5, meal.getY() + 0.5, meal.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.01);
				this.heal(4.0F);
				meal = null;
			} else {
				this.getNavigation().moveTo(meal.getX() + 0.5, meal.getY(), meal.getZ() + 0.5, 1.1);
			}
		}

		static boolean isFood(BlockState state) {
			return state.is(DarkBlocks.CRYSTAL_LAMP) || state.is(DarkBlocks.CRYSTAL_LANTERN) || state.is(DarkBlocks.LIGHT_CRYSTAL_BLOCK) || state.is(DarkBlocks.GLOWCAP);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_eater", "ambient");
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("light_eater", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_eater", "death");
		}
	}

	/** Fényvadász: csak azokat üldözi, akiknél fény van; a sötétben járókat békén hagyja. */
	public static class LightHunter extends DarkMonster {
		public LightHunter(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 14;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(40.0, 0.36, 8.0, 4.0);
		}

		@Override
		protected boolean canTarget(LivingEntity target) {
			return target instanceof Player player && holdsLight(player);
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (this.tickCount % 20 == 0 && this.getTarget() instanceof Player player && !holdsLight(player) && this.distanceToSqr(player) > 25.0) {
				this.setTarget(null);
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_hunter", "ambient");
		}

		@Override
		public float getVoicePitch() {
			return 0.5F;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("light_hunter", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("light_hunter", "death");
		}
	}

	/** Visszhang: a nyomodban jár, pontosan ott lép, ahol te léptél, és ha utolér, lecsap. */
	public static class Echo extends DarkMonster {
		private final Deque<Vec3> trail = new ArrayDeque<>();
		private UUID following;

		public Echo(EntityType<? extends Monster> type, Level level) {
			super(type, level);
			this.xpReward = 12;
		}

		public static AttributeSupplier.Builder createAttributes() {
			return monster(30.0, 0.3, 6.0, 0.0);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6));
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (!(this.level() instanceof ServerLevel level)) return;
			Player player = following == null ? null : level.getPlayerByUUID(following);
			if (player == null || !player.isAlive() || player.distanceToSqr(this) > 48 * 48) {
				trail.clear();
				following = null;
				Player near = level.getNearestPlayer(this, 24.0);
				if (near != null && !near.isCreative() && !near.isSpectator()) following = near.getUUID();
				return;
			}
			if (this.tickCount % 2 == 0) trail.addLast(player.position());
			if (trail.size() > 30) {
				Vec3 step = trail.pollFirst();
				this.getNavigation().stop();
				Vec3 d = step.subtract(this.position());
				this.setDeltaMovement(d.scale(0.5).add(0, this.getDeltaMovement().y, 0));
				float yaw = (float) (Math.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
				if (d.horizontalDistanceSqr() > 1e-4) {
					this.setYRot(yaw);
					this.yBodyRot = yaw;
					this.yHeadRot = yaw;
				}
			}
			if (this.distanceToSqr(player) < 2.5 && this.tickCount % 20 == 0) {
				Compat.swing(this);
				Compat.meleeHit(this, player);
			}
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("echo", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("echo", "death");
		}

		@Override
		public float getVoicePitch() {
			return 0.4F;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("echo", "ambient");
		}

		@Override
		protected boolean freezesWhenWatched() {
			return true;
		}
	}

	/** Éji vándor: magas lábú, agancsos lény; szívkővel megszelídíthető és meglovagolható. */
	public static class NightStrider extends PathfinderMob implements net.minecraft.world.entity.PlayerRideableJumping {
		private static final String OWNER = "herobrine_owner:";
		private static final String BAGS = "hb_bags";
		/** Nyeregtáska (ha van): 27 hely, az entitással mentve. */
		private final net.minecraft.world.SimpleContainer bags = new net.minecraft.world.SimpleContainer(27);
		/** Árnyugrás: a lovas ugrás-gombja (kliens és szerver is látja). */
		private float pendingLeap;
		private int leapCooldown;

		public NightStrider(EntityType<? extends PathfinderMob> type, Level level) {
			super(type, level);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.3)
					.add(Attributes.STEP_HEIGHT, 1.1);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 5.0F, 1.0, 1.4, p -> !isTame()));
			this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
			this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		}

		public UUID owner() {
			for (String tag : Compat.tags(this)) {
				if (tag.startsWith(OWNER)) {
					try {
						return UUID.fromString(tag.substring(OWNER.length()));
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
			return null;
		}

		public boolean isTame() {
			return owner() != null;
		}

		public boolean hasBags() {
			return Compat.tags(this).contains(BAGS);
		}

		/** Páncél: a lópáncélok működnek rajta is (vas/arany/gyémánt/netherit). */
		private static double armorFor(ItemStack stack) {
			if (stack.is(net.minecraft.world.item.Items.NETHERITE_HORSE_ARMOR)) return 15;
			if (stack.is(net.minecraft.world.item.Items.DIAMOND_HORSE_ARMOR)) return 11;
			if (stack.is(net.minecraft.world.item.Items.GOLDEN_HORSE_ARMOR)) return 7;
			if (stack.is(net.minecraft.world.item.Items.IRON_HORSE_ARMOR)) return 5;
			if (stack.is(net.minecraft.world.item.Items.LEATHER_HORSE_ARMOR)) return 3;
			return 0;
		}

		private void updateArmor() {
			var armor = this.getAttribute(Attributes.ARMOR);
			if (armor != null) armor.setBaseValue(armorFor(this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY)));
		}

		@Override
		protected InteractionResult mobInteract(Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			boolean owner = player.getUUID().equals(owner());
			if (owner && armorFor(stack) > 0 && this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY).isEmpty()) {
				if (!this.level().isClientSide()) {
					this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.BODY, stack.copyWithCount(1));
					this.setDropChance(net.minecraft.world.entity.EquipmentSlot.BODY, 2.0F);
					if (!player.isCreative()) stack.shrink(1);
					updateArmor();
					this.playSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 0.7F);
				}
				return InteractionResult.SUCCESS;
			}
			if (owner && stack.is(net.minecraft.world.item.Items.CHEST) && !hasBags()) {
				if (!this.level().isClientSide()) {
					this.addTag(BAGS);
					if (!player.isCreative()) stack.shrink(1);
					this.playSound(net.minecraft.sounds.SoundEvents.DONKEY_CHEST, 1.0F, 0.8F);
				}
				return InteractionResult.SUCCESS;
			}
			if (owner && player.isShiftKeyDown() && hasBags()) {
				if (player instanceof ServerPlayer sp) {
					sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
							net.minecraft.world.inventory.ChestMenu.threeRows(id, inventory, bags),
							Component.translatable("entity.herobrine.night_strider.bags")));
				}
				return InteractionResult.SUCCESS;
			}
			if (!isTame() && stack.is(DarkBlocks.HEARTSTONE)) {
				if (this.level() instanceof ServerLevel level) {
					if (!player.isCreative()) stack.shrink(1);
					if (this.random.nextInt(3) == 0) {
						Compat.tags(this).removeIf(t -> t.startsWith(OWNER));
						this.addTag(OWNER + player.getUUID());
						this.setPersistenceRequired();
						level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 2, this.getZ(), 8, 0.5, 0.5, 0.5, 0.0);
						if (player instanceof ServerPlayer sp) {
							Compat.actionBar(sp, Component.translatable("entity.herobrine.night_strider.tamed").withStyle(ChatFormatting.AQUA));
							Achievements.award(sp, "night_rider");
						}
					} else {
						level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 2, this.getZ(), 8, 0.5, 0.5, 0.5, 0.0);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (player.getUUID().equals(owner()) && !player.isShiftKeyDown() && !this.isVehicle()) {
				if (!this.level().isClientSide()) player.startRiding(this);
				return InteractionResult.SUCCESS;
			}
			return super.mobInteract(player, hand);
		}

		@Override
		protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
			super.addAdditionalSaveData(output);
			net.minecraft.world.ContainerHelper.saveAllItems(output, bags.getItems());
		}

		@Override
		protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
			super.readAdditionalSaveData(input);
			net.minecraft.world.ContainerHelper.loadAllItems(input, bags.getItems());
			updateArmor();
		}

		@Override
		protected void dropEquipment(ServerLevel level) {
			super.dropEquipment(level);
			for (ItemStack item : bags.removeAllItems()) this.spawnAtLocation(level, item);
			if (hasBags()) this.spawnAtLocation(level, new ItemStack(net.minecraft.world.item.Items.CHEST));
		}

		// ---- Árnyugrás ----

		@Override
		public void onPlayerJump(int power) {
			if (leapCooldown <= 0 && power > 0) pendingLeap = Math.min(1F, power >= 90 ? 1F : 0.4F + power / 150F);
		}

		@Override
		public boolean canJump() {
			return leapCooldown <= 0;
		}

		@Override
		public void handleStartJump(int power) {
			if (this.level() instanceof ServerLevel level) {
				level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 20, 0.5, 0.6, 0.5, 0.02);
				level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.5, 0.2, 0.5, 0.05);
				this.playSound(hu.kriwdi.herobrine.ModSounds.VANISH, 0.7F, 1.3F);
			}
		}

		@Override
		public void handleStopJump() {
		}

		@Override
		public int getJumpCooldown() {
			return leapCooldown;
		}

		@Override
		public void tick() {
			super.tick();
			if (leapCooldown > 0) leapCooldown--;
		}

		@Override
		public LivingEntity getControllingPassenger() {
			return this.getFirstPassenger() instanceof Player player ? player : null;
		}

		@Override
		protected void tickRidden(Player player, Vec3 input) {
			super.tickRidden(player, input);
			if (pendingLeap > 0 && this.onGround()) {
				// Az árnyékon át előre lendül: hosszú, lapos ugrás.
				Vec3 look = Vec3.directionFromRotation(0, player.getYRot()).scale(1.6 * pendingLeap);
				this.setDeltaMovement(look.x, 0.55 * pendingLeap + 0.2, look.z);
				this.needsSync = true;
				pendingLeap = 0;
				leapCooldown = 60;
			}
			this.setYRot(player.getYRot());
			this.yRotO = this.getYRot();
			this.setXRot(player.getXRot() * 0.5F);
			this.yBodyRot = this.getYRot();
			this.yHeadRot = this.getYRot();
		}

		@Override
		protected Vec3 getRiddenInput(Player player, Vec3 input) {
			float forward = player.zza;
			if (forward < 0) forward *= 0.4F;
			return new Vec3(player.xxa * 0.5F, 0.0, forward);
		}

		@Override
		protected float getRiddenSpeed(Player player) {
			return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.15F;
		}

		@Override
		public boolean removeWhenFarAway(double distance) {
			return !isTame() && distance > 96.0 * 96.0;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("night_strider", "ambient");
		}

		@Override
		public float getVoicePitch() {
			return 0.6F;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return hu.kriwdi.herobrine.ModSounds.dark("night_strider", "hurt");
		}

		@Override
		protected SoundEvent getDeathSound() {
			return hu.kriwdi.herobrine.ModSounds.dark("night_strider", "death");
		}
	}

	private DarkCreatures() {
	}
}
