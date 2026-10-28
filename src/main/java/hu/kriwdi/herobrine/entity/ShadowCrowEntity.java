package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Árnyékvarjú: sötét erdőkben él. Ha közel mész, felreppen és köröz feletted; ha Herobrine a közelben van,
 * a varjak köré gyűlnek és felette köröznek (jel!). Ha megütöd, csipkedni kezd.
 */
public class ShadowCrowEntity extends PathfinderMob {
	private int flightTicks;
	private Vec3 orbit;
	private int angryTicks;
	private int attackCooldown;

	public ShadowCrowEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel level) serverTick(level);
	}

	private void serverTick(ServerLevel level) {
		this.resetFallDistance();
		if (attackCooldown > 0) attackCooldown--;
		LivingEntity attacker = this.getLastHurtByMob();
		if (this.hurtTime > 0 && attacker != null) {
			angryTicks = 200;
			takeOff(attacker.position());
		}
		HerobrineEntity hero = null;
		List<HerobrineEntity> heroes = level.getEntitiesOfClass(HerobrineEntity.class, this.getBoundingBox().inflate(40.0));
		if (!heroes.isEmpty()) hero = heroes.get(0);
		if (flightTicks > 0) {
			flightTicks--;
			this.setNoGravity(true);
			this.getNavigation().stop();
			Vec3 center = hero != null ? hero.position().add(0, 3, 0) : orbit;
			Vec3 desired;
			if (angryTicks > 0 && attacker != null && attacker.isAlive()) {
				angryTicks--;
				desired = attacker.position().add(0, attacker.getBbHeight() * 0.8, 0);
				if (attackCooldown == 0 && this.distanceToSqr(attacker) < 2.5) {
					Compat.swing(this);
					Compat.meleeHit(this, attacker);
					attackCooldown = 25;
				}
			} else {
				double a = (this.tickCount + this.getId() * 37) * 0.045;
				double r = 4.0 + this.getId() % 4;
				desired = center.add(Math.cos(a) * r, 5.0 + Math.sin(this.tickCount * 0.05 + this.getId()) * 1.5, Math.sin(a) * r);
			}
			Vec3 dir = desired.subtract(this.position());
			Vec3 motion = this.getDeltaMovement().scale(0.88).add(dir.normalize().scale(Math.min(0.09, dir.length() * 0.05)));
			if (motion.length() > 0.55) motion = motion.normalize().scale(0.55);
			this.setDeltaMovement(motion);
			float yaw = (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0F;
			this.setYRot(yaw);
			this.yBodyRot = yaw;
			if (this.random.nextInt(90) == 0) this.playSound(SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F);
			if (flightTicks == 0 && hero != null) flightTicks = 100;
			if (flightTicks == 0) this.setNoGravity(false);
		} else {
			this.setNoGravity(false);
			Player near = level.getNearestPlayer(this, 6.0);
			if (hero != null || near != null && !near.isShiftKeyDown() && !near.isSpectator() || this.random.nextInt(900) == 0) {
				takeOff(hero != null ? hero.position() : near != null ? near.position() : this.position());
			}
		}
	}

	public void takeOff(Vec3 around) {
		if (flightTicks <= 0) {
			this.setDeltaMovement(this.getDeltaMovement().add(0, 0.6, 0));
			this.playSound(SoundEvents.PARROT_FLY, 1.0F, 0.6F);
		}
		this.orbit = around;
		this.flightTicks = Math.max(flightTicks, 300 + this.random.nextInt(400));
	}

	/** Baljós jel: néhány varjú jelenik meg és köröz a játékos felett. */
	public static int omen(ServerPlayer player, int count) {
		if (!(player.level() instanceof ServerLevel level)) return 0;
		int spawned = 0;
		for (int i = 0; i < count; i++) {
			double a = player.getRandom().nextDouble() * Math.PI * 2;
			int x = (int) (player.getX() + Math.cos(a) * 14), z = (int) (player.getZ() + Math.sin(a) * 14);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 6;
			ShadowCrowEntity crow = Compat.create(ModEntities.SHADOW_CROW, level);
			if (crow == null) continue;
			Compat.snap(crow, x + 0.5, y, z + 0.5, 0F, 0F);
			crow.takeOff(player.position());
			level.addFreshEntity(crow);
			spawned++;
		}
		return spawned;
	}

	/** Másodpercenként: ha Herobrine figyel, néha varjak jelennek meg a szabad ég alatt. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level().dimension() != Level.OVERWORLD || player.isSpectator() || !player.level().canSeeSky(player.blockPosition())) continue;
			if (!data.player(player.getUUID()).phase().atLeast(Phase.WATCHING) || player.getRandom().nextInt(2400) != 0) continue;
			omen(player, 3 + player.getRandom().nextInt(3));
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.random.nextInt(3) == 0 ? SoundEvents.PARROT_AMBIENT : null;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F + this.random.nextFloat() * 0.1F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PARROT_DEATH;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 96.0 * 96.0;
	}
}
