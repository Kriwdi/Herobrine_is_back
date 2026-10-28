package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.item.WeaponLogic;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** Szent nyílvessző: fénycsíkot húz, a tisztátalan lényeket sokkal nagyobb erővel sebzi és megvilágítja. */
public class HolyArrowEntity extends AbstractArrow {
	public HolyArrowEntity(EntityType<? extends HolyArrowEntity> type, Level level) {
		super(type, level);
	}

	public HolyArrowEntity(Level level, LivingEntity owner, ItemStack pickup, ItemStack weapon) {
		super(ModEntities.HOLY_ARROW, owner, level, pickup, weapon);
	}

	public HolyArrowEntity(Level level, double x, double y, double z, ItemStack pickup, ItemStack weapon) {
		super(ModEntities.HOLY_ARROW, x, y, z, level, pickup, weapon);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel level && this.tickCount % 2 == 0 && this.getDeltaMovement().lengthSqr() > 0.01) {
			level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0.0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		if (WeaponLogic.isUnholy(result.getEntity())) {
			this.setBaseDamage(7.0);
			if (this.level() instanceof ServerLevel level) {
				level.sendParticles(ParticleTypes.END_ROD, result.getEntity().getX(), result.getEntity().getY() + 1, result.getEntity().getZ(), 16, 0.3, 0.5, 0.3, 0.08);
			}
		}
		super.onHitEntity(result);
		if (result.getEntity() instanceof LivingEntity living) {
			living.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 100, 0), this.getEffectSource());
		}
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(ModItems.HOLY_ARROW);
	}
}
