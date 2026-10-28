package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.item.ShadowCompassItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Lélekbagoly: sötét erdőkben él, éjjel. Lélekkristállyal megszelídíthető; a gazdája mellett repül vagy a közelében ül,
 * és huhogva figyelmeztet, ha Herobrine a közelben jár (irány és távolság). Guggolva, üres kézzel: ül / követ.
 */
public class SoulOwlEntity extends PathfinderMob {
	private static final String OWNER = "herobrine_owner:";
	private static final String SIT = "herobrine_sit";
	/** Ilyen messziről érzi meg Herobrine-t. */
	public static final double SENSE = 64.0;
	private int fleeTicks;
	private int warnCooldown;

	public SoulOwlEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
	}

	public void setOwner(UUID id) {
		Compat.tags(this).removeIf(tag -> tag.startsWith(OWNER));
		this.addTag(OWNER + id);
		this.setPersistenceRequired();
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

	@Override
	public void tick() {
		super.tick();
		this.resetFallDistance();
		if (this.level() instanceof ServerLevel level) serverTick(level);
		else if (isTame() && this.random.nextInt(30) == 0) {
			this.level().addParticle(ParticleTypes.SOUL, this.getX(), this.getY() + 0.6, this.getZ(), 0, 0.02, 0);
		}
	}

	private void serverTick(ServerLevel level) {
		if (warnCooldown > 0) warnCooldown--;
		UUID id = owner();
		ServerPlayer owner = id == null ? null : level.getServer().getPlayerList().getPlayer(id);
		if (owner == null) {
			wild(level);
			return;
		}
		if (this.tickCount % 20 == 0) watch(level, owner);
		boolean sit = Compat.tags(this).contains(SIT);
		if (sit || owner.level() != level || !owner.isAlive()) {
			this.setNoGravity(false);
			if (sit) this.getNavigation().stop();
			return;
		}
		if (this.distanceToSqr(owner) > 30 * 30) {
			Compat.snap(this, owner.getX(), owner.getY() + 2, owner.getZ(), this.getYRot(), 0F);
		}
		// Ha a gazda áll, a bagoly leszáll mellé; ha mozog, a válla fölött repül.
		boolean moving = owner.getDeltaMovement().horizontalDistanceSqr() > 0.002 || this.distanceToSqr(owner) > 36;
		if (moving) {
			this.setNoGravity(true);
			this.getNavigation().stop();
			double yaw = Math.toRadians(owner.getYRot() - 130.0);
			Vec3 desired = owner.position().add(-Math.sin(yaw) * 1.8, 2.3 + Math.sin(this.tickCount * 0.1) * 0.25, Math.cos(yaw) * 1.8);
			Vec3 dir = desired.subtract(this.position());
			Vec3 motion = this.getDeltaMovement().scale(0.7).add(dir.scale(0.09));
			if (motion.length() > 0.9) motion = motion.normalize().scale(0.9);
			this.setDeltaMovement(motion);
			faceMotion(motion);
		} else {
			this.setNoGravity(false);
			if (this.distanceToSqr(owner) > 9) this.getNavigation().moveTo(owner, 1.0);
			this.getLookControl().setLookAt(owner, 30F, 30F);
		}
	}

	/** Vad bagoly: ül, forgatja a fejét; ha valaki nem lopakodva közelít, elrepül. */
	private void wild(ServerLevel level) {
		if (fleeTicks > 0) {
			fleeTicks--;
			this.setNoGravity(true);
			this.getNavigation().stop();
			Player near = level.getNearestPlayer(this, 16.0);
			Vec3 away = near == null ? this.getLookAngle() : this.position().subtract(near.position()).normalize();
			Vec3 motion = this.getDeltaMovement().scale(0.85).add(away.x * 0.06, 0.035, away.z * 0.06);
			if (motion.length() > 0.6) motion = motion.normalize().scale(0.6);
			this.setDeltaMovement(motion);
			faceMotion(motion);
			if (fleeTicks == 0) this.setNoGravity(false);
			return;
		}
		this.setNoGravity(false);
		Player near = level.getNearestPlayer(this, 5.0);
		if (near != null && !near.isShiftKeyDown() && !near.isSpectator() && !holdsCrystal(near) || this.hurtTime > 0) {
			fleeTicks = 60 + this.random.nextInt(60);
			this.setDeltaMovement(this.getDeltaMovement().add(0, 0.5, 0));
			this.playSound(SoundEvents.PARROT_FLY, 1.0F, 0.5F);
		}
	}

	private static boolean holdsCrystal(Player player) {
		return player.getMainHandItem().is(ModItems.SOUL_CRYSTAL) || player.getOffhandItem().is(ModItems.SOUL_CRYSTAL);
	}

	private void faceMotion(Vec3 motion) {
		if (motion.horizontalDistanceSqr() < 1.0E-4) return;
		float yaw = (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0F;
		this.setYRot(yaw);
		this.yBodyRot = yaw;
	}

	/** Figyelmeztetés: Herobrine a közelben. */
	private void watch(ServerLevel level, ServerPlayer owner) {
		Entity hero = HauntDirector.getActive(level.getServer());
		if (hero == null || hero.level() != owner.level() || hero.distanceToSqr(owner) > SENSE * SENSE) return;
		double dx = hero.getX() - owner.getX(), dz = hero.getZ() - owner.getZ();
		int distance = (int) Math.sqrt(dx * dx + dz * dz);
		Compat.actionBar(owner, Component.translatable("entity.herobrine.soul_owl.warn", distance, ShadowCompassItem.direction(dx, dz))
				.withStyle(ChatFormatting.AQUA));
		if (warnCooldown <= 0) {
			warnCooldown = 20 * 12;
			this.playSound(ModSounds.OWL_HOOT, 1.2F, 0.95F + this.random.nextFloat() * 0.1F);
			level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.8, this.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
			Achievements.award(owner, "night_watch");
		}
		this.getLookControl().setLookAt(hero, 90F, 90F);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!isTame() && stack.is(ModItems.SOUL_CRYSTAL)) {
			if (!this.level().isClientSide() && this.level() instanceof ServerLevel level) {
				if (!player.isCreative()) stack.shrink(1);
				if (this.random.nextInt(3) == 0) {
					setOwner(player.getUUID());
					fleeTicks = 0;
					this.setNoGravity(false);
					level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.7, this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
					this.playSound(ModSounds.OWL_HOOT, 1.0F, 1.2F);
					if (player instanceof ServerPlayer sp) {
						Compat.actionBar(sp, Component.translatable("entity.herobrine.soul_owl.tamed").withStyle(ChatFormatting.AQUA));
						Achievements.award(sp, "owl_friend");
					}
				} else {
					level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.7, this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (player.getUUID().equals(owner()) && player.isShiftKeyDown() && stack.isEmpty()) {
			if (!this.level().isClientSide()) {
				boolean sit = Compat.tags(this).contains(SIT);
				if (sit) this.removeTag(SIT);
				else this.addTag(SIT);
				if (player instanceof ServerPlayer sp) {
					Compat.actionBar(sp, Component.translatable(sit ? "entity.herobrine.soul_owl.follow" : "entity.herobrine.soul_owl.sit").withStyle(ChatFormatting.AQUA));
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	/** Éjszaka vagy sötétben repül-e (a modell ehhez igazítja a szárnyakat). */
	public boolean flying() {
		return !this.onGround();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.random.nextInt(4) == 0 ? ModSounds.OWL_HOOT : null;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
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
	public float getVoicePitch() {
		return 0.8F;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return !isTame() && distance > 96.0 * 96.0;
	}
}
