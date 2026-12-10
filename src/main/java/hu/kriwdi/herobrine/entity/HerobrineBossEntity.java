package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.Scheduler;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import hu.kriwdi.herobrine.world.Arena;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Herobrine valódi alakja, a kastély tróntermében.
 * Nyitójelenet: felemelkedik a trónja elől, majd lecsap. Három fázis, fázisváltáskor lebeg és üvölt.
 * 1. fázis: villámok, wither koponyák, teleport-roham, lélekláncok.
 * 2. fázis: + klónok, sötétség, leomló mennyezet, lángcsík; megnyílnak a lávakürtők.
 * 3. fázis: + földbe csapás, lökéshullám, padlótörés, fekete eső.
 * A pajzsot összeroppanthatja. Az erőssége a világban lévő játékosok számához igazodik.
 */
public class HerobrineBossEntity extends Monster {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(HerobrineBossEntity::reset);
	}

	/** Animációk (a kliens a karok/test tartását ehhez igazítja). */
	public static final int ANIM_NONE = 0, ANIM_CAST = 1, ANIM_SLAM = 2, ANIM_FLOAT = 3, ANIM_POINT = 4;
	private static final EntityDataAccessor<Integer> ANIM =
			SynchedEntityData.defineId(HerobrineBossEntity.class, EntityDataSerializers.INT);

	private static UUID activeBoss;
	private static ResourceKey<Level> activeLevel;

	private final ServerBossEvent bossEvent = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.herobrine.herobrine_boss"),
			BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos home;
	private int stage = 1;
	private int introTicks = 0;
	private int transitionTicks = 0;
	private int animTicks = 0;
	private int actionTimer = 80;
	private int minionTimer = 300;
	private int cloneTimer = 0;
	private int musicTimer = 0;
	private int aloneTicks = 0;
	private int invulnerableTicks = 0;
	private int attackCooldown = 0;
	private float damageScale = 1.0F;
	private final Set<UUID> participants = new HashSet<>();
	private final List<UUID> clones = new ArrayList<>();
	private final List<BlockPos> pendingStrikes = new ArrayList<>();
	private int strikeDelay;

	public HerobrineBossEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 0;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 600.0)
				.add(Attributes.MOVEMENT_SPEED, 0.34)
				.add(Attributes.ATTACK_DAMAGE, 13.0)
				.add(Attributes.ARMOR, 10.0)
				.add(Attributes.ARMOR_TOUGHNESS, 4.0)
				.add(Attributes.FOLLOW_RANGE, 64.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.STEP_HEIGHT, 1.5);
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

	// ---------------- Állapot ----------------

	public static boolean isFighting(MinecraftServer server) {
		if (activeBoss == null || activeLevel == null) return false;
		ServerLevel level = server.getLevel(activeLevel);
		Entity entity = level == null ? null : level.getEntity(activeBoss);
		if (entity == null || !entity.isAlive()) {
			activeBoss = null;
			activeLevel = null;
			return false;
		}
		return true;
	}

	public static HerobrineBossEntity active(MinecraftServer server) {
		if (!isFighting(server)) return null;
		ServerLevel level = server.getLevel(activeLevel);
		return level != null && level.getEntity(activeBoss) instanceof HerobrineBossEntity boss ? boss : null;
	}

	public static void reset() {
		activeBoss = null;
		activeLevel = null;
	}

	public void setHome(BlockPos home) {
		this.home = home;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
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

	private void serverTick(ServerLevel level) {
		activeBoss = this.getUUID();
		activeLevel = level.dimension();
		if (home == null) {
			home = this.blockPosition();
		}
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		if (animTicks > 0 && --animTicks == 0) {
			this.entityData.set(ANIM, ANIM_NONE);
		}
		if (invulnerableTicks > 0) invulnerableTicks--;
		if (attackCooldown > 0) attackCooldown--;

		if (introTicks > 0) {
			tickIntro(level);
			return;
		}
		if (transitionTicks > 0) {
			tickTransition(level);
			return;
		}
		tickStrikes(level);
		updateStage(level);
		if (this.tickCount % 20 == 0) {
			trackParticipants(level);
		}
		if (stage >= 3 && this.tickCount % 4 == 0) {
			blackRain(level);
		}

		// Az trónteremből nem távozik.
		if (this.distanceToSqr(Vec3.atCenterOf(home)) > 18 * 18) {
			teleportTo(level, home.above());
		}

		Player target = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 40.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
		if (target == null) {
			// Ha mindenki elment: egy idő után visszavonul (a menekülőket üldözni fogja).
			if (++aloneTicks > 20 * 25) {
				retreat(level);
			}
			this.getNavigation().stop();
			return;
		}
		aloneTicks = 0;
		if (target instanceof ServerPlayer serverTarget) participants.add(serverTarget.getUUID());
		this.setTarget(target);
		this.getLookControl().setLookAt(target, 60F, 60F);

		if (--musicTimer <= 0) {
			musicTimer = 20 * 28;
			for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 64 * 64)) {
				WorldUtil.playTo(player, ModSounds.BOSS_THEME, 0.7F, 1.0F);
			}
		}

		// Közelharc
		if (this.tickCount % 5 == 0 && animTicks <= 0) {
			this.getNavigation().moveTo(target, stage == 3 ? 1.35 : 1.15);
		}
		double reach = this.getBbWidth() * 0.5 + 2.2;
		if (this.distanceToSqr(target) < reach * reach && attackCooldown <= 0) {
			attackCooldown = stage == 3 ? 14 : 20;
			melee(level, target);
		}

		// Csatlós hullámok
		if (--minionTimer <= 0) {
			minionTimer = stage == 3 ? 20 * 20 : 20 * 28;
			if (target instanceof ServerPlayer serverTarget && countMinions(level) < 4 + participants.size() * 2) {
				Corruption.summonMinions(level, serverTarget, Math.max(1, Math.round((stage + 1) * Math.min(1.5F, damageScale))));
			}
		}

		// Klónok a 2. fázistól
		if (stage >= 2 && --cloneTimer <= 0) {
			cloneTimer = 20 * 40;
			spawnClones(level, target);
		}

		// Különleges támadások
		if (--actionTimer <= 0) {
			actionTimer = (stage == 3 ? 45 : stage == 2 ? 60 : 75) + this.random.nextInt(30);
			specialAttack(level, target);
		}
	}

	private void melee(ServerLevel level, Player target) {
		Compat.swing(this);
		// Pajzstörés: a 2. fázistól eséllyel összeroppantja a játékos pajzsát.
		if (target.isBlocking() && (stage >= 2 ? 0.35F : 0.12F) > this.random.nextFloat()) {
			crushShield(level, target);
		}
		if (Compat.meleeHit(this, target)) {
			target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
			level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
		}
	}

	/** Összeroppantja a játékos kezében lévő pajzsot: a pajzs megsemmisül. */
	public static void crushShield(ServerLevel level, Player target) {
		InteractionHand hand = target.getUsedItemHand();
		ItemStack shield = target.getItemInHand(hand);
		if (!shield.is(Items.SHIELD)) {
			hand = target.getOffhandItem().is(Items.SHIELD) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
			shield = target.getItemInHand(hand);
			if (!shield.is(Items.SHIELD)) return;
		}
		target.stopUsingItem();
		target.setItemInHand(hand, ItemStack.EMPTY);
		level.playSound(null, target.blockPosition(), Compat.SHIELD_BREAK, SoundSource.PLAYERS, 1.5F, 0.6F);
		level.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.5F);
		level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 30, 0.4, 0.4, 0.4, 0.3);
		if (target instanceof ServerPlayer player) {
			Compat.actionBar(player, Component.translatable("boss.herobrine.shield").withStyle(ChatFormatting.RED));
		}
	}

	private void specialAttack(ServerLevel level, Player target) {
		int options = stage == 1 ? 4 : stage == 2 ? 7 : 10;
		switch (this.random.nextInt(options)) {
			case 0 -> teleportDash(level, target);
			case 1 -> lightningVolley(level, target);
			case 2 -> skullVolley(level, target);
			case 3 -> soulChains(level, target);
			case 4 -> darknessWave(level);
			case 5 -> ceilingCollapse(level);
			case 6 -> flameLine(level, target);
			case 7 -> groundSlam(level);
			case 8 -> shatterFloor(level, target);
			default -> shockwave(level);
		}
	}

	// ---------------- Nyitójelenet és fázisváltás ----------------

	private void tickIntro(ServerLevel level) {
		introTicks--;
		this.getNavigation().stop();
		this.setDeltaMovement(0, introTicks > 40 ? 0.035 : 0, 0);
		if (introTicks % 5 == 0) {
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.2, this.getZ(), 12, 0.5, 0.1, 0.5, 0.02);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 6, 0.6, 1, 0.6, 0.01);
		}
		if (introTicks == 70 || introTicks == 50) {
			for (int i = 0; i < 2; i++) visualBolt(level, home.offset(this.random.nextInt(17) - 8, 0, this.random.nextInt(17) - 8));
		}
		if (introTicks == 40) {
			for (ServerPlayer player : nearbyPlayers(level, 40)) {
				player.connection.send(new ClientboundSetTitleTextPacket(
						Component.translatable("boss.herobrine.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
				player.connection.send(new ClientboundSetSubtitleTextPacket(
						Component.translatable("boss.herobrine.subtitle").withStyle(ChatFormatting.GRAY)));
				WorldUtil.playTo(player, ModSounds.BOSS_LAUGH, 1.0F, 0.85F);
			}
		}
		if (introTicks == 0) {
			// Lecsap: lökéshullám sebzés nélkül, kezdődik a harc.
			this.setNoGravity(false);
			this.setDeltaMovement(0, -1.5, 0);
			anim(ANIM_SLAM, 15);
			level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 10, 3, 0.2, 3, 0.1);
			level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 2.0F, 0.7F);
			for (ServerPlayer player : nearbyPlayers(level, 14)) {
				Vec3 push = player.position().subtract(this.position()).normalize().scale(0.9);
				player.setDeltaMovement(push.x, 0.4, push.z);
				Compat.needsSync(player);
			}
			for (ServerPlayer player : nearbyPlayers(level, 32)) participants.add(player.getUUID());
		}
	}

	private void tickTransition(ServerLevel level) {
		transitionTicks--;
		this.getNavigation().stop();
		this.setDeltaMovement(0, transitionTicks > 30 ? 0.06 : 0, 0);
		if (transitionTicks % 4 == 0) {
			level.sendParticles(stage == 2 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.SOUL, this.getX(), this.getY() + 1, this.getZ(),
					25, 1.2, 1.2, 1.2, 0.08);
		}
		if (transitionTicks == 0) {
			this.setNoGravity(false);
			shockwave(level);
			if (stage == 2) openLavaVents(level);
		}
	}

	private void updateStage(ServerLevel level) {
		float ratio = this.getHealth() / this.getMaxHealth();
		int newStage = ratio > 0.66F ? 1 : ratio > 0.33F ? 2 : 3;
		if (newStage <= stage) return;
		stage = newStage;
		invulnerableTicks = 70;
		transitionTicks = 60;
		cloneTimer = 80;
		this.setNoGravity(true);
		anim(ANIM_FLOAT, 60);
		this.bossEvent.setColor(stage == 2 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.WHITE);
		cleanupClones(level);
		for (ServerPlayer player : nearbyPlayers(level, 64)) {
			WorldUtil.playTo(player, ModSounds.BOSS_ROAR, 1.0F, 0.8F);
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine.stage" + stage).withStyle(ChatFormatting.DARK_RED)));
		}
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 60, 1, 1.5, 1, 0.05);
	}

	/** 2. fázis: a keleti fal lávakürtői megnyílnak, lávafolyam a csatornába. */
	private void openLavaVents(ServerLevel level) {
		HauntData data = HauntData.get(level.getServer());
		if (!data.hasArena) return;
		BlockPos o = Arena.origin(data);
		for (int z : new int[]{-24, -16, -8}) {
			BlockPos vent = o.offset(13, 30, z);
			level.setBlock(vent, Blocks.LAVA.defaultBlockState(), 3);
		}
		level.playSound(null, home, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 3.0F, 0.6F);
		level.playSound(null, home, ModSounds.RUMBLE, SoundSource.BLOCKS, 2.0F, 0.7F);
	}

	/** 3. fázis: fekete eső hull a teremben. */
	private void blackRain(ServerLevel level) {
		for (ServerPlayer player : nearbyPlayers(level, 24)) {
			Compat.particlesTo(level, player, ParticleTypes.SQUID_INK, player.getX(), player.getY() + 6, player.getZ(),
					8, 6, 1, 6, 0.0);
			Compat.particlesTo(level, player, ParticleTypes.ASH, player.getX(), player.getY() + 4, player.getZ(),
					30, 8, 3, 8, 0.0);
		}
	}

	// ---------------- Támadások ----------------

	private void teleportBehind(ServerLevel level, Player target) {
		Vec3 look = target.getLookAngle();
		Vec3 pos = target.position().subtract(look.x * 3, 0, look.z * 3);
		teleportTo(level, BlockPos.containing(pos));
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_LAUGH, SoundSource.HOSTILE, 1.5F, 1.0F);
	}

	/** Teleport-roham: három gyors ugrás a játékos körül, utána csapás. */
	private void teleportDash(ServerLevel level, Player target) {
		anim(ANIM_CAST, 20);
		for (int i = 0; i < 3; i++) {
			final int step = i;
			Scheduler.later(6 * (i + 1), () -> {
				if (!this.isAlive() || !target.isAlive()) return;
				double angle = this.random.nextDouble() * Math.PI * 2;
				double dist = step == 2 ? 1.6 : 4.5;
				BlockPos pos = BlockPos.containing(target.getX() + Math.cos(angle) * dist, target.getY(), target.getZ() + Math.sin(angle) * dist);
				teleportTo(level, pos);
				if (step == 2) {
					this.getLookControl().setLookAt(target);
					melee(level, target);
				}
			});
		}
	}

	/** Villámok: előbb füst jelzi a helyüket, fél másodperc múlva csapnak le. */
	private void lightningVolley(ServerLevel level, Player target) {
		anim(ANIM_CAST, 20);
		int count = stage + 2;
		for (int i = 0; i < count; i++) {
			BlockPos pos = i == 0 ? target.blockPosition()
					: target.blockPosition().offset(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4);
			pendingStrikes.add(pos);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 15, 0.4, 0.1, 0.4, 0.01);
		}
		strikeDelay = 14;
		level.playSound(null, target.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 1.0F, 0.6F);
	}

	private void tickStrikes(ServerLevel level) {
		if (pendingStrikes.isEmpty() || --strikeDelay > 0) return;
		for (BlockPos pos : pendingStrikes) {
			LightningBolt bolt = Compat.lightning(level);
			if (bolt != null) {
				Compat.snap(bolt, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
				level.addFreshEntity(bolt);
			}
		}
		pendingStrikes.clear();
	}

	private void visualBolt(ServerLevel level, BlockPos pos) {
		LightningBolt bolt = Compat.lightning(level);
		if (bolt == null) return;
		Compat.snap(bolt, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		bolt.setVisualOnly(true);
		level.addFreshEntity(bolt);
	}

	private void skullVolley(ServerLevel level, Player target) {
		anim(ANIM_POINT, 15);
		int count = stage + 1;
		for (int i = 0; i < count; i++) {
			Vec3 dir = new Vec3(target.getX() - this.getX(), target.getEyeY() - this.getEyeY(), target.getZ() - this.getZ())
					.normalize()
					.add(this.random.nextGaussian() * 0.08, this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.08);
			Compat.shootWitherSkull(level, this, dir, stage >= 2 && this.random.nextBoolean());
		}
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.2F, 1.1F);
	}

	/** Lélekláncok: maga felé rántja a játékost. */
	private void soulChains(ServerLevel level, Player target) {
		anim(ANIM_POINT, 20);
		Vec3 from = this.getEyePosition();
		Vec3 to = target.position().add(0, 1, 0);
		Vec3 step = to.subtract(from).scale(1 / 16.0);
		for (int i = 0; i <= 16; i++) {
			Vec3 p = from.add(step.scale(i));
			level.sendParticles(ParticleTypes.SCULK_SOUL, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
		}
		Vec3 pull = this.position().subtract(target.position()).normalize().scale(1.3);
		target.setDeltaMovement(pull.x, 0.35, pull.z);
		Compat.needsSync(target);
		target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 50, 1), this);
		level.playSound(null, target.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
		level.playSound(null, this.blockPosition(), ModSounds.WHISPER, SoundSource.HOSTILE, 1.5F, 0.6F);
	}

	private void darknessWave(ServerLevel level) {
		anim(ANIM_CAST, 20);
		for (ServerPlayer player : nearbyPlayers(level, 32)) {
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0), this);
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 0), this);
			WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.8F);
		}
		level.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1, this.getZ(), 80, 4, 1, 4, 0.05);
	}

	/** Leomló mennyezet: a játékosok fölött kövek zuhannak le (előtte por pereg). */
	private void ceilingCollapse(ServerLevel level) {
		anim(ANIM_CAST, 25);
		level.playSound(null, this.blockPosition(), ModSounds.RUMBLE, SoundSource.HOSTILE, 2.0F, 0.6F);
		for (ServerPlayer player : nearbyPlayers(level, 22)) {
			for (int i = 0; i < 3 + stage; i++) {
				BlockPos ground = player.blockPosition().offset(i == 0 ? 0 : this.random.nextInt(7) - 3, 0, i == 0 ? 0 : this.random.nextInt(7) - 3);
				BlockPos drop = ground.above(7);
				level.sendParticles(ParticleTypes.FALLING_OBSIDIAN_TEAR, drop.getX() + 0.5, drop.getY(), drop.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.0);
				level.sendParticles(ParticleTypes.SMOKE, ground.getX() + 0.5, ground.getY() + 0.1, ground.getZ() + 0.5, 8, 0.3, 0.0, 0.3, 0.0);
				Scheduler.later(22, () -> {
					if (!level.isEmptyBlock(drop)) return;
					BlockState rock = this.random.nextBoolean() ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
					FallingBlockEntity block = FallingBlockEntity.fall(level, drop, rock);
					block.setHurtsEntities(2.0F, 12);
					block.disableDrop();
				});
			}
		}
	}

	/** Lángcsík: tűzfal fut végig a padlón a játékos felé. */
	private void flameLine(ServerLevel level, Player target) {
		anim(ANIM_POINT, 20);
		Vec3 start = this.position();
		Vec3 dir = new Vec3(target.getX() - start.x, 0, target.getZ() - start.z).normalize();
		for (int line = -1; line <= 1; line++) {
			Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(line * 1.5);
			for (int i = 1; i <= 14; i++) {
				final Vec3 point = start.add(dir.scale(i)).add(side.scale(i / 7.0));
				Scheduler.later(i, () -> {
					level.sendParticles(ParticleTypes.FLAME, point.x, point.y + 0.3, point.z, 8, 0.25, 0.2, 0.25, 0.02);
					for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(0.8, 1.5, 0.8),
							e -> e instanceof Player)) {
						victim.igniteForSeconds(5);
						Compat.hurt(victim, this.damageSources().mobAttack(this), 5.0F * damageScale);
					}
				});
			}
		}
		level.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.5F);
	}

	/** Földbe csapás: felugrik, majd lecsap; a földön állókat megrázza. */
	private void groundSlam(ServerLevel level) {
		anim(ANIM_SLAM, 30);
		this.setDeltaMovement(0, 1.1, 0);
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_GROWL, SoundSource.HOSTILE, 2.0F, 0.6F);
		Scheduler.later(16, () -> {
			if (!this.isAlive()) return;
			this.setDeltaMovement(0, -2.0, 0);
			Scheduler.later(4, () -> {
				level.playSound(null, this.blockPosition(), Compat.EXPLODE, SoundSource.HOSTILE, 2.0F, 0.5F);
				for (int r = 2; r <= 10; r += 2) {
					final int radius = r;
					Scheduler.later(r / 2, () -> {
						for (int a = 0; a < 24; a++) {
							double angle = a * Math.PI / 12;
							level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(angle) * radius, this.getY() + 0.2,
									this.getZ() + Math.sin(angle) * radius, 1, 0, 0.05, 0, 0.0);
						}
					});
				}
				for (ServerPlayer player : nearbyPlayers(level, 10)) {
					if (!player.onGround()) continue; // aki felugrott, megúszta
					Compat.hurt(player, this.damageSources().mobAttack(this), 10.0F * damageScale);
					Vec3 push = player.position().subtract(this.position()).normalize().scale(1.0);
					player.setDeltaMovement(push.x, 0.6, push.z);
					Compat.needsSync(player);
				}
			});
		});
	}

	/** A padló beszakad a játékos körül. */
	private void shatterFloor(ServerLevel level, Player target) {
		anim(ANIM_SLAM, 15);
		BlockPos center = target.blockPosition().below();
		level.sendParticles(ParticleTypes.LAVA, center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5, 20, 2, 0.2, 2, 0.1);
		for (int i = 0; i < 7; i++) {
			BlockPos pos = center.offset(this.random.nextInt(7) - 3, 0, this.random.nextInt(7) - 3);
			if (home != null && pos.distSqr(home) < 9) continue; // az oltár marad
			if (!level.getBlockState(pos).isAir() && level.getBlockState(pos).getDestroySpeed(level, pos) >= 0) {
				level.destroyBlock(pos, false);
			}
		}
		level.playSound(null, center, ModSounds.RUMBLE, SoundSource.HOSTILE, 1.5F, 0.7F);
	}

	/** Lökéshullám, ami a levegőbe repít. */
	private void shockwave(ServerLevel level) {
		anim(ANIM_CAST, 15);
		for (ServerPlayer player : nearbyPlayers(level, 14)) {
			Vec3 push = player.position().subtract(this.position()).normalize().scale(1.6);
			player.setDeltaMovement(push.x, 1.1, push.z);
			Compat.needsSync(player);
			player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 0), this);
		}
		level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 12, 3, 0.3, 3, 0.1);
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.8F, 0.75F);
	}

	private void spawnClones(ServerLevel level, Player target) {
		cleanupClones(level);
		if (!(target instanceof ServerPlayer serverTarget)) return;
		anim(ANIM_CAST, 20);
		int count = stage == 3 ? 4 : 3;
		for (int i = 0; i < count; i++) {
			BlockPos pos = WorldUtil.findStandPos(level, serverTarget, 5, 12, false, false);
			if (pos == null) continue;
			HerobrineEntity clone = Compat.create(ModEntities.HEROBRINE, level);
			if (clone == null) continue;
			Compat.snap(clone, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
			clone.setup(serverTarget, HerobrineEntity.Mode.ATTACK, Phase.HUNT, 20 * 30);
			clone.setDecoy(true);
			level.addFreshEntity(clone);
			clones.add(clone.getUUID());
		}
		// Ő maga is elvegyül köztük.
		BlockPos hide = WorldUtil.findStandPos(level, serverTarget, 6, 12, false, false);
		if (hide != null) {
			teleportTo(level, hide);
		}
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_LAUGH, SoundSource.HOSTILE, 1.8F, 0.9F);
	}

	private int aliveClones(ServerLevel level) {
		clones.removeIf(id -> {
			Entity entity = level.getEntity(id);
			return entity == null || !entity.isAlive();
		});
		return clones.size();
	}

	private void cleanupClones(ServerLevel level) {
		for (UUID id : clones) {
			if (level.getEntity(id) instanceof HerobrineEntity clone) {
				clone.vanish();
			}
		}
		clones.clear();
	}

	private int countMinions(ServerLevel level) {
		return level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, this.getBoundingBox().inflate(32),
				mob -> Compat.tags(mob).contains(Corruption.TAG_CORRUPT)).size();
	}

	private void teleportTo(ServerLevel level, BlockPos pos) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 25, 0.4, 1, 0.4, 0.02);
		this.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 25, 0.4, 1, 0.4, 0.02);
	}

	private List<ServerPlayer> nearbyPlayers(ServerLevel level, double radius) {
		return level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(this) < radius * radius);
	}

	// ---------------- Menekülés és halál a harcban ----------------

	/** Aki elhagyja a harcot, azt Herobrine teljes erővel üldözi. */
	private void trackParticipants(ServerLevel level) {
		MinecraftServer server = level.getServer();
		HauntData data = HauntData.get(server);
		participants.removeIf(id -> {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null) return false; // kilépett: visszatérve folytatódik
			if (!player.isAlive()) return true;
			boolean away = player.level() != level || player.distanceToSqr(Vec3.atCenterOf(home)) > 56 * 56;
			if (!away) return false;
			PlayerHaunt haunt = data.player(id);
			haunt.setLevel(PlayerHaunt.MAX);
			haunt.angry = true;
			haunt.appeased = false;
			haunt.huntUntil = server.overworld().getGameTime() + 20L * 60 * 8;
			data.setDirty();
			player.connection.send(new ClientboundSetTitleTextPacket(
					Component.translatable("boss.herobrine.fled").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine.fled_sub").withStyle(ChatFormatting.GRAY)));
			WorldUtil.playTo(player, ModSounds.BOSS_LAUGH, 1.0F, 0.7F);
			return true;
		});
	}

	/** Egy résztvevő meghalt a harcban: neki a düh kb. 20-ra esik vissza. */
	public static void onPlayerDeath(ServerPlayer player) {
		HerobrineBossEntity boss = active(player.level().getServer());
		if (boss == null || !boss.participants.remove(player.getUUID())) return;
		HauntData data = HauntData.get(player.level().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.setLevel(20F);
		haunt.angry = false;
		haunt.huntUntil = 0L;
		data.setDirty();
	}

	/** Mindenki elment: Herobrine visszavonul (a harc újraindítható az oltárral). */
	private void retreat(ServerLevel level) {
		cleanupClones(level);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 60, 0.6, 1.2, 0.6, 0.03);
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_LAUGH, SoundSource.HOSTILE, 2.0F, 0.6F);
		this.bossEvent.removeAllPlayers();
		activeBoss = null;
		activeLevel = null;
		this.discard();
	}

	// ---------------- Sebzés ----------------

	/** Közös sebzés-szűrés; null = nem sebződik, különben a módosított érték. */
	private Float filterDamage(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return amount;
		}
		if (introTicks > 0 || transitionTicks > 0 || invulnerableTicks > 0
				|| source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypeTags.IS_FIRE)
				|| source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_FALL)
				|| source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.WITHER_IMMUNE_TO)) {
			return null;
		}
		if (source.getDirectEntity() instanceof Projectile) {
			amount *= 0.5F;
		}
		if (this.level() instanceof ServerLevel level && aliveClones(level) >= 2) {
			amount *= 0.5F;
		}
		if (source.getEntity() instanceof ServerPlayer player) {
			participants.add(player.getUUID());
		}
		return Math.min(amount, 40F);
	}

	private void afterHurt(DamageSource source) {
		if (this.random.nextFloat() < 0.15F && source.getEntity() instanceof Player attacker
				&& this.level() instanceof ServerLevel level) {
			teleportBehind(level, attacker);
		}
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
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.BOSS_HURT;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.BOSS_GROWL;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 140;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.BOSS_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	// ---------------- Halál és jutalom ----------------

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!(this.level() instanceof ServerLevel level)) return;
		cleanupClones(level);
		this.bossEvent.removeAllPlayers();
		activeBoss = null;
		activeLevel = null;

		HauntData data = HauntData.get(level.getServer());
		boolean firstKill = data.bossKills == 0;
		data.bossKills++;
		data.bossDefeated = true;
		hu.kriwdi.herobrine.haunt.NullPresence.awaken(level, data);
		// A kastély összes szolgája vele hal (az elveszett lelkek pedig kiszabadulnak)
		if (data.hasArena) {
			for (net.minecraft.world.entity.Mob mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
					hu.kriwdi.herobrine.world.Arena.bounds(data).inflate(8.0), m -> m != this && m.isAlive()
							&& (m instanceof hu.kriwdi.herobrine.entity.HeroMob || hu.kriwdi.herobrine.corruption.Corruption.hasWhiteEyes(m)
							|| m.getType() == Compat.vanillaEntity("wither_skeleton")))) {
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, mob.getX(), mob.getY() + 1, mob.getZ(), 12, 0.3, 0.6, 0.3, 0.05);
				if (mob instanceof hu.kriwdi.herobrine.entity.mob.LostSoulEntity) {
					mob.discard();
				} else {
					Compat.hurt(mob, level.damageSources().magic(), 10000F);
				}
			}
		}
		for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			haunt.setLevel(0F);
			haunt.angry = false;
			haunt.huntUntil = 0L;
			player.connection.send(new ClientboundSetTitleTextPacket(
					Component.translatable("boss.herobrine.defeated").withStyle(ChatFormatting.GOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine.defeated_sub").withStyle(ChatFormatting.GRAY)));
		}
		data.setDirty();

		// Jutalmak (ezek nem craftolhatók)
		Compat.drop(this, new ItemStack(ModItems.HEROBRINE_HEART));
		Compat.drop(this, new ItemStack(ModItems.HEROBRINE_RELIC));
		Compat.drop(this, new ItemStack(ModItems.HEROBRINE_HEAD));
		hu.kriwdi.herobrine.block.TrophyBlock.award(level, this.position(), 64.0, ModItems.HEROBRINE_TROPHY, "entity.herobrine.herobrine_boss");
		// New Game+ jutalma: a Shadow Blade ritka színváltozata.
		if (data.bossKills >= 2) {
			String[] variants = {"crimson", "pale", "void"};
			String variant = variants[Math.min(variants.length - 1, this.random.nextInt(Math.min(variants.length, data.bossKills - 1)))];
			ItemStack blade = new ItemStack(ModItems.SHADOW_BLADE);
			blade.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA,
					new net.minecraft.world.item.component.CustomModelData(java.util.List.of(), java.util.List.of(), java.util.List.of(variant), java.util.List.of()));
			blade.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
					Component.translatable("item.herobrine.shadow_blade." + variant).withStyle(ChatFormatting.LIGHT_PURPLE));
			Compat.drop(this, blade);
		}
		if (firstKill) {
			Compat.drop(this, new ItemStack(ModItems.SHADOW_BLADE));
			Compat.drop(this, new ItemStack(ModItems.THUNDER_STAFF));
		} else {
			Compat.drop(this, new ItemStack(this.random.nextBoolean() ? ModItems.SHADOW_BLADE : ModItems.THUNDER_STAFF));
		}
		if (firstKill || this.random.nextFloat() < 0.35F) {
			Compat.drop(this, new ItemStack(ModItems.WHITE_EYE));
		}
		Compat.drop(this, new ItemStack(Items.NETHER_STAR, 2));
		Compat.drop(this, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1 + this.random.nextInt(2)));
		ExperienceOrb.award(level, this.position(), 2500);

		// Haláljelenet: fénycsóvák, villámok, majd a kastély összeomlik.
		Vec3 at = this.position();
		for (int t = 0; t < 60; t += 5) {
			final int tick = t;
			Scheduler.later(t, () -> {
				level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1.5, at.z, 40, 0.3, 3, 0.3, 0.15);
				level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1, at.z, 20, 2, 2, 2, 0.05);
				if (tick % 15 == 0) visualBolt(level, BlockPos.containing(at).offset(this.random.nextInt(11) - 5, 0, this.random.nextInt(11) - 5));
			});
		}
		Scheduler.later(70, () -> {
			HauntData fresh = HauntData.get(level.getServer());
			if (fresh.hasArena && fresh.arenaBuilt && level.dimension() == Level.NETHER
					&& Arena.bounds(fresh).contains(at)) {
				Arena.collapse(level, fresh);
			}
		});
	}

	/** Boss indítása az oltáron. Az erőssége a világban lévő játékosok számától függ. */
	public static boolean summon(ServerLevel level, BlockPos altar) {
		if (isFighting(level.getServer())) return false;
		HerobrineBossEntity boss = Compat.create(ModEntities.HEROBRINE_BOSS, level);
		if (boss == null) return false;
		BlockPos spawn = altar.north(9).above();
		Compat.snap(boss, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0F, 0F);
		boss.setHome(altar);

		int players = 0;
		for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
			if (!player.isSpectator()) players++;
		}
		players = Math.max(1, players);
		float scale = Math.min(2.2F, 0.65F + 0.3F * (players - 1));
		float health = (float) HerobrineConfig.get().bossHealth * scale;
		var maxHealth = boss.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) maxHealth.setBaseValue(health);
		var damage = boss.getAttribute(Attributes.ATTACK_DAMAGE);
		if (damage != null) damage.setBaseValue(damage.getBaseValue() * (players == 1 ? 0.8 : Math.min(1.4, 0.9 + 0.1 * players)));
		boss.damageScale = players == 1 ? 0.8F : Math.min(1.4F, 0.9F + 0.1F * players);
		// New Game+: minden korábbi győzelem után erősebb (legfeljebb 5 szintig).
		int ngPlus = Math.min(5, hu.kriwdi.herobrine.haunt.HauntData.get(level.getServer()).bossKills);
		if (ngPlus > 0) {
			health *= 1F + 0.25F * ngPlus;
			if (maxHealth != null) maxHealth.setBaseValue(health);
			boss.damageScale *= 1F + 0.12F * ngPlus;
			for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
				Compat.actionBar(player, Component.translatable("boss.herobrine.ngplus", ngPlus).withStyle(ChatFormatting.DARK_RED));
			}
		}
		boss.setHealth(health);
		boss.introTicks = 100;
		boss.setNoGravity(true);
		boss.anim(ANIM_FLOAT, 100);
		if (!level.addFreshEntity(boss)) return false;
		activeBoss = boss.getUUID();
		activeLevel = level.dimension();

		for (int i = 0; i < 4; i++) {
			double angle = i * Math.PI / 2;
			boss.visualBolt(level, BlockPos.containing(spawn.getX() + 0.5 + Math.cos(angle) * 3, spawn.getY(), spawn.getZ() + 0.5 + Math.sin(angle) * 3));
		}
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(altar)) < 64 * 64)) {
			player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
			WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.7F);
		}
		level.setBlock(altar.above(), Blocks.AIR.defaultBlockState(), 3);
		return true;
	}

	public static AABB arenaBox(BlockPos center) {
		return new AABB(center).inflate(30);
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
		filtered = hu.kriwdi.herobrine.haunt.Coop.flank(hurtLevel, this, source, filtered);
		boolean hurt = super.hurtServer(hurtLevel, source, filtered);
		if (hurt) afterHurt(source);
		return hurt;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) {
		super.addAdditionalSaveData(tag);
		if (home != null) {
			tag.putInt("HomeX", home.getX());
			tag.putInt("HomeY", home.getY());
			tag.putInt("HomeZ", home.getZ());
		}
		tag.putInt("Stage", stage);
		tag.putFloat("DamageScale", damageScale);
	}

	@Override
	protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) {
		super.readAdditionalSaveData(tag);
		if (tag.getInt("HomeX").isPresent()) {
			home = new BlockPos(tag.getIntOr("HomeX", 0), tag.getIntOr("HomeY", 0), tag.getIntOr("HomeZ", 0));
		}
		stage = Math.max(1, tag.getIntOr("Stage", 1));
		damageScale = tag.getFloatOr("DamageScale", 1.0F);
		if (this.hasCustomName()) {
			this.bossEvent.setName(this.getDisplayName());
		}
	}
}
