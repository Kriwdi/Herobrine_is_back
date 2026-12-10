package hu.kriwdi.herobrine.corruption;

import net.minecraft.world.entity.EntityTypes;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import hu.kriwdi.herobrine.network.WhiteEyesPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Fehér szemű, Herobrine által irányított mobok.
 * - Fertőzött (tartós): Herobrine csatlósai és a Netherben gyakori fertőzött mobok.
 * - Megszállt (ideiglenes): Herobrine rövid időre beleköltözik egy mobba.
 * Minden fehér szemű mob ellenséges.
 */
public final class Corruption {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Corruption::reset);
	}

	public static final String TAG_CORRUPT = "hb_corrupt";
	public static final String TAG_POSSESSED = "hb_possessed";
	private static final String TAG_CHECKED = "hb_checked";

	private static final Map<Mob, List<Goal>> GOALS = new WeakHashMap<>();
	private static final Map<UUID, Possession> POSSESSIONS = new HashMap<>();

	private record Possession(ResourceKey<Level> level, long expireTick) {
	}

	public static void init() {
		PayloadTypeRegistry.clientboundPlay().register(WhiteEyesPayload.TYPE, WhiteEyesPayload.CODEC);

		EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
			if (hasWhiteEyes(entity) || hu.kriwdi.herobrine.compat.Compat.tags(entity).contains("hb_loyal")) {
				ServerPlayNetworking.send(player, new WhiteEyesPayload(entity.getId(), true));
			}
		});
		ServerEntityEvents.ENTITY_LOAD.register(Corruption::onLoad);
		ServerLivingEntityEvents.AFTER_DEATH.register(Corruption::onDeath);
	}

	public static void reset() {
		POSSESSIONS.clear();
		GOALS.clear();
	}

	public static boolean hasWhiteEyes(Entity entity) {
		return entity.entityTags().contains(TAG_CORRUPT) || entity.entityTags().contains(TAG_POSSESSED);
	}

	// ---------------- Események ----------------

	private static void onLoad(Entity entity, ServerLevel level) {
		if (!(entity instanceof Mob mob) || entity instanceof HerobrineEntity) {
			return;
		}
		if (mob.entityTags().contains(TAG_POSSESSED) && !POSSESSIONS.containsKey(mob.getUUID())) {
			// Mentésből betöltve: a megszállás már véget ért.
			mob.removeTag(TAG_POSSESSED);
		}
		if (mob.entityTags().contains(TAG_CORRUPT)) {
			applyBehaviour(mob, 4.0F);
			return;
		}
		if (!HerobrineConfig.get().corruption || mob.entityTags().contains(TAG_CHECKED) || !(mob instanceof Enemy)
				|| !isControllable(mob)) {
			return;
		}
		mob.addTag(TAG_CHECKED);
		rollNaturalCorruption(mob, level);
	}

	private static void rollNaturalCorruption(Mob mob, ServerLevel level) {
		HerobrineConfig config = HerobrineConfig.get();
		Player nearest = level.getNearestPlayer(mob, 96.0);
		Phase phase = Phase.NONE;
		if (nearest != null) {
			phase = HauntData.get(level.getServer()).player(nearest.getUUID()).phase();
		}
		float chance;
		if (level.dimension() == Level.NETHER) {
			// A Netherben mindig van esély, a kísértés fázisa tovább növeli.
			chance = config.netherCorruptionChance * (1.0F + phase.number * 0.5F);
		} else if (level.dimension() == Level.END) {
			return;
		} else {
			if (!phase.atLeast(Phase.MISCHIEF)) return;
			boolean dark = level.isDarkOutside() || !level.canSeeSky(mob.blockPosition());
			if (!dark) return;
			chance = config.overworldCorruptionChance * (phase.number - 1);
		}
		if (mob.getRandom().nextFloat() < chance) {
			mob.addTag(TAG_CORRUPT);
			applyBehaviour(mob, 4.0F);
			mob.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 0, false, false));
		}
	}

	private static void onDeath(LivingEntity entity, DamageSource source) {
		if (!(entity.level() instanceof ServerLevel level) || !hasWhiteEyes(entity)) {
			return;
		}
		boolean possessed = entity.entityTags().contains(TAG_POSSESSED);
		POSSESSIONS.remove(entity.getUUID());
		level.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6,
				entity.getZ(), possessed ? 30 : 12, 0.3, 0.4, 0.3, 0.02);
		if (possessed) {
			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.VANISH, SoundSource.HOSTILE, 1.0F, 0.8F);
		}
		// Aki legyőzi, kicsit gyengíti Herobrine hatalmát felette.
		if (source.getEntity() instanceof ServerPlayer killer) {
			if (possessed) {
				hu.kriwdi.herobrine.haunt.Achievements.award(killer, "exorcism");
			}
			HauntData data = HauntData.get(level.getServer());
			PlayerHaunt haunt = data.player(killer.getUUID());
			if (possessed) {
				float was = haunt.level();
				haunt.setLevel(Math.max(haunt.level() > 0 ? 1F : 0F, haunt.level() - 2.0F));
				hu.kriwdi.herobrine.haunt.HauntLog.note(killer, haunt.level() - was, "exorcism");
			}
			data.setDirty();
		}
	}

	public static void tick(MinecraftServer server) {
		if (POSSESSIONS.isEmpty()) {
			return;
		}
		long now = server.getTickCount();
		Iterator<Map.Entry<UUID, Possession>> it = POSSESSIONS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Possession> entry = it.next();
			if (now < entry.getValue().expireTick()) continue;
			it.remove();
			ServerLevel level = server.getLevel(entry.getValue().level());
			Entity entity = level == null ? null : level.getEntity(entry.getKey());
			if (entity instanceof Mob mob && mob.isAlive()) {
				release(level, mob);
			}
		}
	}

	// ---------------- Megszállás ----------------

	/** Herobrine beleköltözik egy közeli mobba. */
	public static boolean possessNear(ServerLevel level, ServerPlayer player, Phase phase, boolean animalsOnly) {
		Mob host = findHost(level, player, animalsOnly);
		if (host == null) {
			return false;
		}
		int duration = 20 * (20 + level.getRandom().nextInt(21));
		possess(level, host, phase, duration);
		return true;
	}

	public static void possess(ServerLevel level, Mob mob, Phase phase, int duration) {
		mob.addTag(TAG_POSSESSED);
		POSSESSIONS.put(mob.getUUID(), new Possession(level.dimension(), level.getServer().getTickCount() + duration));
		applyBehaviour(mob, 3.0F + phase.number);
		mob.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 1, false, false));
		mob.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 1, false, false));
		mob.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, 0, false, false));
		setEyes(mob, true);
		level.sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(),
				20, 0.2, 0.3, 0.2, 0.01);
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), ModSounds.STATIC, SoundSource.HOSTILE, 1.0F, 0.8F);
	}

	/** Tartós fertőzés (pl. az árulás után ellened forduló kutya). */
	public static void corrupt(ServerLevel level, Mob mob) {
		mob.addTag(TAG_CORRUPT);
		applyBehaviour(mob, 6.0F);
		setEyes(mob, true);
	}

	/** Ördögűzés: a megszállás azonnal véget ér. */
	public static void exorcise(ServerLevel level, Mob mob) {
		POSSESSIONS.remove(mob.getUUID());
		release(level, mob);
	}

	private static void release(ServerLevel level, Mob mob) {
		mob.removeTag(TAG_POSSESSED);
		if (!mob.entityTags().contains(TAG_CORRUPT)) {
			removeBehaviour(mob);
			setEyes(mob, false);
		}
		mob.setTarget(null);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(),
				15, 0.2, 0.3, 0.2, 0.01);
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), ModSounds.VANISH, SoundSource.HOSTILE, 0.6F, 1.2F);
	}

	/** "Fehér szemű állatok": több közeli állat egyszerre fordul a játékos felé. */
	public static boolean corruptAnimals(ServerLevel level, ServerPlayer player, Phase phase) {
		int count = 2 + level.getRandom().nextInt(3);
		int done = 0;
		for (int i = 0; i < count; i++) {
			Mob host = findHost(level, player, true);
			if (host == null) break;
			possess(level, host, Phase.of(Math.max(1F, phase.number * 30F - 40F)), 20 * 25);
			done++;
		}
		if (done > 0) {
			WorldUtil.playTo(player, ModSounds.WHISPER, 0.8F, 0.8F);
		}
		return done > 0;
	}

	private static Mob findHost(ServerLevel level, ServerPlayer player, boolean animalsOnly) {
		AABB box = player.getBoundingBox().inflate(24.0, 8.0, 24.0);
		List<Mob> mobs = level.getEntitiesOfClass(Mob.class, box, mob -> mob.isAlive()
				&& !hasWhiteEyes(mob)
				&& isControllable(mob)
				&& mob.distanceToSqr(player) > 25.0
				&& (!animalsOnly || mob instanceof Animal));
		if (mobs.isEmpty()) {
			return null;
		}
		return mobs.get(level.getRandom().nextInt(mobs.size()));
	}

	/**
	 * Csak a "goal" alapú AI-val rendelkező mobokat irányítja (a falusiak, piglinek stb.
	 * más rendszert használnak), és soha a bossokat.
	 */
	public static boolean isControllable(Mob mob) {
		return !(mob instanceof HerobrineEntity)
				&& !(mob instanceof AbstractVillager)
				&& !(mob instanceof EnderDragon)
				&& !(mob instanceof WitherBoss)
				&& mob.getBrain().isBrainDead();
	}

	// ---------------- Csatlósok ----------------

	/** Herobrine fehér szemű csatlósokat idéz a játékos köré. */
	public static int summonMinions(ServerLevel level, ServerPlayer target, int count) {
		RandomSource random = level.getRandom();
		int spawned = 0;
		for (int i = 0; i < count; i++) {
			EntityType<? extends Mob> type = pickMinion(level, target, random);
			BlockPos pos = WorldUtil.findStandPos(level, target, 4, 10, false, false);
			if (pos == null) continue;
			Mob mob = type.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (mob == null) continue;
			mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
			mob.addTag(TAG_CORRUPT);
			mob.addTag(TAG_CHECKED);
			mob.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 0, false, false));
			if (level.addFreshEntity(mob)) {
				mob.setTarget(target);
				level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 15, 0.3, 0.6, 0.3, 0.01);
				spawned++;
			}
		}
		if (spawned > 0) {
			WorldUtil.playTo(target, ModSounds.RUMBLE, 0.8F, 1.2F);
		}
		return spawned;
	}

	private static EntityType<? extends Mob> pickMinion(ServerLevel level, ServerPlayer target, RandomSource random) {
		if (level.dimension() == Level.NETHER) {
			return switch (random.nextInt(5)) {
				case 0, 1 -> EntityTypes.WITHER_SKELETON;
				case 2 -> EntityTypes.ZOMBIFIED_PIGLIN;
				case 3 -> ModEntities.CULTIST;
				default -> EntityTypes.BLAZE;
			};
		}
		boolean cave = WorldUtil.isInCave(level, target);
		return switch (random.nextInt(cave ? 6 : 5)) {
			case 0, 1 -> EntityTypes.ZOMBIE;
			case 2 -> EntityTypes.SKELETON;
			case 3 -> EntityTypes.SPIDER;
			case 4 -> ModEntities.CULTIST;
			default -> EntityTypes.CAVE_SPIDER;
		};
	}

	// ---------------- Viselkedés ----------------

	private static void applyBehaviour(Mob mob, float damage) {
		if (GOALS.containsKey(mob)) {
			return;
		}
		List<Goal> goals = new ArrayList<>();
		if (mob instanceof Enemy || mob instanceof NeutralMob) {
			// Tud magától támadni: csak célpontot kap.
			Goal target = new NearestAttackableTargetGoal<>(mob, Player.class, 10, false, false,
					(entity, lvl) -> hu.kriwdi.herobrine.haunt.Appeasement.NOT_APPEASED.test(entity));
			mob.targetSelector.addGoal(0, target);
			goals.add(target);
		} else {
			// Békés mob: saját üldöző és támadó cél.
			Goal attack = new CorruptedAttackGoal(mob, damage, 1.3);
			mob.goalSelector.addGoal(0, attack);
			goals.add(attack);
		}
		GOALS.put(mob, goals);
	}

	private static void removeBehaviour(Mob mob) {
		List<Goal> goals = GOALS.remove(mob);
		if (goals == null) {
			return;
		}
		for (Goal goal : goals) {
			mob.goalSelector.removeGoal(goal);
			mob.targetSelector.removeGoal(goal);
		}
	}

	private static void setEyes(Mob mob, boolean enabled) {
		WhiteEyesPayload payload = new WhiteEyesPayload(mob.getId(), enabled);
		for (ServerPlayer player : PlayerLookup.tracking(mob)) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	/** Megtisztítás (szentelt víz): megszállás és fertőzés megszűnik. */
	public static boolean purge(ServerLevel level, Mob mob) {
		boolean changed = false;
		if (mob.entityTags().contains(TAG_POSSESSED)) {
			POSSESSIONS.remove(mob.getUUID());
			release(level, mob);
			changed = true;
		}
		if (mob.entityTags().contains(TAG_CORRUPT)) {
			mob.removeTag(TAG_CORRUPT);
			removeBehaviour(mob);
			mob.removeEffect(MobEffects.SPEED);
			mob.setTarget(null);
			setEyes(mob, false);
			changed = true;
		}
		return changed;
	}

	/** Tartós fertőzés (pl. parancsból). */
	public static void corrupt(Mob mob) {
		mob.addTag(TAG_CORRUPT);
		mob.addTag(TAG_CHECKED);
		applyBehaviour(mob, 4.0F);
		setEyes(mob, true);
	}

	private Corruption() {
	}
}
