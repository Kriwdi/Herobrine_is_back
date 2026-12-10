package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Herobrine híve: csuklyás, fehér szemű kultista. A struktúráit őrzi,
 * és sötétséget borít a célpontjára.
 */
public class CultistEntity extends Monster implements HeroMob {
	private int castCooldown = 100;

	public CultistEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 32.0)
				.add(Attributes.MOVEMENT_SPEED, 0.29)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
				(target, lvl) -> !isDeserter() && hu.kriwdi.herobrine.haunt.Appeasement.NOT_APPEASED.test(target) && !hu.kriwdi.herobrine.haunt.Standing.cultFriendly(target)));
	}

	/** Dezertőr: elhagyta a kultuszt, nem támad, és egyszer megajándékozza Herobrine barátját. */
	public boolean isDeserter() {
		return this.entityTags().contains(hu.kriwdi.herobrine.haunt.Deserter.TAG);
	}

	@Override
	protected net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
		if (isDeserter() && !this.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
			hu.kriwdi.herobrine.haunt.Deserter.talk(this, serverPlayer);
			return net.minecraft.world.InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected void customServerAiStep(ServerLevel aiLevel) {
		super.customServerAiStep(aiLevel);
		if (isDeserter()) {
			hu.kriwdi.herobrine.haunt.Deserter.tick(this, aiLevel);
			return;
		}
		if (castCooldown > 0) {
			castCooldown--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target instanceof ServerPlayer player && this.distanceToSqr(player) < 14 * 14 && this.hasLineOfSight(player)) {
			// Sötétség-átok: elhomályosítja a látást, és lelassít.
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), this);
			WorldUtil.playTo(player, ModSounds.WHISPER, 0.9F, 0.7F + this.random.nextFloat() * 0.2F);
			((ServerLevel) this.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
					this.getX(), this.getEyeY(), this.getZ(), 12, 0.3, 0.3, 0.3, 0.01);
			castCooldown = 160 + this.random.nextInt(120);
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level().dimension() == Level.NETHER && source.getEntity() instanceof Player
				&& this.random.nextFloat() < hu.kriwdi.herobrine.config.HerobrineConfig.get().cultistMapChance) {
			this.spawnAtLocation((ServerLevel) this.level(), new net.minecraft.world.item.ItemStack(hu.kriwdi.herobrine.ModItems.FORGOTTEN_MAP));
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("cultist", "ambient");
	}

	@Override
	public int getAmbientSoundInterval() {
		return 240;
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("cultist", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("cultist", "death");
	}
}
