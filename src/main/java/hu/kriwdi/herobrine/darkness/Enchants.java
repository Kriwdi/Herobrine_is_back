package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

/**
 * A mod enchantjai. A sebzés-bónuszok adatból jönnek (data/herobrine/enchantment), a többi képesség innen:
 * - Belső fény (mellvért): lassabban telik a Sötétség-mérő.
 * - Remény (sisak): a Sötétségben is lassan gyógyulsz.
 * - Fényhozó (kard): ahol megütöd az ellenfelet, egy időre fény marad.
 * - Vakvilág (átkos): nagy sebzés, de amíg a kezedben van, sötét a kép (éjjellátás nélkül).
 * - Void-éhség (átkos): minden ütés gyógyít, de gyorsan éhezel tőle.
 * - Lélekgyűjtő: a megölt lényekből több tapasztalat.
 * - Visszhang (sisak): időnként érzékeled a közeli ellenséges lényeket (felvillannak).
 */
public final class Enchants {
	public static final String INNER_LIGHT = "inner_light", HOPE = "hope", LIGHT_BRINGER = "light_bringer", BLIND_WORLD = "blind_world",
			VOID_HUNGER = "void_hunger", SOUL_HARVEST = "soul_harvest", ECHO_SENSE = "echo_sense";

	public static int level(LivingEntity entity, EquipmentSlot slot, String id) {
		return Compat.enchantLevel(entity.level(), id, entity.getItemBySlot(slot));
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		boolean pulse = server.getTickCount() % 100 < 20;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || !player.isAlive()) continue;
			if (level(player, EquipmentSlot.MAINHAND, BLIND_WORLD) > 0 && !player.hasEffect(MobEffects.NIGHT_VISION)) {
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
			}
			int echo = level(player, EquipmentSlot.HEAD, ECHO_SENSE);
			if (echo > 0 && pulse) {
				for (Monster m : player.level().getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(10.0 * echo))) {
					m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, false));
				}
			}
			int hope = level(player, EquipmentSlot.HEAD, HOPE);
			if (hope > 0 && Darkness.isIn(player.level()) && server.getTickCount() % (hope >= 2 ? 40 : 80) < 20) {
				player.heal(1.0F);
			}
		}
	}

	/** A Belső fény enchant szintje (0-3): ennyi ötöddel ritkábban nő a Sötétség-mérő. */
	public static int innerLight(ServerPlayer player) {
		return level(player, EquipmentSlot.CHEST, INNER_LIGHT);
	}

	/** Közelharci találatkor (az ALLOW_DAMAGE eseményből; a sebzést nem módosítja). */
	public static void onHit(LivingEntity victim, DamageSource source) {
		if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return;
		if (!(victim.level() instanceof ServerLevel level)) return;
		if (level(attacker, EquipmentSlot.MAINHAND, LIGHT_BRINGER) > 0) {
			BlockPos at = BlockPos.containing(victim.getEyePosition());
			if (level.getBlockState(at).isAir()) {
				level.setBlock(at, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 11), 3);
				level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.02);
				Scheduler.later(200, () -> {
					if (level.getBlockState(at).is(Blocks.LIGHT)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
				});
			}
		}
		if (level(attacker, EquipmentSlot.MAINHAND, VOID_HUNGER) > 0) {
			attacker.heal(1.5F);
			if (attacker instanceof Player player) player.causeFoodExhaustion(3.0F);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, attacker.getX(), attacker.getY() + 1, attacker.getZ(), 6, 0.3, 0.5, 0.3, 0.02);
		}
	}

	/** Ölés után. */
	public static void onKill(LivingEntity victim, DamageSource source) {
		if (!(source.getEntity() instanceof ServerPlayer killer) || victim instanceof Player) return;
		int harvest = level(killer, EquipmentSlot.MAINHAND, SOUL_HARVEST);
		if (harvest > 0 && victim.level() instanceof ServerLevel level) {
			ExperienceOrb.award(level, victim.position(), 2 + harvest * 3);
			level.sendParticles(ParticleTypes.SOUL, victim.getX(), victim.getY() + 1, victim.getZ(), 4 + harvest * 2, 0.3, 0.5, 0.3, 0.02);
		}
	}

	private Enchants() {
	}
}
