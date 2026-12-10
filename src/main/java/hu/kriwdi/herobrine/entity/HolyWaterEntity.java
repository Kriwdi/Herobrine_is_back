package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/**
 * Eldobott szentelt víz. A becsapódás körül:
 * - Herobrine azonnal eltűnik, és egy ideig nem tér vissza a dobóhoz,
 * - a megszállt / fertőzött mobok megtisztulnak,
 * - Herobrine hívei sebződnek.
 */
public class HolyWaterEntity extends ThrowableItemProjectile {
	public HolyWaterEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public HolyWaterEntity(Level level, LivingEntity thrower, net.minecraft.world.item.ItemStack stack) {
		super(ModEntities.HOLY_WATER, thrower, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.HOLY_WATER;
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!(this.level() instanceof ServerLevel level)) {
			return;
		}
		AABB area = this.getBoundingBox().inflate(3.5, 2.0, 3.5);
		boolean banished = false;
		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
			if (entity instanceof HerobrineEntity herobrine) {
				herobrine.vanish();
				banished = true;
			} else if (entity instanceof CultistEntity cultist) {
				cultist.hurtServer(level, this.damageSources().indirectMagic(this, this.getOwner()), 10.0F);
			} else if (entity instanceof Mob mob) {
				Corruption.purge(level, mob);
			}
		}
		if (banished && this.getOwner() instanceof ServerPlayer player) {
			// Egy ideig békén hagyja a dobót.
			HauntData data = HauntData.get(level.getServer());
			PlayerHaunt haunt = data.player(player.getUUID());
			haunt.lastAppearTick = level.getServer().getTickCount() + 20L * 60 * 4;
			hu.kriwdi.herobrine.haunt.HauntLog.change(player, haunt, -1.0F, "holy_water");
			data.setDirty();
			hu.kriwdi.herobrine.haunt.Achievements.award(player, "begone");
		}
		level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 40, 1.0, 0.3, 1.0, 0.1);
		level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.3, this.getZ(), 15, 0.8, 0.4, 0.8, 0.02);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.2F);
		this.discard();
	}
}
