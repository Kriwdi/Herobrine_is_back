package hu.kriwdi.herobrine.entity;

import net.minecraft.world.entity.EntityTypes;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Herobrine. Nem lehet megölni: ha megütöd, vagy ránézel, (fázistól függően) eltűnik.
 * A bossharc egy külön entitás lesz a Netherben.
 */
public class HerobrineEntity extends Monster {
	public enum Mode {
		/** Áll és bámul. Ha nem nézel oda, közelebb lopakodhat. */
		STALK,
		/** Rád támad. */
		ATTACK,
		/** Hirtelen előtted terem, aztán eltűnik. */
		JUMPSCARE,
		/** Kiengesztelt állapotban: meglátogat, int, ajándékot hagy. */
		FRIENDLY
	}

	private static final EntityDataAccessor<Boolean> EYES_ONLY =
			SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.BOOLEAN);
	/** Doppelgänger: annak a játékosnak az UUID-ja, akinek a bőrét viseli ("" = Steve). */
	private static final EntityDataAccessor<String> SKIN_OWNER =
			SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.STRING);

	private UUID targetId;
	private Mode mode = Mode.STALK;
	private Phase phase = Phase.WATCHING;
	private int life;
	private int maxLife = 600;
	private int attackCooldown;
	private int abilityCooldown = 60;
	private int lookTicks;
	private int lookImmunity;
	private boolean seenOnce;
	/** Bámulás: hány tickig nézted egyhuzamban (10 mp után közelebb lép). */
	private int stareTicks;
	private float sentStare;
	/** Más játékosok (nem a célpont) tekintete: tanúk előtt nem szeret mutatkozni. */
	private final java.util.Map<UUID, Integer> witnessTicks = new java.util.HashMap<>();
	/** Elakadás-figyelés támadáskor. */
	private Vec3 lastCheckPos = Vec3.ZERO;
	/** A boss klónja: bármilyen ütéstől eltűnik, és nem hat a kísértésre. */
	private boolean decoy;

	public HerobrineEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 100.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.FOLLOW_RANGE, 64.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(EYES_ONLY, false);
		builder.define(SKIN_OWNER, "");
	}

	public void setSkinOwner(UUID owner) {
		this.entityData.set(SKIN_OWNER, owner == null ? "" : owner.toString());
	}

	public String getSkinOwner() {
		return this.entityData.get(SKIN_OWNER);
	}

	@Override
	protected net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
		if (!this.level().isClientSide() && hu.kriwdi.herobrine.haunt.Friendship.trade(this, player, hand)) {
			this.maxLife = Math.max(this.maxLife, this.life + 20 * 15);
			return net.minecraft.world.InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
	}

	public void setDecoy(boolean decoy) {
		this.decoy = decoy;
	}

	public boolean isEyesOnly() {
		return this.entityData.get(EYES_ONLY);
	}

	public Mode mode() {
		return mode;
	}

	/** Beállítás megjelenéskor. */
	public void setup(ServerPlayer target, Mode mode, Phase phase, int lifeTicks) {
		this.targetId = target.getUUID();
		this.mode = mode;
		this.phase = phase;
		this.maxLife = lifeTicks;
		this.life = 0;
		AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
		if (damage != null) {
			damage.setBaseValue(phase.atLeast(Phase.HUNT) ? 11.0 : 8.0);
		}
		AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) {
			speed.setBaseValue(phase.atLeast(Phase.HUNT) ? 0.36 : 0.32);
		}
		faceTowards(target);
		updateDarkness();
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			serverTick((ServerLevel) this.level());
		}
	}

	private void serverTick(ServerLevel level) {
		life++;
		if (attackCooldown > 0) attackCooldown--;
		if (lookImmunity > 0) lookImmunity--;

		if (life > maxLife) {
			vanish();
			return;
		}

		Player raw = targetId == null ? null : level.getPlayerByUUID(targetId);
		if (!(raw instanceof ServerPlayer target) || !target.isAlive() || target.isSpectator()
				|| target.isCreative() || target.level() != level || target.distanceToSqr(this) > 96 * 96) {
			vanish();
			return;
		}

		if (life % 10 == 0) {
			updateDarkness();
		}
		if (!decoy && life % 20 == 0 && hu.kriwdi.herobrine.haunt.Wards.isWarded(level, this.blockPosition())) {
			vanish();
			return;
		}

		Player watcher = mode == Mode.STALK ? watchingWitness(level, target) : null;
		this.getLookControl().setLookAt(watcher != null ? watcher : target, 60.0F, 60.0F);
		if (mode == Mode.STALK && life % 2 == 0 && reactToWitnesses(level, target)) return;

		switch (mode) {
			case STALK -> tickStalk(level, target);
			case ATTACK -> tickAttack(level, target);
			case JUMPSCARE -> tickJumpscare(target);
			case FRIENDLY -> tickFriendly(level, target);
		}
	}

	private void tickStalk(ServerLevel level, ServerPlayer target) {
		boolean looked = isLookedAtBy(target);
		if (hu.kriwdi.herobrine.haunt.Phenomena.stalkerInteraction(this, level, target, looked, phase)) {
			lookTicks = 0;
			return;
		}
		if (looked) {
			this.getNavigation().stop();
			onSeen(target);
			lookTicks++;
			if (lookTicks >= 4 && lookImmunity <= 0 && stareTicks == 0) {
				if (this.random.nextFloat() < phase.vanishOnLook) {
					vanish();
					return;
				}
				// Nem tűnt el. Tovább bámul, vagy (3. fázistól) támadásba lendül.
				if (phase.atLeast(Phase.HOSTILE) && this.random.nextFloat() < 0.5F) {
					sendStare(target, 0F);
					switchToAttack(target);
					return;
				}
				lookImmunity = 60;
				WorldUtil.playTo(target, ModSounds.HEARTBEAT, 1.0F, 1.0F);
			}
			// Bámulás-mérő: amíg állod a tekintetét, a perem lassan besötétül; 10 mp után közelebb lép.
			if (lookTicks >= 4) {
				stareTicks++;
				if (stareTicks % 5 == 0) sendStare(target, Math.min(1F, stareTicks / 200F));
				if (stareTicks % 60 == 0) WorldUtil.playTo(target, ModSounds.HEARTBEAT, 0.6F + stareTicks / 400F, 1.0F);
				if (stareTicks >= 200) {
					stareTicks = 60;
					stepCloser(level, target);
				}
			}
			return;
		}
		lookTicks = 0;
		if (stareTicks > 0) {
			stareTicks = Math.max(0, stareTicks - 4);
			if (stareTicks % 5 == 0 || stareTicks == 0) sendStare(target, stareTicks / 200F);
		}

		// Ha nem nézel oda, a 2. fázistól lassan közelebb jön.
		if (phase.atLeast(Phase.MISCHIEF) && this.distanceToSqr(target) > 36.0 && life % 40 == 0
				&& this.random.nextFloat() < 0.6F) {
			this.getNavigation().moveTo(target, 0.55);
		} else if (this.distanceToSqr(target) <= 36.0) {
			this.getNavigation().stop();
		}
	}

	/** Bámulás után: hirtelen közelebb áll, félúton feléd, és tovább néz. */
	private void stepCloser(ServerLevel level, ServerPlayer target) {
		Vec3 to = target.position().subtract(this.position());
		double dist = to.length();
		if (dist < 5) {
			vanish();
			return;
		}
		Vec3 aim = this.position().add(to.scale(0.5));
		BlockPos base = BlockPos.containing(aim);
		for (int dy = 3; dy >= -4; dy--) {
			BlockPos pos = base.above(dy);
			if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()
					&& level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
				this.getNavigation().stop();
				this.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
				faceTowards(target);
				WorldUtil.playTo(target, ModSounds.STINGER, 0.35F, 0.6F);
				this.maxLife = Math.max(this.maxLife, life + 20 * 8);
				return;
			}
		}
		vanish();
	}

	private void sendStare(ServerPlayer target, float amount) {
		if (Math.abs(amount - sentStare) < 0.01F && amount != 0F) return;
		sentStare = amount;
		if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(target, hu.kriwdi.herobrine.network.StarePayload.TYPE)) {
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(target, new hu.kriwdi.herobrine.network.StarePayload(amount));
		}
	}

	/** Melyik másik játékos nézi épp (ha van); felé fordítja a fejét. */
	private Player watchingWitness(ServerLevel level, ServerPlayer target) {
		Player best = null;
		int bestTicks = 0;
		for (var entry : witnessTicks.entrySet()) {
			if (entry.getValue() > bestTicks) {
				Player p = level.getPlayerByUUID(entry.getKey());
				if (p != null) {
					best = p;
					bestTicks = entry.getValue();
				}
			}
		}
		return bestTicks >= 6 ? best : null;
	}

	/**
	 * Többjátékos mód: a célponton kívül más is nézheti. Tanúk előtt óvatos: rövid nézés után odafordul,
	 * hosszabb után eltűnik (vagy, ha a célpont épp nem figyel, a tanú háta mögött bukkan fel egy pillanatra).
	 */
	private boolean reactToWitnesses(ServerLevel level, ServerPlayer target) {
		if (decoy) return false;
		for (ServerPlayer other : level.players()) {
			if (other == target || other.isSpectator() || other.distanceToSqr(this) > 64 * 64) {
				witnessTicks.remove(other.getUUID());
				continue;
			}
			if (isLookedAtBy(other)) {
				int ticks = witnessTicks.merge(other.getUUID(), 2, Integer::sum);
				if (ticks == 6) WorldUtil.playTo(other, ModSounds.HEARTBEAT, 0.7F, 1.0F);
				if (ticks >= 30) {
					// Nem az övé. Eltűnik előle.
					WorldUtil.playTo(other, ModSounds.WHISPER, 0.5F, 0.8F);
					vanish();
					return true;
				}
			} else {
				witnessTicks.computeIfPresent(other.getUUID(), (k, v) -> v > 2 ? v - 2 : null);
			}
		}
		return false;
	}

	private void tickAttack(ServerLevel level, ServerPlayer target) {
		double distSq = this.distanceToSqr(target);
		// Elakadás: ha két másodpercig alig mozdult, miközben távol van, átugrik.
		if (life % 40 == 0) {
			if (distSq > 9 && this.position().distanceToSqr(lastCheckPos) < 0.25) {
				teleportBehind(level, target);
				lastCheckPos = this.position();
				return;
			}
			lastCheckPos = this.position();
		}
		// Közelharcban néha oldalra lép, hogy ne lehessen egyszerűen hátrálva ütni.
		if (distSq < 36 && distSq > 6 && this.onGround() && this.random.nextInt(50) == 0) {
			Vec3 to = target.position().subtract(this.position()).normalize();
			Vec3 side = new Vec3(-to.z, 0, to.x).scale(this.random.nextBoolean() ? 0.55 : -0.55);
			this.setDeltaMovement(side.x + to.x * 0.2, 0.3, side.z + to.z * 0.2);
			this.needsSync = true;
		}
		if (distSq > 20 * 20 && life % 40 == 0) {
			teleportBehind(level, target);
			return;
		}
		if (life % 5 == 0) {
			this.getNavigation().moveTo(target, 1.15);
		}
		// 3. fázistól különleges támadások, a 4. fázisban kétszer olyan gyakran.
		if (phase.atLeast(Phase.HOSTILE) && --abilityCooldown <= 0) {
			abilityCooldown = phase.atLeast(Phase.HUNT) ? 80 + this.random.nextInt(60) : 180 + this.random.nextInt(80);
			useAbility(level, target);
		}
		if (distSq < 2.6 * 2.6 && attackCooldown <= 0 && this.hasLineOfSight(target)) {
			attackCooldown = phase.atLeast(Phase.HUNT) ? 15 : 20;
			this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
			if (this.doHurtTarget((ServerLevel) this.level(), target)) {
				level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.ATTACK, SoundSource.HOSTILE, 1.0F, 0.8F + this.random.nextFloat() * 0.3F);
				target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
				target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
				if (phase.atLeast(Phase.HUNT)) {
					target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
				}
				HauntData data = HauntData.get(level.getServer());
				hu.kriwdi.herobrine.haunt.HauntLog.change(target, data.player(target.getUUID()), 0.5F, "hurt");
				data.setDirty();
				// Ütés után néha eltűnik, néha mögéd kerül. A vadászatban szinte soha nem tűnik el.
				float roll = this.random.nextFloat();
				if (roll < (phase.atLeast(Phase.HUNT) ? 0.06F : 0.25F)) {
					vanish();
				} else if (roll < 0.5F) {
					teleportBehind(level, target);
				}
			}
		}
	}

	/** Különleges támadás (3-4. fázis). */
	private void useAbility(ServerLevel level, ServerPlayer target) {
		int roll = this.random.nextInt(phase.atLeast(Phase.HUNT) ? 7 : 4);
		switch (roll) {
			case 0 -> {
				// Villám: füst jelzi a helyét, egy másodperc múlva lecsap.
				net.minecraft.core.BlockPos strike = target.blockPosition();
				level.sendParticles(ParticleTypes.LARGE_SMOKE, strike.getX() + 0.5, strike.getY() + 0.2, strike.getZ() + 0.5, 20, 0.4, 0.1, 0.4, 0.01);
				WorldUtil.playTo(target, ModSounds.STATIC, 1.0F, 0.6F);
				hu.kriwdi.herobrine.haunt.Scheduler.later(20, () -> {
					net.minecraft.world.entity.LightningBolt bolt = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
					if (bolt != null) {
						bolt.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(strike));
						level.addFreshEntity(bolt);
					}
				});
			}
			case 1 -> {
				// Sötétség-hullám suttogással
				target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0), this);
				target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0), this);
				WorldUtil.playTo(target, ModSounds.WHISPER, 1.0F, 0.7F);
			}
			case 2 -> {
				// Magához rántja
				Vec3 pull = this.position().subtract(target.position()).normalize().scale(1.4);
				target.setDeltaMovement(pull.x, 0.35, pull.z);
				target.needsSync = true;
				WorldUtil.playTo(target, ModSounds.BOSS_LAUGH, 0.8F, 1.1F);
			}
			case 3 -> {
				// Csatlósok
				if (HerobrineConfig.get().corruption && level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
						this.getBoundingBox().inflate(24), m -> m instanceof hu.kriwdi.herobrine.entity.HeroMob
								|| m.entityTags().contains(Corruption.TAG_CORRUPT)).size() < 6) {
					Corruption.summonMinions(level, target, phase.atLeast(Phase.HUNT) ? 3 : 2);
				}
			}
			case 4 -> {
				// Feldobja a levegőbe
				target.setDeltaMovement(target.getDeltaMovement().x, 1.2, target.getDeltaMovement().z);
				target.needsSync = true;
				level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(), target.getZ(), 3, 0.3, 0.1, 0.3, 0.0);
				WorldUtil.playTo(target, ModSounds.BOSS_ROAR, 0.8F, 1.0F);
			}
			case 5 -> {
				// Lángra lobbantja
				target.igniteForSeconds(5.0F);
				WorldUtil.playTo(target, ModSounds.BOSS_LAUGH, 0.8F, 0.9F);
			}
			default -> {
				// Elvegyül a klónjai között
				for (int i = 0; i < 3; i++) {
					net.minecraft.core.BlockPos pos = WorldUtil.findStandPos(level, target, 4, 10, false, false);
					if (pos == null) continue;
					HerobrineEntity clone = ModEntities.HEROBRINE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
					if (clone == null) continue;
					clone.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
					clone.setup(target, Mode.ATTACK, Phase.HUNT, 20 * 12);
					clone.setDecoy(true);
					level.addFreshEntity(clone);
				}
				teleportBehind(level, target);
			}
		}
	}

	private void tickJumpscare(ServerPlayer target) {
		this.getNavigation().stop();
		if (life == 1) {
			WorldUtil.playTo(target, ModSounds.STINGER, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
			target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0), this);
		}
		if (life > 25) {
			vanish();
		}
	}

	private void tickFriendly(ServerLevel level, ServerPlayer target) {
		this.getNavigation().stop();
		if (life == 30 || life == 50) {
			this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
		}
		if (life == 70) {
			net.minecraft.world.item.ItemStack gift = Gifts.random(this.random);
			net.minecraft.world.entity.item.ItemEntity item = this.spawnAtLocation((ServerLevel) this.level(), gift);
			if (item != null) {
				Vec3 toPlayer = target.position().subtract(this.position()).normalize().scale(0.25);
				item.setDeltaMovement(toPlayer.x, 0.25, toPlayer.z);
			}
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.2, this.getZ(), 10, 0.4, 0.4, 0.4, 0.02);
			WorldUtil.playTo(target, ModSounds.CHIME, 0.6F, 1.3F);
		}
	}

	private void switchToAttack(ServerPlayer target) {
		this.mode = Mode.ATTACK;
		this.maxLife = Math.max(maxLife, life + 400);
		WorldUtil.playTo(target, ModSounds.STINGER, 0.7F, 0.7F);
	}

	private void onSeen(ServerPlayer target) {
		if (seenOnce || decoy) {
			return;
		}
		seenOnce = true;
		hu.kriwdi.herobrine.haunt.Achievements.award(target, "seen");
		if (isEyesOnly()) {
			hu.kriwdi.herobrine.haunt.Achievements.award(target, "eyes_in_dark");
		}
		HauntData data = HauntData.get(((ServerLevel) this.level()).getServer());
		PlayerHaunt haunt = data.player(target.getUUID());
		haunt.sightings++;
		haunt.daySeen++;
		hu.kriwdi.herobrine.haunt.Standing.onSeen(haunt);
		hu.kriwdi.herobrine.haunt.Chronicle.first(target, "first_sighting");
		hu.kriwdi.herobrine.haunt.HauntLog.change(target, haunt, 1.0F, "seen");
		data.setDirty();
	}

	@Override
	public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(hurtLevel, source, amount);
		}
		if (!this.level().isClientSide() && source.getEntity() instanceof ServerPlayer hitter
				&& hu.kriwdi.herobrine.haunt.Appeasement.isAppeased(hitter)) {
			// Aki a kiengesztelt Herobrine-ra kezet emel, elárulja.
			hu.kriwdi.herobrine.haunt.Friendship.onHit(hitter);
			vanish();
			return false;
		}
		if (mode == Mode.FRIENDLY && !this.level().isClientSide() && source.getEntity() != null) {
			vanish();
			return false;
		}
		if (decoy && !this.level().isClientSide() && source.getEntity() != null) {
			vanish();
			return false;
		}
		if (!this.level().isClientSide() && source.getEntity() instanceof ServerPlayer attacker) {
			ServerLevel level = (ServerLevel) this.level();
			HauntData data = HauntData.get(level.getServer());
			hu.kriwdi.herobrine.haunt.HauntLog.change(attacker, data.player(attacker.getUUID()), 2.0F, "hit");
			data.setDirty();
			if (this.random.nextFloat() < phase.vanishOnHit) {
				vanish();
			} else {
				this.targetId = attacker.getUUID();
				teleportBehind(level, attacker);
				this.mode = Mode.ATTACK;
				this.maxLife = Math.max(maxLife, life + 400);
			}
		}
		return false;
	}

	public boolean isLookedAtBy(Player player) {
		Vec3 view = player.getViewVector(1.0F).normalize();
		Vec3 toEyes = new Vec3(this.getX() - player.getX(), this.getEyeY() - player.getEyeY(), this.getZ() - player.getZ());
		double length = toEyes.length();
		if (length < 1.0E-3) {
			return true;
		}
		double dot = view.dot(toEyes.scale(1.0 / length));
		// Távolabbról pontosabban kell odanézni.
		double threshold = 1.0 - 0.05 / Math.max(1.0, length / 12.0);
		return dot > threshold && player.hasLineOfSight(this);
	}

	private void teleportBehind(ServerLevel level, ServerPlayer target) {
		BlockPos pos = WorldUtil.behind(level, target, 2.5);
		if (pos == null) {
			return;
		}
		smoke(level);
		this.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		faceTowards(target);
		level.playSound(null, pos, ModSounds.APPEAR, SoundSource.HOSTILE, 0.8F, 1.0F);
	}

	private void faceTowards(Player target) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		this.setYRot(yaw);
		this.setYHeadRot(yaw);
		this.yBodyRot = yaw;
	}

	private void updateDarkness() {
		BlockPos head = this.blockPosition().above();
		this.entityData.set(EYES_ONLY, this.level().getMaxLocalRawBrightness(head) <= 4);
	}

	/** Eltűnés füsttel és hanggal. */
	public void vanish() {
		if (this.isRemoved()) {
			return;
		}
		if (this.level() instanceof ServerLevel level) {
			if (sentStare > 0F && targetId != null && level.getPlayerByUUID(targetId) instanceof ServerPlayer watcher) {
				sendStare(watcher, 0F);
			}
			smoke(level);
			playSoundAt(level, ModSounds.VANISH, 0.9F);
			// 3. fázistól néha nem tűnik el igazán: beleköltözik egy közeli mobba.
			if (!decoy && phase.atLeast(Phase.HOSTILE) && HerobrineConfig.get().corruption && this.random.nextFloat() < 0.2F
					&& targetId != null && level.getPlayerByUUID(targetId) instanceof ServerPlayer target) {
				Corruption.possessNear(level, target, phase, false);
			}
		}
		HauntDirector.onHerobrineGone(this);
		this.discard();
	}

	private void smoke(ServerLevel level) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0, this.getZ(),
				25, 0.3, 0.8, 0.3, 0.01);
	}

	private void playSoundAt(ServerLevel level, SoundEvent sound, float volume) {
		level.playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, 1.0F);
	}

	// --- Vanilla viselkedés felülírása ---

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public boolean shouldBeSaved() {
		// Nem mentődik a világgal: mindig a director idézi meg újra.
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return null;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return null;
	}
}
