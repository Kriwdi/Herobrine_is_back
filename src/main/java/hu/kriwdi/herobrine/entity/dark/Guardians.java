package hu.kriwdi.herobrine.entity.dark;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Achievements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * A Sötétség nyolc biom-őrzője. Mindegyik a saját szentélyéből ébred, ha valaki a pecsétjéhez lép,
 * és mindegyik egy őrző-pecsétet hagy maga után: mind a nyolc kell a Sötétség trónterméhez.
 */
public final class Guardians {

	static AttributeSupplier.Builder boss(double health, double speed, double damage, double armor) {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed)
				.add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
	}

	/** Közös: boss-sáv, achievement a legyőzéskor. */
	public abstract static class Guardian extends DarkMonster {
		private final ServerBossEvent bar;
		private final String key;
		protected int cooldownA, cooldownB;

		protected Guardian(EntityType<? extends Monster> type, Level level, String key, BossEvent.BossBarColor color) {
			super(type, level);
			this.key = key;
			this.xpReward = 120;
			this.bar = Compat.bossEvent(Component.translatable("entity.herobrine." + key), color, BossEvent.BossBarOverlay.NOTCHED_10);
			this.setPersistenceRequired();
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (!(this.level() instanceof ServerLevel level)) return;
			if (cooldownA > 0) cooldownA--;
			if (cooldownB > 0) cooldownB--;
			bar.setProgress(this.getHealth() / this.getMaxHealth());
			if (this.tickCount % 20 == 0) {
				Set<ServerPlayer> near = new HashSet<>();
				for (ServerPlayer p : level.players()) {
					if (p.distanceToSqr(this) < 48 * 48 && !p.isSpectator()) near.add(p);
				}
				for (ServerPlayer p : java.util.List.copyOf(bar.getPlayers())) if (!near.contains(p)) bar.removePlayer(p);
				for (ServerPlayer p : near) bar.addPlayer(p);
			}
			LivingEntity target = this.getTarget();
			if (target != null && target.isAlive()) abilities(level, target);
		}

		/** A különleges képességek (a célpont ismeretében). */
		protected abstract void abilities(ServerLevel level, LivingEntity target);

		@Override
		public void die(DamageSource source) {
			super.die(source);
			bar.removeAllPlayers();
			if (this.level() instanceof ServerLevel level) {
				for (ServerPlayer p : level.players()) {
					if (p.distanceToSqr(this) < 64 * 64) {
						Achievements.award(p, "guardian_" + key);
						var haunt = hu.kriwdi.herobrine.haunt.HauntData.get(level.getServer()).player(p.getUUID());
						haunt.found.add("guardian_" + key);
						long beaten = haunt.found.stream().filter(f -> f.startsWith("guardian_")).count();
						if (beaten >= 8) Achievements.award(p, "all_guardians");
						Compat.actionBar(p, Component.translatable("guardian.herobrine.defeated", Component.translatable("entity.herobrine." + key)).withStyle(ChatFormatting.GOLD));
					}
				}
				level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1, this.getZ(), 60, 1.0, 1.5, 1.0, 0.05);
			}
		}

		@Override
		public void remove(Entity.RemovalReason reason) {
			bar.removeAllPlayers();
			super.remove(reason);
		}

		@Override
		public boolean removeWhenFarAway(double distance) {
			return false;
		}

		protected void summonAround(ServerLevel level, EntityType<? extends Mob> type, int count, int max, LivingEntity target) {
			if (level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(20), m -> m.getType() == type).size() >= max) return;
			for (int i = 0; i < count; i++) {
				Mob mob = Compat.create(type, level);
				if (mob == null) continue;
				double a = this.random.nextDouble() * Math.PI * 2;
				Compat.snap(mob, this.getX() + Math.cos(a) * 3, this.getY() + 0.5, this.getZ() + Math.sin(a) * 3, this.random.nextFloat() * 360F, 0F);
				mob.setTarget(target);
				level.addFreshEntity(mob);
				level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
			}
		}

		protected void shockwave(ServerLevel level, double radius, float damage, double push) {
			level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 3, radius * 0.4, 0.2, radius * 0.4, 0.0);
			level.playSound(null, this.blockPosition(), Compat.EXPLODE, SoundSource.HOSTILE, 1.0F, 0.6F);
			for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius), p -> !p.isSpectator() && !p.isCreative())) {
				Compat.hurt(p, level.damageSources().mobAttack(this), damage);
				Vec3 away = p.position().subtract(this.position()).normalize().scale(push);
				p.push(away.x, 0.5, away.z);
				Compat.needsSync(p);
			}
		}
	}

	/** Hamvas Pásztor: árnyfarkasokat terel, a botjával a földre csap. */
	public static class AshShepherd extends Guardian {
		public AshShepherd(EntityType<? extends Monster> type, Level level) {
			super(type, level, "ash_shepherd", BossEvent.BossBarColor.WHITE);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(240.0, 0.26, 10.0, 8.0);
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (cooldownA <= 0) {
				summonAround(level, ModEntities.SHADOW_WOLF, 2, 4, target);
				level.playSound(null, this.blockPosition(), SoundEvents.FOX_SCREECH, SoundSource.HOSTILE, 1.5F, 0.4F);
				cooldownA = 20 * 15;
			}
			if (cooldownB <= 0 && this.distanceToSqr(target) < 25) {
				Compat.swing(this);
				shockwave(level, 5.0, 8.0F, 1.2);
				for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5))) p.addEffect(new MobEffectInstance(Compat.SLOWNESS, 60, 1));
				cooldownB = 20 * 5;
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.HUSK_AMBIENT;
		}

		@Override
		public float getVoicePitch() {
			return 0.4F;
		}
	}

	/** Az Ezerszemű: lebeg; aki ránéz, azt a tekintete sebzi; szemlövedékeket lő és ugrál a térben. */
	public static class ThousandEyed extends Guardian {
		public ThousandEyed(EntityType<? extends Monster> type, Level level) {
			super(type, level, "thousand_eyed", BossEvent.BossBarColor.RED);
			this.setNoGravity(true);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(210.0, 0.25, 6.0, 4.0);
		}

		@Override
		public void tick() {
			super.tick();
			this.setNoGravity(true);
			this.resetFallDistance();
			if (!(this.level() instanceof ServerLevel)) return;
			LivingEntity target = this.getTarget();
			this.getNavigation().stop();
			Vec3 desired = target != null ? target.position().add(this.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(10)).add(0, 5, 0)
					: this.position().add(0, Math.sin(this.tickCount * 0.05) * 0.2, 0);
			Vec3 motion = this.getDeltaMovement().scale(0.85).add(desired.subtract(this.position()).normalize().scale(0.02));
			if (motion.length() > 0.3) motion = motion.normalize().scale(0.3);
			this.setDeltaMovement(motion);
			if (target != null) this.getLookControl().setLookAt(target, 30F, 30F);
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			// A tekintete: aki ránéz, sebződik
			if (this.tickCount % 20 == 0) {
				for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24), p -> !p.isSpectator() && !p.isCreative())) {
					Vec3 to = this.getEyePosition().subtract(p.getEyePosition()).normalize();
					if (p.getViewVector(1.0F).dot(to) > 0.94 && p.hasLineOfSight(this)) {
						Compat.hurt(p, level.damageSources().magic(), 3.0F);
						p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
					}
				}
			}
			if (cooldownA <= 0 && this.hasLineOfSight(target)) {
				Vec3 from = this.getEyePosition();
				Vec3 dir = target.getEyePosition().subtract(from);
				Compat.shootArrow(level, from.add(dir.normalize().scale(1.5)), dir, 1.8F, 2.0F, 5.0);
				level.playSound(null, this.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.HOSTILE, 1.0F, 0.5F);
				cooldownA = 40;
			}
			if (cooldownB <= 0) {
				double a = this.random.nextDouble() * Math.PI * 2;
				Compat.snap(this, target.getX() + Math.cos(a) * 9, target.getY() + 5, target.getZ() + Math.sin(a) * 9, this.getYRot(), 0F);
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1, this.getZ(), 40, 1, 1, 1, 0.1);
				cooldownB = 20 * 12;
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.SLIME_SQUISH;
		}
	}

	/** Üvegkolosszus: a lövedékeket visszaveri, félholtan szilánkokra törik (üvegpókok), és dobbantással lök. */
	public static class GlassColossus extends Guardian {
		private boolean shattered;

		public GlassColossus(EntityType<? extends Monster> type, Level level) {
			super(type, level, "glass_colossus", BossEvent.BossBarColor.PURPLE);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(320.0, 0.22, 14.0, 14.0);
		}

		/** A lövedék visszapattan (a sebzést elnyeli). */
		public boolean reflect(DamageSource source) {
			if (!(source.getDirectEntity() instanceof Projectile projectile) || !(this.level() instanceof ServerLevel level)) return false;
			Entity shooter = projectile.getOwner();
			if (shooter != null) {
				if (shooter instanceof ServerPlayer sp) Achievements.award(sp, "mirror_mirror");
				Vec3 from = this.getEyePosition();
				Compat.shootArrow(level, from, shooter.getEyePosition().subtract(from), 1.8F, 1.0F, 6.0);
			}
			level.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 1.2F);
			return true;
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (!shattered && this.getHealth() < this.getMaxHealth() / 2) {
				shattered = true;
				level.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
				summonAround(level, ModEntities.GLASS_SPIDER, 3, 6, target);
			}
			if (cooldownA <= 0 && this.distanceToSqr(target) < 36) {
				shockwave(level, 6.0, 10.0F, 1.6);
				cooldownA = 20 * 6;
			}
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return SoundEvents.AMETHYST_BLOCK_HIT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.GLASS_BREAK;
		}
	}

	/** A Dobogó Szív: mozdulatlan; minden dobbanása ellök és sebez, piócákat szül. */
	public static class BeatingHeart extends Guardian {
		public BeatingHeart(EntityType<? extends Monster> type, Level level) {
			super(type, level, "beating_heart", BossEvent.BossBarColor.RED);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(260.0, 0.0, 0.0, 6.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
		}

		@Override
		protected void registerGoals() {
			this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
		}

		@Override
		public void aiStep() {
			super.aiStep();
			if (this.level() instanceof ServerLevel level && this.getTarget() == null && this.tickCount % 20 == 0) {
				Player p = level.getNearestPlayer(this, 24.0);
				if (p != null && !p.isCreative() && !p.isSpectator()) this.setTarget(p);
			}
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (this.tickCount % 80 == 0) {
				shockwave(level, 9.0, 6.0F, 1.4);
				for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24))) {
					if (p instanceof ServerPlayer sp) hu.kriwdi.herobrine.haunt.WorldUtil.playTo(sp, ModSounds.HEARTBEAT, 1.5F, 0.6F);
				}
			}
			if (cooldownA <= 0) {
				summonAround(level, ModEntities.HEART_LEECH, 2, 6, target);
				cooldownA = 20 * 10;
			}
		}

		@Override
		public boolean isPushable() {
			return false;
		}
	}

	/** Az Utolsó Király: kardja nehéz; szellempolgárait hívja, és előrelendül a célpontja felé. */
	public static class LastKing extends Guardian {
		public LastKing(EntityType<? extends Monster> type, Level level) {
			super(type, level, "last_king", BossEvent.BossBarColor.YELLOW);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(270.0, 0.28, 13.0, 10.0);
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (cooldownA <= 0) {
				summonAround(level, ModEntities.GHOST_CITIZEN, 3, 6, target);
				cooldownA = 20 * 15;
			}
			double d = this.distanceToSqr(target);
			if (cooldownB <= 0 && d > 36 && d < 256) {
				Vec3 dash = target.position().subtract(this.position()).normalize().scale(1.6);
				this.setDeltaMovement(dash.x, 0.35, dash.z);
				Compat.needsSync(this);
				level.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.6F);
				cooldownB = 20 * 8;
			}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.WITHER_SKELETON_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return SoundEvents.WITHER_SKELETON_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.WITHER_SKELETON_DEATH;
		}
	}

	/** Csontféreg: a homok alá bújik, aztán alulról tör fel, a levegőbe dobva a célpontját. */
	public static class BoneWorm extends Guardian {
		private int burrow;

		public BoneWorm(EntityType<? extends Monster> type, Level level) {
			super(type, level, "bone_worm", BossEvent.BossBarColor.WHITE);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(250.0, 0.3, 11.0, 10.0);
		}

		public boolean burrowed() {
			return burrow > 0;
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (burrow > 0) {
				burrow--;
				this.setInvisible(true);
				this.getNavigation().stop();
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.getX(), target.getY(), target.getZ(), 2, 0.4, 0.0, 0.4, 0.0);
				if (burrow == 0) {
					Compat.snap(this, target.getX(), target.getY(), target.getZ(), this.getYRot(), 0F);
					this.setInvisible(false);
					level.playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0F, 0.5F);
					level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 4, 1, 0.3, 1, 0);
					Compat.hurt(target, level.damageSources().mobAttack(this), 10.0F);
					target.push(0, 1.1, 0);
					Compat.needsSync(target);
				}
				return;
			}
			if (cooldownA <= 0) {
				burrow = 60;
				cooldownA = 20 * 12;
				level.playSound(null, this.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
			}
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return SoundEvents.SKELETON_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.SKELETON_DEATH;
		}
	}

	/** A Mélységi: óriási horgászhal; a csalija magához húz, és elnyeli, akit elér. */
	public static class Abyssal extends Guardian {
		public Abyssal(EntityType<? extends Monster> type, Level level) {
			super(type, level, "abyssal", BossEvent.BossBarColor.BLUE);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(260.0, 0.3, 12.0, 6.0);
		}

		@Override
		public boolean isPushedByFluid() {
			return false;
		}

		@Override
		public void tick() {
			super.tick();
			if (!(this.level() instanceof ServerLevel)) return;
			this.setNoGravity(this.isInWater());
			LivingEntity target = this.getTarget();
			if (this.isInWater() && target != null) {
				Vec3 dir = target.position().add(0, 0.5, 0).subtract(this.position());
				Vec3 motion = this.getDeltaMovement().scale(0.85).add(dir.normalize().scale(0.035));
				if (motion.length() > 0.4) motion = motion.normalize().scale(0.4);
				this.setDeltaMovement(motion);
				float yaw = (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0F;
				this.setYRot(yaw);
				this.yBodyRot = yaw;
				if (this.distanceToSqr(target) < 6 && this.tickCount % 20 == 0) {
					Compat.swing(this);
					Compat.meleeHit(this, target);
				}
			}
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			if (cooldownA <= 0 && this.distanceToSqr(target) < 400) {
				Vec3 pull = this.position().subtract(target.position()).normalize().scale(0.9);
				target.push(pull.x, 0.25, pull.z);
				Compat.needsSync(target);
				level.sendParticles(ParticleTypes.GLOW, target.getX(), target.getY() + 1, target.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
				level.playSound(null, this.blockPosition(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.HOSTILE, 1.5F, 0.5F);
				cooldownA = 20 * 6;
			}
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource source) {
			return SoundEvents.ELDER_GUARDIAN_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ELDER_GUARDIAN_DEATH;
		}
	}

	/** A Hallgatag: csak akkor látod, ha mozogsz; nem ad hangot, és elnémít mindent maga körül. */
	public static class SilentOne extends Guardian {
		public SilentOne(EntityType<? extends Monster> type, Level level) {
			super(type, level, "silent_one", BossEvent.BossBarColor.WHITE);
		}

		public static AttributeSupplier.Builder createAttributes() {
			return boss(230.0, 0.33, 15.0, 6.0);
		}

		@Override
		public boolean isSilent() {
			return true;
		}

		@Override
		protected void abilities(ServerLevel level, LivingEntity target) {
			boolean moving = target.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
			this.setInvisible(!moving && this.hurtTime == 0);
			if (cooldownA <= 0) {
				Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
				Compat.snap(this, behind.x, target.getY(), behind.z, target.getYRot(), 0F);
				cooldownA = 20 * 10;
			}
		}
	}

	/** Közel van-e egy Hallgatag (a kliens elnémítja a hangokat). */
	public static boolean silencing(ServerPlayer player) {
		return !player.level().getEntitiesOfClass(SilentOne.class, player.getBoundingBox().inflate(24.0)).isEmpty();
	}

	/** Zene a kliensnek: 512 = őrző-harc, (fázis << 10) = a Sötétség elleni harc. */
	public static int musicFlags(ServerPlayer player) {
		int flags = 0;
		for (Guardian g : player.level().getEntitiesOfClass(Guardian.class, player.getBoundingBox().inflate(40.0))) {
			if (g.getTarget() != null) flags |= 512;
		}
		for (TheDarkness d : player.level().getEntitiesOfClass(TheDarkness.class, player.getBoundingBox().inflate(48.0))) {
			flags |= Math.min(3, d.phase()) << 10;
			if (d.phase() >= 4) flags |= 262144 | 128;
		}
		return flags;
	}

	private Guardians() {
	}
}
