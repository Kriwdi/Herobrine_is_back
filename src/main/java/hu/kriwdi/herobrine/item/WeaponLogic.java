package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.NullBossEntity;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Az új fegyverek és az árnyit páncél közös (verziófüggetlen) logikája.
 * - Áldott kard: Herobrine szolgái, a fehér szemű lények és maguk a "nagyok" ellen extra sebzés.
 * - Lélekkasza: suhintás (a cél körüli ellenfeleket is eltalálja), a megölt lények lelkét begyűjti; jobb klikkel elengedi őket.
 * - Null-tőr: találat után a célpont háta mögé villansz.
 * - Árnyit páncél (teljes készlet): sötétben a lények nehezen vesznek észre.
 */
public final class WeaponLogic {
	public static final int MAX_SOULS = 12;

	public static boolean isUnholy(Entity entity) {
		return entity instanceof HeroMob || entity instanceof HerobrineEntity || entity instanceof HerobrineBossEntity
				|| entity instanceof NullBossEntity || entity instanceof Mob mob && Corruption.hasWhiteEyes(mob);
	}

	// ---------------- Áldott kard ----------------

	public static float blessedBonus(Entity victim) {
		return isUnholy(victim) ? 7.0F : 0.0F;
	}

	public static void blessedHit(LivingEntity target, LivingEntity attacker) {
		if (!(target.level() instanceof ServerLevel level) || !isUnholy(target)) return;
		level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 12, 0.3, 0.4, 0.3, 0.05);
		level.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.6F);
	}

	// ---------------- Lélekkasza ----------------

	public static int souls(ItemStack stack) {
		return Compat.customInt(stack, "Souls");
	}

	public static void scytheHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!(target.level() instanceof ServerLevel level)) return;
		Vec3 look = attacker.getLookAngle().multiply(1, 0, 1).normalize();
		double damage = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6;
		for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2.5, 0.5, 2.5),
				e -> e != target && e != attacker && e.isAlive() && e instanceof Enemy)) {
			Vec3 to = other.position().subtract(attacker.position()).multiply(1, 0, 1).normalize();
			if (to.dot(look) < 0.2) continue;
			Compat.hurt(other, attacker instanceof Player player ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(attacker), (float) damage);
			level.sendParticles(ParticleTypes.SOUL, other.getX(), other.getY() + 1, other.getZ(), 4, 0.2, 0.3, 0.2, 0.02);
		}
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 1, 0, 0, 0, 0);
		if (target.isDeadOrDying()) {
			int souls = souls(stack);
			if (souls < MAX_SOULS) {
				Compat.setCustomInt(stack, "Souls", souls + 1);
				level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 0.8, target.getZ(), 10, 0.2, 0.4, 0.2, 0.05);
				level.playSound(null, attacker.blockPosition(), hu.kriwdi.herobrine.ModSounds.CHIME, SoundSource.PLAYERS, 0.8F, 1.5F);
			}
		}
	}

	/** Jobb klikk: a begyűjtött lelkek gyógyítanak, és lélektűzzel megégetik a közeli ellenfeleket. */
	public static boolean releaseSouls(ServerLevel level, Player player, ItemStack stack) {
		int souls = souls(stack);
		if (souls <= 0) return false;
		Compat.setCustomInt(stack, "Souls", 0);
		player.heal(souls * 1.5F);
		for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5.0), e -> e instanceof Enemy && e.isAlive())) {
			Compat.hurt(enemy, level.damageSources().indirectMagic(player, player), 1.5F * souls);
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, enemy.getX(), enemy.getY() + 1, enemy.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
		}
		for (int i = 0; i < 36; i++) {
			double a = i * Math.PI * 2 / 36;
			level.sendParticles(ParticleTypes.SOUL, player.getX() + Math.cos(a) * 3, player.getY() + 0.3, player.getZ() + Math.sin(a) * 3, 1, 0, 0.2, 0, 0.02);
		}
		level.playSound(null, player.blockPosition(), hu.kriwdi.herobrine.ModSounds.WHISPER, SoundSource.PLAYERS, 1.5F, 0.8F);
		if (player instanceof ServerPlayer serverPlayer) {
			Compat.actionBar(serverPlayer, Component.translatable("item.herobrine_visszateres.soul_scythe.released", souls).withStyle(ChatFormatting.AQUA));
		}
		Compat.cooldown(player, stack, 40);
		return true;
	}

	// ---------------- Null-tőr ----------------

	public static void daggerHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!(attacker instanceof ServerPlayer player) || !(target.level() instanceof ServerLevel level) || Compat.onCooldown(player, stack)) return;
		Compat.cooldown(player, stack, 50);
		Scheduler.later(1, () -> {
			if (!target.isAlive() || !player.isAlive() || player.level() != level) return;
			Vec3 back = target.getLookAngle().multiply(1, 0, 1);
			if (back.lengthSqr() < 1.0E-4) back = player.position().subtract(target.position()).multiply(-1, 0, -1);
			Vec3 spot = target.position().subtract(back.normalize().scale(target.getBbWidth() * 0.5 + 1.2));
			BlockPos feet = BlockPos.containing(spot);
			if (!level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())) return;
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
			player.teleportTo(spot.x, target.getY(), spot.z);
			level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 20, 0.3, 0.6, 0.3, 0.3);
			level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.6F);
			target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 30, 1));
		});
	}

	// ---------------- Árnyit páncél ----------------

	public static boolean fullShadowite(LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SHADOWITE_HELMET)
				&& entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SHADOWITE_CHESTPLATE)
				&& entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SHADOWITE_LEGGINGS)
				&& entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SHADOWITE_BOOTS);
	}

	/** Másodpercenként: teljes árnyit páncélban, sötétben a távolabbi lények elveszítik a nyomodat. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!fullShadowite(player) || !(player.level() instanceof ServerLevel level)) continue;
			if (level.getMaxLocalRawBrightness(player.blockPosition()) >= 8) continue;
			if (player.tickCount % 60 == 0) {
				level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.2, player.getZ(), 3, 0.3, 0.1, 0.3, 0.0);
			}
			for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), m -> m.getTarget() == player)) {
				if (mob.distanceToSqr(player) > 6.0 * 6.0 && player.getRandom().nextFloat() < 0.6F) {
					mob.setTarget(null);
					mob.getNavigation().stop();
				}
			}
		}
	}

	private WeaponLogic() {
	}
}
