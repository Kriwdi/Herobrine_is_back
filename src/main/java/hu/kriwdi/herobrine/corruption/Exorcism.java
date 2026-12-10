package hu.kriwdi.herobrine.corruption;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.HauntLog;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Ördögűzés-minijáték: guggolva jobb klikk egy megszállt mobra elindítja a szertartást.
 * A mob ütemesen "lüktet" (harang + fényes gyűrű); a lüktetés utáni rövid ablakban kell
 * újra jobb klikkelni rá. 4 találat kiűzi Herobrine-t, 2 hiba után a mob kitör.
 */
public final class Exorcism {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Exorcism::reset);
	}

	private static final int BEAT = 30;
	private static final int WINDOW = 8;
	private static final int NEEDED = 4;
	private static final int MAX_MISSES = 2;
	private static final Map<UUID, Ritual> RITUALS = new HashMap<>();

	private static final class Ritual {
		final UUID mob;
		long nextBeat;
		long lastBeat = -100;
		boolean answered = true;
		int hits;
		int misses;

		Ritual(UUID mob, long start) {
			this.mob = mob;
			this.nextBeat = start + BEAT;
		}
	}

	private Exorcism() {
	}

	public static void init() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)
					|| !(entity instanceof Mob mob) || !entity.entityTags().contains(Corruption.TAG_POSSESSED)) {
				return InteractionResult.PASS;
			}
			long now = sp.level().getServer().getTickCount();
			Ritual ritual = RITUALS.get(sp.getUUID());
			if (ritual == null || !ritual.mob.equals(mob.getUUID())) {
				if (!sp.isShiftKeyDown()) return InteractionResult.PASS;
				RITUALS.put(sp.getUUID(), new Ritual(mob.getUUID(), now));
				mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, BEAT * 10, 3, false, false));
				mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, BEAT * 10, 1, false, false));
				Compat.actionBar(sp, Component.translatable("exorcism.herobrine.start").withStyle(ChatFormatting.AQUA));
				return InteractionResult.SUCCESS;
			}
			if (!ritual.answered && now - ritual.lastBeat <= WINDOW) {
				ritual.answered = true;
				ritual.hits++;
				ServerLevel sl = (ServerLevel) sp.level();
				sl.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS,
						1.0F, 0.8F + ritual.hits * 0.15F);
				sl.sendParticles(ParticleTypes.END_ROD, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6, mob.getZ(),
						10, 0.3, 0.3, 0.3, 0.02);
				if (ritual.hits >= NEEDED) {
					RITUALS.remove(sp.getUUID());
					succeed(sl, sp, mob);
				} else {
					Compat.actionBar(sp, Component.translatable("exorcism.herobrine.progress", ritual.hits, NEEDED)
							.withStyle(ChatFormatting.AQUA));
				}
			} else {
				miss(sp, mob, ritual);
			}
			return InteractionResult.SUCCESS;
		});
	}

	public static void reset() {
		RITUALS.clear();
	}

	/** Minden tickben fut (a lüktetés pontos időzítése miatt). */
	public static void tick(MinecraftServer server) {
		if (RITUALS.isEmpty()) return;
		long now = server.getTickCount();
		Iterator<Map.Entry<UUID, Ritual>> it = RITUALS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Ritual> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			Ritual ritual = entry.getValue();
			ServerLevel level = player == null ? null : (ServerLevel) player.level();
			Entity entity = level == null ? null : level.getEntity(ritual.mob);
			if (!(entity instanceof Mob mob) || !mob.isAlive() || !mob.entityTags().contains(Corruption.TAG_POSSESSED)
					|| player.distanceToSqr(mob) > 64.0) {
				it.remove();
				continue;
			}
			if (!ritual.answered && now - ritual.lastBeat > WINDOW) {
				if (fail(player, mob, ritual)) {
					it.remove();
					continue;
				}
				ritual.answered = true;
			}
			if (now >= ritual.nextBeat) {
				ritual.lastBeat = now;
				ritual.nextBeat = now + BEAT - ritual.hits * 3;
				ritual.answered = false;
				level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.6F, 1.6F);
				double y = mob.getY() + mob.getBbHeight() * 0.5;
				for (int i = 0; i < 16; i++) {
					double a = Math.PI * 2 * i / 16;
					level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true, false,
							mob.getX() + Math.cos(a) * 1.2, y, mob.getZ() + Math.sin(a) * 1.2, 1, 0, 0, 0, 0);
				}
			}
		}
	}

	private static void miss(ServerPlayer player, Mob mob, Ritual ritual) {
		if (fail(player, mob, ritual)) {
			RITUALS.remove(player.getUUID());
		}
	}

	/** @return true, ha a szertartás végleg elbukott. */
	private static boolean fail(ServerPlayer player, Mob mob, Ritual ritual) {
		ritual.misses++;
		ServerLevel level = (ServerLevel) player.level();
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F);
		if (ritual.misses < MAX_MISSES) {
			Compat.actionBar(player, Component.translatable("exorcism.herobrine.miss").withStyle(ChatFormatting.GRAY));
			return false;
		}
		mob.removeEffect(MobEffects.SLOWNESS);
		mob.removeEffect(MobEffects.WEAKNESS);
		mob.setTarget(player);
		Compat.hurt(player, level.damageSources().mobAttack(mob), 3.0F);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 20, 0.3, 0.4, 0.3, 0.02);
		Compat.actionBar(player, Component.translatable("exorcism.herobrine.fail").withStyle(ChatFormatting.DARK_RED));
		return true;
	}

	private static void succeed(ServerLevel level, ServerPlayer player, Mob mob) {
		Corruption.exorcise(level, mob);
		mob.removeEffect(MobEffects.SLOWNESS);
		mob.removeEffect(MobEffects.WEAKNESS);
		level.sendParticles(ParticleTypes.END_ROD, mob.getX(), mob.getY() + 1, mob.getZ(), 40, 0.4, 0.6, 0.4, 0.08);
		Achievements.award(player, "exorcism");
		hu.kriwdi.herobrine.haunt.Chronicle.first(player, "exorcism");
		hu.kriwdi.herobrine.haunt.Standing.onExorcism(player);
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		float was = haunt.level();
		// A kiűzés többet ér, mint a megölés: a mob életben marad.
		haunt.setLevel(Math.max(haunt.level() > 0 ? 1F : 0F, haunt.level() - 3.0F));
		HauntLog.note(player, haunt.level() - was, "exorcism");
		data.setDirty();
		Compat.actionBar(player, Component.translatable("exorcism.herobrine.done").withStyle(ChatFormatting.GOLD));
	}
}
