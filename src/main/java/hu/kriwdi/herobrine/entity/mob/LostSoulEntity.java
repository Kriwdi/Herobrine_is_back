package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elveszett lélek: Herobrine egykori áldozata. Békés, lebeg, kerüli az embereket.
 * Ha adsz neki egy aranyrögöt, megszabadul: tapasztalatot kapsz, és csökken a kísértésed.
 */
public class LostSoulEntity extends PathfinderMob {
	public LostSoulEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 10, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.FLYING_SPEED, 0.35);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.0, 1.3));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 0.8));
	}

	public static final int SOUL_NAMES = 16;
	public static final int SOUL_MEMORIES = 12;

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.GOLD_NUGGET)) {
			return super.mobInteract(player, hand);
		}
		if (this.level() instanceof ServerLevel level && player instanceof ServerPlayer serverPlayer) {
			stack.consume(1, player);
			level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.5, this.getZ(), 25, 0.3, 0.5, 0.3, 0.05);
			level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.2, 0.6, 0.2, 0.08);
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.2F);
			ExperienceOrb.award(level, this.position(), 12);
			HauntData data = HauntData.get(level.getServer());
			PlayerHaunt haunt = data.player(serverPlayer.getUUID());
			if (haunt.level() > 1F) {
				float was = haunt.level();
				haunt.setLevel(Math.max(1F, haunt.level() - 3F));
				hu.kriwdi.herobrine.haunt.HauntLog.note(serverPlayer, haunt.level() - was, "soul");
				data.setDirty();
			}
			hu.kriwdi.herobrine.haunt.Achievements.award(serverPlayer, "redemption");
			// A lélek elmondja a nevét és egy emlékét; mindkettő a Naplóba kerül.
			int name = this.random.nextInt(SOUL_NAMES), memory = this.random.nextInt(SOUL_MEMORIES);
			if (haunt.souls.size() < 40) haunt.souls.add(name + ":" + memory);
			data.setDirty();
			serverPlayer.sendOverlayMessage(Component.translatable("entity.herobrine.lost_soul.named",
					Component.translatable("soul.herobrine.name." + name)).withStyle(ChatFormatting.AQUA));
			serverPlayer.sendSystemMessage(Component.translatable("soul.herobrine.memory." + memory).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
			this.discard();
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return true;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("lost_soul", "ambient");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("lost_soul", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("lost_soul", "death");
	}

	/** Lebegő, hullámzó sodródás: lassú fel-le ringás, mintha a lélek nem érné el teljesen a világot. */
	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide() && this.isAlive()) {
			double bob = Math.sin((this.tickCount + this.getId() * 7) * 0.08) * 0.012;
			this.setDeltaMovement(this.getDeltaMovement().add(0, bob, 0));
		}
	}
}
