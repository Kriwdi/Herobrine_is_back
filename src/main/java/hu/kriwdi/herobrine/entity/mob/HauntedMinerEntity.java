package hu.kriwdi.herobrine.entity.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Kísértet bányász: aki túl mélyre ásott, és Herobrine-ra talált. Áttetsző, csákánnyal üt,
 * és bányászási fáradtságot okoz.
 */
public class HauntedMinerEntity extends HeroMonster {
	public HauntedMinerEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 8;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 26.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.ARMOR, 2.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextFloat() < 0.2F ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.04F);
	}

	@Override
	public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
			DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason,
			net.minecraft.world.entity.SpawnGroupData data) {
		data = super.finalizeSpawn(level, difficulty, reason, data);
		this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
		if (reason != net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE && level.getRandom().nextFloat() < 0.3F) this.addTag(GUIDE);
		return data;
	}

	private static final String GUIDE = "hb_guide";
	private static final java.util.Set<net.minecraft.world.level.block.Block> VALUABLE = java.util.Set.of(
			net.minecraft.world.level.block.Blocks.DIAMOND_ORE, net.minecraft.world.level.block.Blocks.DEEPSLATE_DIAMOND_ORE,
			net.minecraft.world.level.block.Blocks.EMERALD_ORE, net.minecraft.world.level.block.Blocks.DEEPSLATE_EMERALD_ORE,
			net.minecraft.world.level.block.Blocks.REDSTONE_ORE, net.minecraft.world.level.block.Blocks.DEEPSLATE_REDSTONE_ORE,
			net.minecraft.world.level.block.Blocks.LAPIS_ORE, net.minecraft.world.level.block.Blocks.DEEPSLATE_LAPIS_ORE);
	/** Vezető: nem támad azonnal, hanem elvezet egy érclelőhelyhez… ahol csapda vár. */
	private net.minecraft.core.BlockPos oreSpot;
	private boolean sprung;

	private boolean isGuide() {
		return this.entityTags().contains(GUIDE);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.tickCount % 40 == 0) pushMinecart(level);
		if (!isGuide() || sprung) return;
		net.minecraft.world.entity.player.Player player = level.getNearestPlayer(this, 20);
		if (player == null || player.isCreative() || player.isSpectator()) return;
		this.setTarget(null);
		if (oreSpot == null && this.tickCount % 20 == 0) oreSpot = findOre(level);
		if (oreSpot == null) {
			// Nincs érc a közelben: feladja a színjátékot.
			this.removeTag(GUIDE);
			return;
		}
		double toOre = this.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(oreSpot));
		double playerToOre = player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(oreSpot));
		if (playerToOre < 9) {
			springTrap(level, player);
			return;
		}
		if (this.tickCount % 10 == 0) {
			// Előre megy, de bevárja a játékost; néha hátranéz.
			if (this.distanceToSqr(player) > 12 * 12) {
				this.getNavigation().stop();
				this.getLookControl().setLookAt(player);
			} else if (toOre > 4) {
				this.getNavigation().moveTo(oreSpot.getX() + 0.5, oreSpot.getY(), oreSpot.getZ() + 0.5, 0.8);
			} else {
				this.getNavigation().stop();
				this.getLookControl().setLookAt(player);
			}
			if (this.random.nextInt(6) == 0) this.playSound(SoundEvents.STONE_HIT, 0.5F, 0.7F);
		}
	}

	/** Közeli érc (gyémánt, arany, smaragd, vörös kő, lazurit) 16 blokkon belül. */
	private net.minecraft.core.BlockPos findOre(ServerLevel level) {
		net.minecraft.core.BlockPos center = this.blockPosition();
		net.minecraft.core.BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-16, -6, -16), center.offset(16, 6, 16))) {
			var state = level.getBlockState(pos);
			if (state.is(net.minecraft.tags.BlockTags.GOLD_ORES) || VALUABLE.contains(state.getBlock())) {
				double d = pos.distSqr(center);
				if (d > 16 && d < bestDist) {
					bestDist = d;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	/** A csapda: eloltja a látást, a fal mögül árnyékok jönnek, a bányász pedig nevetve rátámad. */
	private void springTrap(ServerLevel level, net.minecraft.world.entity.player.Player player) {
		sprung = true;
		this.removeTag(GUIDE);
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0), this);
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0), this);
		this.playSound(hu.kriwdi.herobrine.ModSounds.BOSS_LAUGH, 1.0F, 1.4F);
		for (int i = 0; i < 2 + this.random.nextInt(2); i++) {
			ShadeEntity shade = hu.kriwdi.herobrine.entity.ModEntities.SHADE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (shade == null) continue;
			net.minecraft.core.BlockPos pos = hu.kriwdi.herobrine.haunt.WorldUtil.findStandPos(level, (net.minecraft.server.level.ServerPlayer) player, 3, 7, false, false);
			if (pos == null) continue;
			shade.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
			shade.setTarget(player);
			level.addFreshEntity(shade);
		}
		this.setTarget(player);
	}

	/** Üres csillét lök meg a sínen, ha van a közelben: guruló kocsi a sötét tárnában. */
	private void pushMinecart(ServerLevel level) {
		if (this.random.nextInt(3) != 0) return;
		for (net.minecraft.world.entity.vehicle.minecart.AbstractMinecart cart : level.getEntitiesOfClass(
				net.minecraft.world.entity.vehicle.minecart.AbstractMinecart.class, this.getBoundingBox().inflate(3), c -> !c.isVehicle())) {
			net.minecraft.world.phys.Vec3 dir = cart.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.6);
			cart.setDeltaMovement(cart.getDeltaMovement().add(dir));
			this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
			level.playSound(null, cart.blockPosition(), SoundEvents.MINECART_RIDING, net.minecraft.sounds.SoundSource.NEUTRAL, 0.6F, 0.7F);
			return;
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel hurtLevel, Entity target) {
		boolean hit = super.doHurtTarget(hurtLevel, target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 200, 1), this);
		}
		return hit;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("haunted_miner", "ambient");
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return hu.kriwdi.herobrine.ModSounds.mob("haunted_miner", "hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hu.kriwdi.herobrine.ModSounds.mob("haunted_miner", "death");
	}
}
