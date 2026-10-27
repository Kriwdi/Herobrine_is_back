package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.mob.LostSoulEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Az új tárgyak közös (verziófüggetlen) logikája:
 * - Herobrine maszk: amíg viseled, a szolgái nem támadnak rád, de Herobrine dühösebb lesz.
 * - Áldott harang: elűzi a közeli Herobrine-t, egy ideig távol tartja, és visszaveri a teremtményeit.
 * - Lélekcsapda: befogja az elveszett lelket; a teli csapdából jó dolgokat lehet készíteni, vagy szabadon engedheted.
 * - Lélekelixír: csillapítja a haragját és gyógyít.
 */
public final class Relics {

	public static boolean wearsMask(LivingEntity entity) {
		return entity instanceof Player player && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HEROBRINE_MASK);
	}

	/** Másodpercenként: a maszk viselőjére lassan nő a düh. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!wearsMask(player) || player.isCreative() || player.isSpectator()) continue;
			Achievements.award(player, "his_face");
			PlayerHaunt haunt = data.player(player.getUUID());
			if (haunt.appeased || HauntDirector.isSilent(data, haunt)) continue;
			haunt.add(0.006F);
			data.setDirty();
		}
	}

	/** Megjelenési szorzó: a maszk viselőjét gyakrabban keresi. */
	public static float multiplier(ServerPlayer player) {
		return wearsMask(player) ? 1.5F : 1.0F;
	}

	// ---------------- Áldott harang ----------------

	public static void ringBell(ServerLevel level, ServerPlayer player) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0F, 1.2F);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 1.0F);
		for (int i = 0; i < 24; i++) {
			double angle = i * Math.PI * 2 / 24;
			level.sendParticles(ParticleTypes.END_ROD, player.getX() + Math.cos(angle) * 3, player.getY() + 1, player.getZ() + Math.sin(angle) * 3,
					2, 0.1, 0.3, 0.1, 0.02);
		}
		boolean banished = false;
		for (HerobrineEntity herobrine : level.getEntitiesOfClass(HerobrineEntity.class, player.getBoundingBox().inflate(40.0))) {
			if (herobrine.mode() == HerobrineEntity.Mode.FRIENDLY) continue;
			herobrine.vanish();
			banished = true;
		}
		for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0),
				m -> m instanceof HeroMob || Corruption.hasWhiteEyes(m))) {
			mob.addEffect(new MobEffectInstance(Compat.SLOWNESS, 20 * 10, 2));
			mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 10, 1));
			Vec3 away = mob.position().subtract(player.position()).normalize().scale(1.2);
			mob.setDeltaMovement(away.x, 0.4, away.z);
			mob.setTarget(null);
		}
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.lastAppearTick = Math.max(haunt.lastAppearTick, level.getServer().getTickCount() + 20L * 45);
		data.setDirty();
		Compat.actionBar(player, Component.translatable(banished ? "relic.herobrine_visszateres.bell_banished" : "relic.herobrine_visszateres.bell")
				.withStyle(ChatFormatting.AQUA));
	}

	// ---------------- Lélekcsapda ----------------

	/** Befogja az elveszett lelket. */
	public static boolean trapSoul(ServerPlayer player, LivingEntity target, ItemStack stack) {
		if (!(target instanceof LostSoulEntity soul) || !(player.level() instanceof ServerLevel level)) return false;
		level.sendParticles(ParticleTypes.SOUL, soul.getX(), soul.getY() + 0.5, soul.getZ(), 20, 0.3, 0.4, 0.3, 0.05);
		level.playSound(null, soul.getX(), soul.getY(), soul.getZ(), ModSounds.WHISPER, SoundSource.PLAYERS, 1.0F, 1.4F);
		soul.discard();
		stack.shrink(1);
		ItemStack filled = new ItemStack(ModItems.FILLED_SOUL_TRAP);
		if (!player.getInventory().add(filled)) Compat.drop(player, filled);
		Compat.actionBar(player, Component.translatable("relic.herobrine_visszateres.trapped").withStyle(ChatFormatting.AQUA));
		return true;
	}

	/** Szabadon engedi a befogott lelket: tapasztalat, és csillapodik a düh. */
	public static void releaseSoul(ServerLevel level, ServerPlayer player, ItemStack stack) {
		stack.shrink(1);
		ItemStack empty = new ItemStack(ModItems.SOUL_TRAP);
		if (!player.getInventory().add(empty)) Compat.drop(player, empty);
		player.giveExperiencePoints(20);
		HauntData data = HauntData.get(level.getServer());
		data.player(player.getUUID()).add(-5F);
		data.setDirty();
		level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.5, player.getZ(), 30, 0.4, 0.8, 0.4, 0.06);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);
		Compat.actionBar(player, Component.translatable("relic.herobrine_visszateres.released").withStyle(ChatFormatting.AQUA));
	}

	// ---------------- Lélekelixír ----------------

	public static void drinkElixir(ServerLevel level, ServerPlayer player, ItemStack stack) {
		stack.shrink(1);
		ItemStack bottle = new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE);
		if (!player.getInventory().add(bottle)) Compat.drop(player, bottle);
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 1));
		player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0));
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (!haunt.appeased) haunt.add(-20F);
		data.setDirty();
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CHIME, SoundSource.PLAYERS, 0.7F, 0.6F);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1, player.getZ(), 16, 0.3, 0.5, 0.3, 0.02);
		Compat.actionBar(player, Component.translatable("relic.herobrine_visszateres.elixir").withStyle(ChatFormatting.AQUA));
	}

	private Relics() {
	}
}
