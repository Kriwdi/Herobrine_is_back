package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.mob.end.EndMobs;
import hu.kriwdi.herobrine.entity.mob.end.NullEntity;
import hu.kriwdi.herobrine.haunt.NullFight;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Null harci alakja: fekete, arctalan, lebeg az ürességben épült aréna fölött. Nem jár, hanem villan.
 * 1. fázis: villanás + ütés (sötétség), üresség-lövedékek, a talaj "törlése" a játékos alatt, glitchek.
 * 2. fázis (66%): a külső szigetek és hidak szétesnek; együtéses klónok; valóságszakadás (beszív, majd kilök).
 * 3. fázis (33%): a korong széle is leomlik; megjelölt oszlopok csapnak le; lebegtetés; üresség-járók.
 */
public class NullBossEntity extends Monster implements HeroMob, Animated {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(NullBossEntity::reset);
	}

	public static final int ANIM_NONE = 0, ANIM_CAST = 1, ANIM_STRIKE = 2, ANIM_TEAR = 3;
	private static final EntityDataAccessor<Integer> ANIM = SynchedEntityData.defineId(NullBossEntity.class, EntityDataSerializers.INT);

	private static NullBossEntity active;

	private final ServerBossEvent bossEvent = Compat.bossEvent(Component.translatable("entity.herobrine.null_boss"),
			BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_12);
	private BlockPos center;
	private int stage = 1;
	private int actionTimer = 60;
	private int meleeTimer = 0;
	private int animTicks;
	private int transitionTicks;
	private final List<BlockPos> columns = new ArrayList<>();
	private int columnDelay;
	private Vec3 tear;
	private int tearTicks;
	private final List<UUID> clones = new ArrayList<>();

	public NullBossEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 120;
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 400.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 11.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.FOLLOW_RANGE, 64.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	public static NullBossEntity active() {
		return active != null && active.isAlive() && !active.isRemoved() ? active : null;
	}

	public int stage() {
		return stage;
	}

	public void setup(ServerLevel level, BlockPos center, int players) {
		this.center = center;
		double health = 520.0 + 200.0 * Math.max(0, players - 1);
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
		this.setHealth((float) health);
		active = this;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ANIM, ANIM_NONE);
	}

	public int getAnim() {
		return this.entityData.get(ANIM);
	}

	private void anim(int anim, int ticks) {
		this.entityData.set(ANIM, anim);
		this.animTicks = ticks;
	}

	@Override
	protected void registerGoals() {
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

	// ---------------- Mesterséges intelligencia ----------------

	private static final String[] GLITCH_NAMES = {"NULL", "N_LL", "nu11", "N\u0337U\u0338L\u0334L", "\u2588\u2588\u2588\u2588", "null.null", "ERR", "?"};

	/** "Rossz" UI: a bossbar felirata időnként szétesik, aztán visszaáll. */
	private void glitchBossBar() {
		if (this.tickCount % 20 != 0) return;
		Component normal = Component.translatable("entity.herobrine.null_boss");
		float roll = this.random.nextFloat();
		if (roll < 0.15F) {
			this.bossEvent.setName(Component.literal(GLITCH_NAMES[this.random.nextInt(GLITCH_NAMES.length)]));
		} else if (roll < 0.25F) {
			this.bossEvent.setName(normal.copy().withStyle(net.minecraft.ChatFormatting.OBFUSCATED));
		} else {
			this.bossEvent.setName(normal);
		}
	}

	private void serverTick(ServerLevel level) {
		if (center == null || !NullFight.active()) {
			// Betöltés után (a harc nem folytatható) vagy ha a harc véget ért: eltűnik.
			vanishOut(level);
			return;
		}
		active = this;
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		glitchBossBar();
		if (animTicks > 0 && --animTicks == 0) this.entityData.set(ANIM, ANIM_NONE);
		if (meleeTimer > 0) meleeTimer--;
		tickColumns(level);
		tickTear(level);
		if (this.tickCount % 3 == 0) {
			level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0.3, 0.7, 0.3, 0.0);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.2, this.getZ(), 2, 0.3, 0.1, 0.3, 0.01);
		}
		if (transitionTicks > 0) {
			tickTransition(level);
			return;
		}
		updateStage(level);

		Player target = nearestTarget(level);
		if (target == null) {
			hover(new Vec3(center.getX() + 0.5, center.getY() + 3, center.getZ() + 0.5), 0.08);
			return;
		}
		this.getLookControl().setLookAt(target, 30F, 30F);
		this.setTarget(target);
		// Lebeg a célpont körül, kicsit fölötte
		double angle = this.tickCount * 0.02;
		Vec3 desired = target.position().add(Math.cos(angle) * 4.0, 2.2 + Math.sin(this.tickCount * 0.1) * 0.4, Math.sin(angle) * 4.0);
		desired = clampToArena(desired);
		hover(desired, 0.06);

		if (meleeTimer == 0 && this.distanceToSqr(target) < 6.0) {
			strike(level, target);
		}
		if (--actionTimer <= 0) {
			special(level, target);
			actionTimer = (stage == 1 ? 90 : stage == 2 ? 70 : 55) + this.random.nextInt(30);
		}
	}

	private void hover(Vec3 desired, double speed) {
		Vec3 diff = desired.subtract(this.position());
		Vec3 motion = diff.length() > 1.0 ? diff.normalize().scale(Math.min(diff.length(), 1.0) * speed * 4) : diff.scale(speed);
		this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(motion.scale(0.4)));
	}

	private Vec3 clampToArena(Vec3 pos) {
		double dx = pos.x - center.getX() - 0.5, dz = pos.z - center.getZ() - 0.5;
		double dist = Math.sqrt(dx * dx + dz * dz);
		double max = NullFight.DISC + 7;
		if (dist > max) {
			dx *= max / dist;
			dz *= max / dist;
		}
		double y = Math.max(center.getY() + 1.5, Math.min(center.getY() + NullFight.TOP_Y + 3, pos.y));
		return new Vec3(center.getX() + 0.5 + dx, y, center.getZ() + 0.5 + dz);
	}

	private Player nearestTarget(ServerLevel level) {
		Player best = null;
		double bestDist = Double.MAX_VALUE;
		for (Player player : level.getEntitiesOfClass(Player.class, new AABB(center).inflate(48.0, 30.0, 48.0),
				p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
			double d = player.distanceToSqr(this);
			if (d < bestDist) {
				bestDist = d;
				best = player;
			}
		}
		return best;
	}

	private void updateStage(ServerLevel level) {
		float ratio = this.getHealth() / this.getMaxHealth();
		int wanted = ratio <= 0.33F ? 3 : ratio <= 0.66F ? 2 : 1;
		if (wanted <= stage) return;
		stage = wanted;
		transitionTicks = 60;
		anim(ANIM_TEAR, 60);
		level.playSound(null, this.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 3.0F, 0.3F);
		level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 2.0F, 0.5F);
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(48.0))) {
			Compat.actionBar(player, Component.translatable("null.herobrine.stage" + stage).withStyle(ChatFormatting.DARK_PURPLE));
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
		}
		if (stage == 2) {
			NullFight.crumble(level, NullFight.DISC + 0.6, 99, 50);
		} else {
			NullFight.crumble(level, NullFight.DISC - 2.4, NullFight.DISC + 0.6, 50);
		}
	}

	private void tickTransition(ServerLevel level) {
		transitionTicks--;
		hover(new Vec3(center.getX() + 0.5, center.getY() + 5, center.getZ() + 0.5), 0.1);
		if (transitionTicks % 4 == 0) {
			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8 + transitionTicks * 0.1;
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX() + Math.cos(a) * 3, this.getY() + 1, this.getZ() + Math.sin(a) * 3, 1, 0, 0, 0, 0.0);
			}
		}
		if (transitionTicks == 0 && stage >= 3) {
			summon(level, ModEntities.VOID_WALKER, 2);
		}
	}

	// ---------------- Támadások ----------------

	private void strike(ServerLevel level, Player target) {
		meleeTimer = 24;
		anim(ANIM_STRIKE, 10);
		Compat.swing(this);
		if (Compat.meleeHit(this, target)) {
			target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
			if (stage >= 2 && this.random.nextInt(3) == 0) {
				Vec3 push = target.position().subtract(this.position()).normalize().scale(1.4);
				target.setDeltaMovement(push.x, 0.5, push.z);
				Compat.needsSync(target);
			}
		}
	}

	private void special(ServerLevel level, Player target) {
		int roll = this.random.nextInt(stage == 1 ? 4 : stage == 2 ? 8 : 10);
		switch (roll) {
			case 0 -> blinkStrike(level, target);
			case 1 -> voidBolts(level, target);
			case 2 -> deleteGround(level, target);
			case 3 -> summon(level, ModEntities.GLITCH, 2 + stage);
			case 4 -> clones(level, target);
			case 5 -> realityTear(level, target);
			case 6 -> markColumns(level);
			case 7 -> mirror(level);
			case 8 -> levitate(level);
			default -> splitIntoClones(level, target);
		}
	}

	private void blinkStrike(ServerLevel level, Player target) {
		Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(1.8));
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1, this.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
		Compat.snap(this, behind.x, target.getY() + 0.3, behind.z, this.getYRot(), 0F);
		level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.3F);
		meleeTimer = 0;
		Scheduler.later(6, () -> {
			if (this.isAlive() && target.isAlive() && this.distanceToSqr(target) < 9.0) strike(level, target);
		});
	}

	private void voidBolts(ServerLevel level, Player target) {
		anim(ANIM_CAST, 20);
		int count = 2 + stage;
		for (int i = 0; i < count; i++) {
			Scheduler.later(i * 6, () -> {
				if (!this.isAlive() || !target.isAlive()) return;
				ShulkerBullet bullet = new ShulkerBullet(level, this, target, Direction.Axis.Y);
				level.addFreshEntity(bullet);
				level.playSound(null, this.blockPosition(), SoundEvents.SHULKER_SHOOT, SoundSource.HOSTILE, 1.0F, 0.4F);
			});
		}
	}

	private void deleteGround(ServerLevel level, Player target) {
		anim(ANIM_CAST, 20);
		level.playSound(null, target.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 1.5F, 1.5F);
		NullFight.delete(level, target.blockPosition().below(), stage >= 3 ? 2 : 1, 30, 80);
		if (target instanceof ServerPlayer player) {
			Compat.actionBar(player, Component.literal("null").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.OBFUSCATED));
		}
	}

	private void summon(ServerLevel level, EntityType<? extends Mob> type, int count) {
		anim(ANIM_CAST, 20);
		for (int i = 0; i < count; i++) {
			double a = this.random.nextDouble() * Math.PI * 2;
			BlockPos spot = EndMobs.safeSpot(level, new Vec3(center.getX() + Math.cos(a) * 10, center.getY() + 1, center.getZ() + Math.sin(a) * 10), 6, 2.5);
			if (spot == null) continue;
			Mob mob = Compat.create(type, level);
			if (mob == null) continue;
			Compat.snap(mob, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, this.random.nextFloat() * 360F, 0F);
			Compat.finalizeSpawn(mob, level, false);
			level.addFreshEntity(mob);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 0.5, mob.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
		}
	}

	private void clones(ServerLevel level, Player target) {
		anim(ANIM_CAST, 20);
		cleanupClones(level);
		for (int i = 0; i < 3; i++) {
			double a = i * Math.PI * 2 / 3 + this.random.nextDouble();
			NullEntity clone = Compat.create(ModEntities.NULL, level);
			if (clone == null) continue;
			Vec3 pos = clampToArena(target.position().add(Math.cos(a) * 5, 1.5, Math.sin(a) * 5));
			Compat.snap(clone, pos.x, pos.y, pos.z, 0F, 0F);
			clone.setNoGravity(true);
			clone.setLife(20 * 12);
			clone.setDecoy();
			level.addFreshEntity(clone);
			clones.add(clone.getUUID());
		}
		// Ő maga is a klónok közé villan
		double a = this.random.nextDouble() * Math.PI * 2;
		Vec3 pos = clampToArena(target.position().add(Math.cos(a) * 5, 1.5, Math.sin(a) * 5));
		Compat.snap(this, pos.x, pos.y, pos.z, this.getYRot(), 0F);
	}

	private void cleanupClones(ServerLevel level) {
		for (UUID id : clones) {
			if (level.getEntity(id) instanceof NullEntity clone) clone.vanish(level);
		}
		clones.clear();
	}

	private void realityTear(ServerLevel level, Player target) {
		anim(ANIM_TEAR, 50);
		tear = clampToArena(target.position().add(0, 1, 0));
		tearTicks = 50;
		level.playSound(null, BlockPos.containing(tear), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 1.5F, 0.5F);
	}

	private void tickTear(ServerLevel level) {
		if (tear == null) return;
		tearTicks--;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, tear.x, tear.y, tear.z, 6, 0.2, 0.6, 0.2, 0.08);
		level.sendParticles(ParticleTypes.SQUID_INK, tear.x, tear.y, tear.z, 2, 0.1, 0.5, 0.1, 0.0);
		for (Player player : level.getEntitiesOfClass(Player.class, new AABB(BlockPos.containing(tear)).inflate(9.0), p -> !p.isSpectator() && !p.isCreative())) {
			Vec3 dir = tear.subtract(player.position());
			double dist = Math.max(1.0, dir.length());
			if (tearTicks > 0) {
				Vec3 pull = dir.normalize().scale(0.09 * Math.min(1.0, 6.0 / dist));
				player.push(pull.x, 0, pull.z);
			} else {
				Vec3 push = dir.normalize().scale(-1.3);
				player.setDeltaMovement(push.x, 0.45, push.z);
				if (dist < 3.0) Compat.hurt(player, level.damageSources().magic(), 6F);
				player.addEffect(new MobEffectInstance(Compat.NAUSEA, 60, 0, false, false));
			}
			Compat.needsSync(player);
		}
		if (tearTicks <= 0) {
			level.sendParticles(ParticleTypes.EXPLOSION, tear.x, tear.y, tear.z, 1, 0, 0, 0, 0);
			level.playSound(null, BlockPos.containing(tear), Compat.EXPLODE, SoundSource.HOSTILE, 1.0F, 0.6F);
			tear = null;
		}
	}

	private void markColumns(ServerLevel level) {
		anim(ANIM_CAST, 30);
		columns.clear();
		for (Player player : level.getEntitiesOfClass(Player.class, new AABB(center).inflate(44.0), p -> !p.isSpectator() && !p.isCreative())) {
			columns.add(player.blockPosition());
		}
		for (int i = 0; i < 4; i++) {
			double a = this.random.nextDouble() * Math.PI * 2, r = this.random.nextDouble() * (NullFight.DISC - 2);
			columns.add(center.offset((int) (Math.cos(a) * r), 1, (int) (Math.sin(a) * r)));
		}
		columnDelay = 30;
	}

	private void tickColumns(ServerLevel level) {
		if (columns.isEmpty()) return;
		columnDelay--;
		for (BlockPos pos : columns) {
			if (columnDelay % 4 == 0) {
				for (int h = 0; h < 6; h++) {
					level.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + h, pos.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0.0);
				}
			}
		}
		if (columnDelay > 0) return;
		for (BlockPos pos : columns) {
			for (int h = 0; h < 10; h++) {
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + h, pos.getZ() + 0.5, 4, 0.2, 0.3, 0.2, 0.05);
			}
			level.sendParticles(ParticleTypes.SQUID_INK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.4, 0.2, 0.4, 0.02);
			for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(1.0, 4.0, 1.0))) {
				Compat.hurt(player, level.damageSources().indirectMagic(this, this), 9F);
			}
		}
		level.playSound(null, center, ModSounds.STATIC, SoundSource.HOSTILE, 2.0F, 0.6F);
		columns.clear();
	}

	/** Tükrözött tér: mindenki a középpontra tükrözött helyén találja magát (ha ott van talaj). */
	private void mirror(ServerLevel level) {
		anim(ANIM_TEAR, 30);
		level.playSound(null, center, ModSounds.STATIC, SoundSource.HOSTILE, 3.0F, 0.4F);
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(48.0), p -> !p.isSpectator() && !p.isCreative())) {
			double mx = 2 * (center.getX() + 0.5) - player.getX(), mz = 2 * (center.getZ() + 0.5) - player.getZ();
			BlockPos below = BlockPos.containing(mx, player.getY() - 0.5, mz);
			if (level.getBlockState(below).isAir() || !level.getBlockState(below.above()).isAir()) continue;
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.3, 0.8, 0.3, 0.1);
			player.teleportTo(mx, player.getY(), mz);
			player.addEffect(new MobEffectInstance(Compat.NAUSEA, 80, 0, false, false));
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false));
			Compat.actionBar(player, Component.literal("llun").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.OBFUSCATED));
		}
	}

	/** Null másolatokra bomlik: négy támadó másolat, ő maga eltűnik egy időre közöttük. */
	private void splitIntoClones(ServerLevel level, Player target) {
		clones(level, target);
		for (int i = 0; i < 2; i++) {
			double a = this.random.nextDouble() * Math.PI * 2;
			NullEntity clone = Compat.create(ModEntities.NULL, level);
			if (clone == null) continue;
			Vec3 pos = clampToArena(target.position().add(Math.cos(a) * 3, 0.5, Math.sin(a) * 3));
			Compat.snap(clone, pos.x, pos.y, pos.z, 0F, 0F);
			clone.setNoGravity(true);
			clone.setLife(20 * 8);
			clone.setDecoy();
			level.addFreshEntity(clone);
			clones.add(clone.getUUID());
		}
		markColumns(level);
	}

	private void levitate(ServerLevel level) {
		anim(ANIM_CAST, 20);
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(44.0), p -> !p.isSpectator() && !p.isCreative())) {
			player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 1));
			Scheduler.later(40, () -> {
				if (player.isAlive()) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 5, 0));
			});
		}
		level.playSound(null, center, SoundEvents.SHULKER_BULLET_HIT, SoundSource.HOSTILE, 2.0F, 0.4F);
	}

	// ---------------- Sebzés, halál ----------------

	private Float filterDamage(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
		if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_EXPLOSION) && !(source.getEntity() instanceof Player)) {
			return null;
		}
		if (source.getEntity() instanceof NullBossEntity || source.getDirectEntity() instanceof ShulkerBullet) return null;
		if (transitionTicks > 0) amount *= 0.3F;
		return Math.min(amount, 30F);
	}

	private void afterHurt(DamageSource source) {
		if (this.random.nextFloat() < 0.18F && source.getEntity() instanceof Player attacker && this.level() instanceof ServerLevel level) {
			// Villan egyet, mint egy hibás kép
			double a = this.random.nextDouble() * Math.PI * 2;
			Vec3 pos = clampToArena(attacker.position().add(Math.cos(a) * 6, 2, Math.sin(a) * 6));
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1, this.getZ(), 20, 0.3, 0.8, 0.3, 0.05);
			Compat.snap(this, pos.x, pos.y, pos.z, this.getYRot(), 0F);
		}
	}

	public void retreat() {
		if (this.level() instanceof ServerLevel level) vanishOut(level);
	}

	private void vanishOut(ServerLevel level) {
		cleanupClones(level);
		this.bossEvent.removeAllPlayers();
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1, this.getZ(), 80, 0.4, 1.0, 0.4, 0.15);
		if (active == this) active = null;
		hu.kriwdi.herobrine.block.TrophyBlock.award(level, this.position(), 64.0, hu.kriwdi.herobrine.ModItems.NULL_TROPHY, "entity.herobrine.null_boss");
		this.discard();
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!(this.level() instanceof ServerLevel level)) return;
		cleanupClones(level);
		this.bossEvent.removeAllPlayers();
		if (active == this) active = null;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1, this.getZ(), 200, 0.6, 1.5, 0.6, 0.3);
		level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1, this.getZ(), 80, 0.5, 1.2, 0.5, 0.05);
		level.playSound(null, this.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 4.0F, 0.2F);
		// A segítők is szétesnek
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(center == null ? this.blockPosition() : center).inflate(40.0),
				m -> m != this && m instanceof HeroMob)) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 0.5, mob.getZ(), 10, 0.2, 0.4, 0.2, 0.05);
			mob.discard();
		}
		NullFight.end(level, true);
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.STATIC;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENDERMAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.STATIC;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	public static void reset() {
		active = null;
	}

	// ---------------- Verziófüggő felülírások ----------------

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		serverTick((ServerLevel) this.level());
	}

	@Override
	public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
		Float filtered = filterDamage(source, amount);
		if (filtered == null) return false;
		boolean hurt = super.hurtServer(hurtLevel, source, filtered);
		if (hurt) afterHurt(source);
		return hurt;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}
}
