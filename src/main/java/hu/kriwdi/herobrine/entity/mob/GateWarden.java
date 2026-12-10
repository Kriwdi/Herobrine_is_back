package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A Kapuőr: a kastély kapujának mini-bossa, a Hóhér felturbózott változata (450 élet, vörös boss-csík).
 * Képességei: lánccal magához rántja a távoli célpontot, tűzgyűrűt gyújt maga körül, félholtan lovagokat hív,
 * és negyed életnél megvadul. (A Hóhér entitását használja egy jelölővel, így mindkét verzión ugyanaz a kód.)
 */
public final class GateWarden {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(GateWarden::reset);
	}

	public static final String TAG = "hb_warden";
	private static final Map<UUID, int[]> COOLDOWNS = new HashMap<>();

	public static void spawn(ServerLevel level, BlockPos pos, RandomSource random) {
		var entity = Compat.createForStructure(ModEntities.EXECUTIONER, level);
		if (entity == null) return;
		Compat.snap(entity, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		Compat.finalizeSpawn(entity, level, true);
		entity.addTag(TAG);
		entity.setCustomName(Component.translatable("entity.herobrine.gate_warden"));
		var health = entity.getAttribute(Attributes.MAX_HEALTH);
		if (health != null) health.setBaseValue(450.0);
		var attack = entity.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attack != null) attack.setBaseValue(9.0);
		entity.setHealth(450F);
		entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
		entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
		entity.setPersistenceRequired();
		level.addFreshEntity(entity);
	}

	/** A Hóhér AI-lépéséből, ha ő a kapuőr. */
	public static void tick(Mob self, ServerLevel level, LivingEntity target) {
		int[] cd = COOLDOWNS.computeIfAbsent(self.getUUID(), id -> new int[]{80, 160, 0});
		if (cd[0] > 0) cd[0]--;
		if (cd[1] > 0) cd[1]--;
		double dist = self.distanceTo(target);
		// Lánc: magához rántja a távoli célpontot
		if (cd[0] <= 0 && dist > 4 && dist < 16 && self.hasLineOfSight(target)) {
			Vec3 from = target.position().add(0, 1, 0);
			Vec3 to = self.position().add(0, 1.5, 0);
			for (int i = 0; i <= 12; i++) {
				Vec3 p = from.lerp(to, i / 12.0);
				level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
			}
			Vec3 pull = to.subtract(from).normalize().scale(Math.min(2.0, dist * 0.18));
			target.setDeltaMovement(pull.x, 0.35, pull.z);
			Compat.needsSync(target);
			target.addEffect(new MobEffectInstance(Compat.SLOWNESS, 40, 2));
			level.playSound(null, self.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 1.6F);
			Compat.swing(self);
			cd[0] = 160;
		}
		// Tűzgyűrű maga körül
		if (cd[1] <= 0 && dist < 6) {
			BlockPos c = self.blockPosition();
			for (int i = 0; i < 20; i++) {
				double angle = i * Math.PI * 2 / 20;
				BlockPos pos = c.offset((int) Math.round(Math.cos(angle) * 3.5), 0, (int) Math.round(Math.sin(angle) * 3.5));
				if (level.isEmptyBlock(pos) && Build.solid(level, pos.below())) level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
			}
			for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, self.getBoundingBox().inflate(4.5), e -> e != self && !(e instanceof Mob))) {
				Compat.hurt(near, self.damageSources().mobAttack(self), 6F);
				near.setRemainingFireTicks(80);
			}
			level.sendParticles(ParticleTypes.FLAME, self.getX(), self.getY() + 0.3, self.getZ(), 60, 3.0, 0.2, 3.0, 0.05);
			level.playSound(null, self.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.6F);
			cd[1] = 240;
		}
		// Félholtan lovagokat hív (egyszer)
		if (cd[2] == 0 && self.getHealth() < self.getMaxHealth() * 0.5F) {
			cd[2] = 1;
			for (int i = 0; i < 3; i++) {
				var knight = Compat.create(ModEntities.KNIGHT, level);
				if (knight == null) continue;
				BlockPos pos = self.blockPosition().offset(self.getRandom().nextInt(7) - 3, 0, self.getRandom().nextInt(7) - 3);
				Compat.snap(knight, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
				Compat.finalizeSpawn(knight, level, false);
				knight.setTarget(target);
				level.addFreshEntity(knight);
				level.sendParticles(ParticleTypes.LARGE_SMOKE, knight.getX(), knight.getY() + 1, knight.getZ(), 12, 0.3, 0.6, 0.3, 0.01);
			}
		}
		if (self.getHealth() < self.getMaxHealth() * 0.25F && !self.hasEffect(Compat.STRENGTH)) {
			self.addEffect(new MobEffectInstance(Compat.STRENGTH, -1, 1, false, false));
		}
	}

	public static void forget(Mob self) {
		COOLDOWNS.remove(self.getUUID());
	}

	public static void reset() {
		COOLDOWNS.clear();
	}

	private GateWarden() {
	}
}
