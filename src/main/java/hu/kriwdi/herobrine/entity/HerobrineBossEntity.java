package hu.kriwdi.herobrine.entity;

import net.minecraft.world.entity.EntityTypes;
import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Herobrine valódi alakja, a Nether arénában. Sokkal erősebb az Ender sárkánynál.
 * 1. fázis: villámok, wither koponyák, teleportálás, csatlós hullámok.
 * 2. fázis: klónok (amíg élnek, alig sebezhető), sötétség-hullámok.
 * 3. fázis: düh: gyorsabb, rombolja az arénát, a levegőbe repíti a játékosokat.
 */
public class HerobrineBossEntity extends Monster {
	private static UUID activeBoss;
	private static ResourceKey<Level> activeLevel;

	private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), Component.translatable("entity.herobrine_visszateres.herobrine_boss"),
			BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos home;
	private int stage = 1;
	private int actionTimer = 60;
	private int minionTimer = 300;
	private int cloneTimer = 0;
	private int musicTimer = 0;
	private int idleTicks = 0;
	private int invulnerableTicks = 0;
	private int attackCooldown = 0;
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
	protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) {
		super.addAdditionalSaveData(tag);
		if (home != null) {
			tag.putInt("HomeX", home.getX());
			tag.putInt("HomeY", home.getY());
			tag.putInt("HomeZ", home.getZ());
		}
		tag.putInt("Stage", stage);
	}

	@Override
	protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) {
		super.readAdditionalSaveData(tag);
		if (tag.getInt("HomeX").isPresent()) {
			home = new BlockPos(tag.getIntOr("HomeX", 0), tag.getIntOr("HomeY", 0), tag.getIntOr("HomeZ", 0));
		}
		stage = Math.max(1, tag.getIntOr("Stage", 1));
		if (this.hasCustomName()) {
			this.bossEvent.setName(this.getDisplayName());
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

	// ---------------- Mesterséges intelligencia ----------------

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		ServerLevel level = (ServerLevel) this.level();
		activeBoss = this.getUUID();
		activeLevel = level.dimension();
		if (home == null) {
			home = this.blockPosition();
		}
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

		if (invulnerableTicks > 0) invulnerableTicks--;
		if (attackCooldown > 0) attackCooldown--;
		tickStrikes(level);
		updateStage(level);

		// Az arénából nem távozik.
		if (this.distanceToSqr(Vec3.atCenterOf(home)) > 30 * 30) {
			teleportTo(level, home.above());
		}

		Player target = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 48.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
		if (target == null) {
			// Ha mindenki elmenekült, visszagyógyul.
			if (++idleTicks > 600 && this.getHealth() < this.getMaxHealth()) {
				this.setHealth(this.getMaxHealth());
				stage = 1;
				cleanupClones(level);
			}
			this.getNavigation().stop();
			return;
		}
		idleTicks = 0;
		this.setTarget(target);
		this.getLookControl().setLookAt(target, 60F, 60F);

		if (--musicTimer <= 0) {
			musicTimer = 20 * 28;
			for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 64 * 64)) {
				WorldUtil.playTo(player, ModSounds.BOSS_THEME, 0.7F, 1.0F);
			}
		}

		// Közelharc
		if (this.tickCount % 5 == 0) {
			this.getNavigation().moveTo(target, stage == 3 ? 1.35 : 1.15);
		}
		double reach = this.getBbWidth() * 0.5 + 2.2;
		if (this.distanceToSqr(target) < reach * reach && attackCooldown <= 0) {
			attackCooldown = stage == 3 ? 14 : 20;
			this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
			if (this.doHurtTarget((ServerLevel) this.level(), target)) {
				target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
				level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
			}
		}

		// Csatlós hullámok
		if (--minionTimer <= 0) {
			minionTimer = stage == 3 ? 20 * 18 : 20 * 25;
			if (target instanceof ServerPlayer serverTarget && countMinions(level) < 8) {
				Corruption.summonMinions(level, serverTarget, stage + 1);
			}
		}

		// Klónok a 2. fázistól
		if (stage >= 2 && --cloneTimer <= 0) {
			cloneTimer = 20 * 40;
			spawnClones(level, target);
		}

		// Különleges támadások
		if (--actionTimer <= 0) {
			actionTimer = (stage == 3 ? 40 : stage == 2 ? 60 : 80) + this.random.nextInt(30);
			specialAttack(level, target);
		}
	}

	private void specialAttack(ServerLevel level, Player target) {
		int roll = this.random.nextInt(stage == 1 ? 3 : stage == 2 ? 4 : 6);
		switch (roll) {
			case 0 -> teleportBehind(level, target);
			case 1 -> lightningVolley(level, target);
			case 2 -> skullVolley(level, target);
			case 3 -> darknessWave(level);
			case 4 -> shatterFloor(level, target);
			default -> shockwave(level);
		}
	}

	private void teleportBehind(ServerLevel level, Player target) {
		Vec3 look = target.getLookAngle();
		Vec3 pos = target.position().subtract(look.x * 3, 0, look.z * 3);
		teleportTo(level, BlockPos.containing(pos));
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_LAUGH, SoundSource.HOSTILE, 1.5F, 1.0F);
	}

	/** Villámok: előbb füst jelzi a helyüket, fél másodperc múlva csapnak le. */
	private void lightningVolley(ServerLevel level, Player target) {
		int count = stage + 2;
		for (int i = 0; i < count; i++) {
			BlockPos pos = i == 0 ? target.blockPosition()
					: target.blockPosition().offset(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4);
			pendingStrikes.add(pos);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 15, 0.4, 0.1, 0.4, 0.01);
		}
		strikeDelay = 12;
		level.playSound(null, target.blockPosition(), ModSounds.STATIC, SoundSource.HOSTILE, 1.0F, 0.6F);
	}

	private void tickStrikes(ServerLevel level) {
		if (pendingStrikes.isEmpty() || --strikeDelay > 0) return;
		for (BlockPos pos : pendingStrikes) {
			LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (bolt != null) {
				bolt.snapTo(Vec3.atBottomCenterOf(pos));
				level.addFreshEntity(bolt);
			}
		}
		pendingStrikes.clear();
	}

	private void skullVolley(ServerLevel level, Player target) {
		int count = stage + 1;
		for (int i = 0; i < count; i++) {
			Vec3 dir = new Vec3(target.getX() - this.getX(), target.getEyeY() - this.getEyeY(), target.getZ() - this.getZ())
					.normalize()
					.add(this.random.nextGaussian() * 0.08, this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.08);
			WitherSkull skull = new WitherSkull(level, this, dir);
			skull.setPos(this.getX(), this.getEyeY(), this.getZ());
			skull.setDangerous(stage >= 2 && this.random.nextBoolean());
			level.addFreshEntity(skull);
		}
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.2F, 1.1F);
	}

	private void darknessWave(ServerLevel level) {
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 32 * 32)) {
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0), this);
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 0), this);
			WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.8F);
		}
		level.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1, this.getZ(), 80, 4, 1, 4, 0.05);
	}

	/** 3. fázis: a padló beszakad a játékos körül (alatta láva vár). */
	private void shatterFloor(ServerLevel level, Player target) {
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

	/** 3. fázis: lökéshullám, ami a levegőbe repít. */
	private void shockwave(ServerLevel level) {
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 14 * 14)) {
			Vec3 push = player.position().subtract(this.position()).normalize().scale(1.6);
			player.setDeltaMovement(push.x, 1.1, push.z);
			player.needsSync = true;
			player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 0), this);
		}
		level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 12, 3, 0.3, 3, 0.1);
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 1.8F, 0.75F);
	}

	private void spawnClones(ServerLevel level, Player target) {
		cleanupClones(level);
		if (!(target instanceof ServerPlayer serverTarget)) return;
		int count = stage == 3 ? 4 : 3;
		for (int i = 0; i < count; i++) {
			BlockPos pos = WorldUtil.findStandPos(level, serverTarget, 5, 12, false, false);
			if (pos == null) continue;
			HerobrineEntity clone = ModEntities.HEROBRINE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (clone == null) continue;
			clone.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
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
				mob -> mob.entityTags().contains(Corruption.TAG_CORRUPT)).size();
	}

	private void updateStage(ServerLevel level) {
		float ratio = this.getHealth() / this.getMaxHealth();
		int newStage = ratio > 0.66F ? 1 : ratio > 0.33F ? 2 : 3;
		if (newStage <= stage) return;
		stage = newStage;
		invulnerableTicks = 60;
		cloneTimer = 20;
		this.bossEvent.setColor(stage == 2 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.WHITE);
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < 64 * 64)) {
			WorldUtil.playTo(player, ModSounds.BOSS_ROAR, 1.0F, 0.8F);
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine_visszateres.stage" + stage).withStyle(ChatFormatting.DARK_RED)));
		}
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 60, 1, 1.5, 1, 0.05);
	}

	private void teleportTo(ServerLevel level, BlockPos pos) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 25, 0.4, 1, 0.4, 0.02);
		this.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 25, 0.4, 1, 0.4, 0.02);
	}

	// ---------------- Sebzés ----------------

	@Override
	public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(hurtLevel, source, amount);
		}
		if (invulnerableTicks > 0 || source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypeTags.IS_FIRE)
				|| source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_FALL)
				|| source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.WITHER_IMMUNE_TO)) {
			return false;
		}
		if (source.getDirectEntity() instanceof Projectile) {
			amount *= 0.5F;
		}
		if (this.level() instanceof ServerLevel level && aliveClones(level) >= 2) {
			amount *= 0.5F;
		}
		amount = Math.min(amount, 40F);
		boolean hurt = super.hurtServer(hurtLevel, source, amount);
		if (hurt && this.random.nextFloat() < 0.15F && source.getEntity() instanceof Player attacker
				&& this.level() instanceof ServerLevel level) {
			teleportBehind(level, attacker);
		}
		return hurt;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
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
		for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			haunt.setLevel(0F);
			haunt.angry = false;
			player.connection.send(new ClientboundSetTitleTextPacket(
					Component.translatable("boss.herobrine_visszateres.defeated").withStyle(ChatFormatting.GOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine_visszateres.defeated_sub").withStyle(ChatFormatting.GRAY)));
		}
		data.setDirty();

		// Jutalmak (ezek nem craftolhatók)
		spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.HEROBRINE_HEART));
		spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.HEROBRINE_RELIC));
		if (firstKill) {
			spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.SHADOW_BLADE));
			spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.THUNDER_STAFF));
		} else {
			spawnAtLocation((ServerLevel) this.level(), new ItemStack(this.random.nextBoolean() ? ModItems.SHADOW_BLADE : ModItems.THUNDER_STAFF));
		}
		if (firstKill || this.random.nextFloat() < 0.35F) {
			spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.WHITE_EYE));
		}
		spawnAtLocation((ServerLevel) this.level(), new ItemStack(Items.NETHER_STAR, 2));
		spawnAtLocation((ServerLevel) this.level(), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1 + this.random.nextInt(2)));
		ExperienceOrb.award(level, this.position(), 2500);
		level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.5, this.getZ(), 200, 1, 2, 1, 0.2);
	}

	/** Boss indítása az aréna oltárán. */
	public static boolean summon(ServerLevel level, BlockPos altar) {
		if (isFighting(level.getServer())) return false;
		HerobrineBossEntity boss = ModEntities.HEROBRINE_BOSS.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
		if (boss == null) return false;
		BlockPos spawn = altar.north(6);
		boss.snapTo(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 180F, 0F);
		boss.setHome(altar);
		float health = (float) HerobrineConfig.get().bossHealth;
		var maxHealth = boss.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) maxHealth.setBaseValue(health);
		boss.setHealth(health);
		if (!level.addFreshEntity(boss)) return false;
		activeBoss = boss.getUUID();
		activeLevel = level.dimension();

		for (int i = 0; i < 4; i++) {
			LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (bolt == null) continue;
			double angle = i * Math.PI / 2;
			bolt.snapTo(spawn.getX() + 0.5 + Math.cos(angle) * 3, spawn.getY(), spawn.getZ() + 0.5 + Math.sin(angle) * 3);
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(altar)) < 64 * 64)) {
			WorldUtil.playTo(player, ModSounds.BOSS_LAUGH, 1.0F, 0.85F);
			player.connection.send(new ClientboundSetTitleTextPacket(
					Component.translatable("boss.herobrine_visszateres.title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("boss.herobrine_visszateres.subtitle").withStyle(ChatFormatting.GRAY)));
		}
		level.setBlock(altar.above(), Blocks.AIR.defaultBlockState(), 3);
		return true;
	}

	public static AABB arenaBox(BlockPos center) {
		return new AABB(center).inflate(30);
	}

	@SuppressWarnings("unused")
	private static float angleTo(Entity from, Entity to) {
		return (float) (Mth.atan2(to.getZ() - from.getZ(), to.getX() - from.getX()) * (180.0 / Math.PI)) - 90.0F;
	}
}
