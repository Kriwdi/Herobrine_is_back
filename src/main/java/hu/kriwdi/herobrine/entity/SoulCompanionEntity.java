package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Achievements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Lélektárs: a rituális asztalon kiszabadított lélek, aki a gazdája mellett lebeg. Lélektűzzel megégeti a közeli
 * ellenfeleket, lassan gyógyítja a megsebzett gazdáját. Guggolva, üres kézzel kattintva: várakozik / követ.
 * A gazdáját az entitás címkéi tárolják, így mentéskor is megmarad.
 */
public class SoulCompanionEntity extends PathfinderMob {
	private static final String OWNER = "herobrine_owner:";
	private static final String STAY = "herobrine_stay";

	public SoulCompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 30.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	public static void summon(ServerLevel level, BlockPos pos) {
		Player owner = level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 10.0, false);
		SoulCompanionEntity companion = Compat.create(ModEntities.SOUL_COMPANION, level);
		if (companion == null) return;
		Compat.snap(companion, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 0F, 0F);
		if (owner != null) {
			companion.setOwner(owner.getUUID());
			if (owner instanceof ServerPlayer serverPlayer) Achievements.award(serverPlayer, "soul_bond");
		}
		level.addFreshEntity(companion);
	}

	public void setOwner(UUID id) {
		Compat.tags(this).removeIf(tag -> tag.startsWith(OWNER));
		this.addTag(OWNER + id);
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

	@Override
	protected void registerGoals() {
	}

	@Override
	public void tick() {
		super.tick();
		this.setNoGravity(true);
		this.resetFallDistance();
		if (this.level() instanceof ServerLevel level) serverTick(level);
		else if (this.random.nextInt(4) == 0) {
			this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + (this.random.nextDouble() - 0.5) * 0.4, this.getY() + 0.3,
					this.getZ() + (this.random.nextDouble() - 0.5) * 0.4, 0, -0.01, 0);
		}
	}

	private void serverTick(ServerLevel level) {
		UUID id = owner();
		ServerPlayer owner = id == null ? null : level.getServer().getPlayerList().getPlayer(id);
		if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(1.0F);
		boolean stay = Compat.tags(this).contains(STAY);
		if (owner == null || owner.level() != level || !owner.isAlive() || stay) {
			Vec3 drift = this.getDeltaMovement().scale(0.8).add(0, Math.sin(this.tickCount * 0.05) * 0.005, 0);
			this.setDeltaMovement(drift);
			return;
		}
		if (this.distanceToSqr(owner) > 28 * 28) {
			Compat.snap(this, owner.getX(), owner.getY() + 2, owner.getZ(), this.getYRot(), 0F);
		}
		double yaw = Math.toRadians(owner.getYRot() + 140.0);
		Vec3 desired = owner.position().add(-Math.sin(yaw) * 1.6, 1.9 + Math.sin(this.tickCount * 0.08) * 0.2, Math.cos(yaw) * 1.6);
		Vec3 dir = desired.subtract(this.position());
		Vec3 motion = this.getDeltaMovement().scale(0.7).add(dir.scale(0.08));
		if (motion.length() > 0.8) motion = motion.normalize().scale(0.8);
		this.setDeltaMovement(motion);
		this.getLookControl().setLookAt(owner, 20F, 20F);
		if (this.tickCount % 40 == 0) {
			LivingEntity target = null;
			double best = 64.0;
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(8.0), e -> e instanceof Enemy && e.isAlive())) {
				double d = e.distanceToSqr(this);
				if (d < best) {
					best = d;
					target = e;
				}
			}
			if (target != null) soulBolt(level, owner, target);
		}
		if (this.tickCount % 200 == 0 && owner.getHealth() < owner.getMaxHealth() * 0.5F) {
			owner.heal(3.0F);
			level.sendParticles(ParticleTypes.SOUL, owner.getX(), owner.getY() + 1, owner.getZ(), 12, 0.3, 0.5, 0.3, 0.03);
			this.playSound(SoundEvents.ALLAY_ITEM_GIVEN, 0.8F, 1.0F);
		}
	}

	private void soulBolt(ServerLevel level, ServerPlayer owner, LivingEntity target) {
		Vec3 from = this.position().add(0, 0.5, 0), to = target.position().add(0, target.getBbHeight() * 0.5, 0);
		Vec3 step = to.subtract(from).scale(1.0 / 12);
		for (int i = 0; i <= 12; i++) {
			Vec3 p = from.add(step.scale(i));
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
		}
		Compat.hurt(target, level.damageSources().indirectMagic(this, owner), 4.0F);
		this.playSound(hu.kriwdi.herobrine.ModSounds.CHIME, 0.6F, 1.6F);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (player.getUUID().equals(owner()) && player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
			if (!this.level().isClientSide()) {
				boolean stay = Compat.tags(this).contains(STAY);
				if (stay) this.removeTag(STAY);
				else this.addTag(STAY);
				if (player instanceof ServerPlayer serverPlayer) {
					Compat.actionBar(serverPlayer, Component.translatable(stay ? "entity.herobrine_visszateres.soul_companion.follow" : "entity.herobrine_visszateres.soul_companion.stay")
							.withStyle(ChatFormatting.AQUA));
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
	}

	@Override
	public float getVoicePitch() {
		return 0.7F;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}
}
