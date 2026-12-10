package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Többjátékos mechanikák:
 * - A kiválasztott: éjszakánként Herobrine kiszemel egy játékost, és csak őt üldözi. A többiek megvédhetik.
 * - Árulás: egy másik játékos nevére átnevezett névcédula az áldozati kútban "eladja" őt Herobrine-nak.
 * - Kooperatív rituálé: ha többen áldoznak egyszerre ugyanabba a kútba, erősebb a hatás.
 */
public final class Social {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Social::reset);
	}

	private static final long CHOSEN_TIME = 20L * 60 * 8;
	private static final long BETRAYAL_COOLDOWN = 24000L;
	private static final long COOP_WINDOW = 20L * 10;

	private static UUID chosen;
	private static long chosenUntil;
	private static long lastChosenDay = -1;
	private static final Map<UUID, Long> BETRAYED = new HashMap<>();

	private record Offering(BlockPos pos, UUID player, long tick) {
	}

	private static final List<Offering> RECENT = new ArrayList<>();

	// ---------------- A kiválasztott ----------------

	/** Másodpercenként. */
	public static void tick(MinecraftServer server, HauntData data, RandomSource random) {
		long time = server.overworld().getGameTime();
		if (chosen != null) {
			ServerPlayer player = server.getPlayerList().getPlayer(chosen);
			if (player == null) {
				chosen = null;
			} else if (time >= chosenUntil) {
				// Túlélte az éjszakát.
				PlayerHaunt haunt = data.player(chosen);
				haunt.setLevel(Math.max(0F, haunt.level() - 10F));
				data.setDirty();
				broadcast(server, Component.translatable("social.herobrine.survived", player.getDisplayName()).withStyle(ChatFormatting.GRAY));
				Achievements.award(player, "survived_night");
				chosen = null;
			}
			return;
		}
		List<ServerPlayer> players = new ArrayList<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!player.isSpectator() && !player.isCreative() && player.level().dimension() != Level.END) players.add(player);
		}
		if (players.size() < 2) return;
		long dayTime = Compat.dayTime(server.overworld()) % 24000L;
		long day = Compat.dayTime(server.overworld()) / 24000L;
		if (dayTime < 13000 || dayTime > 14000 || day == lastChosenDay) return;
		lastChosenDay = day;
		if (random.nextFloat() > 0.5F) return;
		List<ServerPlayer> candidates = new ArrayList<>();
		float total = 0F;
		for (ServerPlayer player : players) {
			PlayerHaunt haunt = data.player(player.getUUID());
			if (haunt.appeased || HauntDirector.isSilent(data, haunt) || !haunt.phase().atLeast(Phase.MISCHIEF)) continue;
			candidates.add(player);
			total += haunt.level();
		}
		if (candidates.isEmpty()) return;
		float roll = random.nextFloat() * total;
		ServerPlayer pick = candidates.get(candidates.size() - 1);
		for (ServerPlayer candidate : candidates) {
			roll -= data.player(candidate.getUUID()).level();
			if (roll <= 0F) {
				pick = candidate;
				break;
			}
		}
		chosen = pick.getUUID();
		chosenUntil = time + CHOSEN_TIME;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player == pick) {
				player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
				player.connection.send(new ClientboundSetSubtitleTextPacket(
						Component.translatable("social.herobrine.chosen_you").withStyle(ChatFormatting.DARK_RED)));
				WorldUtil.playTo(player, ModSounds.STINGER, 0.8F, 0.7F);
			} else {
				player.sendSystemMessage(Component.translatable("social.herobrine.chosen", pick.getDisplayName())
						.withStyle(ChatFormatting.DARK_RED));
				WorldUtil.playTo(player, ModSounds.DRONE, 0.5F, 0.7F);
			}
		}
	}

	public static boolean isChosen(ServerPlayer player) {
		return chosen != null && chosen.equals(player.getUUID());
	}

	/** A kiválasztottat célozza elsőként (a menekülő után). */
	public static ServerPlayer chosenTarget(MinecraftServer server, List<ServerPlayer> candidates) {
		if (chosen == null) return null;
		for (ServerPlayer candidate : candidates) {
			if (candidate.getUUID().equals(chosen)) return candidate;
		}
		return null;
	}

	/** Megjelenési szorzó: a kiválasztottat kétszer annyiszor keresi, de a közelben lévő társak védik. */
	public static float multiplier(ServerPlayer target) {
		if (!isChosen(target)) return 1F;
		int allies = target.level().getEntitiesOfClass(ServerPlayer.class, target.getBoundingBox().inflate(16.0),
				p -> p != target && !p.isSpectator() && p.isAlive()).size();
		// Védelmezők: minden mellette álló társ erősebben védi.
		return 2.0F * Math.max(0.25F, 1F - 0.4F * allies);
	}

	public static void onDeath(ServerPlayer player) {
		if (!isChosen(player)) return;
		broadcast(player.level().getServer(), Component.translatable("social.herobrine.taken", player.getDisplayName())
				.withStyle(ChatFormatting.DARK_RED));
		chosen = null;
	}

	// ---------------- Áldozati kút: árulás és közös rituálé ----------------

	/**
	 * Árulás: egy másik játékos nevére átnevezett névcédula. Igazzal tér vissza, ha kezelte a tárgyat.
	 */
	public static boolean onOffering(ServerLevel level, ItemEntity item, ItemStack stack, ServerPlayer thrower) {
		if (!stack.is(Items.NAME_TAG) || !stack.has(DataComponents.CUSTOM_NAME)) return false;
		String name = stack.getHoverName().getString().trim();
		MinecraftServer server = level.getServer();
		ServerPlayer victim = server.getPlayerList().getPlayerByName(name);
		if (victim == null || victim == thrower) return false;
		HauntData data = HauntData.get(server);
		PlayerHaunt traitor = data.player(thrower.getUUID());
		long time = server.overworld().getGameTime();
		Long last = BETRAYED.get(thrower.getUUID());
		if (last != null && time - last < BETRAYAL_COOLDOWN) {
			Compat.actionBar(thrower, Component.translatable("social.herobrine.betray_wait").withStyle(ChatFormatting.GRAY));
			return true;
		}
		PlayerHaunt target = data.player(victim.getUUID());
		Vec3 at = item.position();
		if (target.appeased) {
			// Herobrine nem adja fel a barátját: az árulót bünteti.
			traitor.add(10F);
			traitor.angry = true;
			data.setDirty();
			level.playSound(null, at.x, at.y, at.z, ModSounds.STATIC, SoundSource.HOSTILE, 1.0F, 0.6F);
			Compat.actionBar(thrower, Component.translatable("social.herobrine.betray_refused", victim.getDisplayName())
					.withStyle(ChatFormatting.DARK_RED));
			return true;
		}
		BETRAYED.put(thrower.getUUID(), time);
		traitor.setLevel(Math.max(0F, traitor.level() - 25F));
		target.add(30F);
		target.angry = true;
		target.huntUntil = Math.max(target.huntUntil, time + 20L * 60 * 4);
		data.setDirty();
		// A júdáspénz
		level.addFreshEntity(new ItemEntity(level, at.x, at.y + 1.2, at.z, new ItemStack(Items.GOLD_INGOT, 8)));
		level.addFreshEntity(new ItemEntity(level, at.x, at.y + 1.2, at.z, new ItemStack(Items.EMERALD, 3)));
		ExperienceOrb.award(level, at.add(0, 1, 0), 30);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.5, at.z, 30, 0.4, 0.8, 0.4, 0.02);
		level.playSound(null, at.x, at.y, at.z, ModSounds.BOSS_LAUGH, SoundSource.HOSTILE, 1.0F, 0.7F);
		Compat.actionBar(thrower, Component.translatable("social.herobrine.betray_done", victim.getDisplayName())
				.withStyle(ChatFormatting.GOLD));
		// Az áldozat nem tudja, ki volt.
		victim.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		victim.connection.send(new ClientboundSetSubtitleTextPacket(
				Component.translatable("social.herobrine.betrayed").withStyle(ChatFormatting.DARK_RED)));
		WorldUtil.playTo(victim, ModSounds.STINGER, 0.9F, 0.6F);
		Achievements.award(thrower, "traitor");
		return true;
	}

	/**
	 * Kooperatív rituálé: ha az elmúlt 10 másodpercben más is áldozott ugyanabba a kútba, a hatás erősebb,
	 * és a társ is kap egy kis csillapítást. Visszaadja a csillapítás szorzóját.
	 */
	public static float coop(ServerLevel level, BlockPos pos, ServerPlayer player) {
		long now = level.getServer().getTickCount();
		RECENT.removeIf(o -> now - o.tick > COOP_WINDOW);
		float multiplier = 1F;
		HauntData data = HauntData.get(level.getServer());
		List<UUID> partners = new ArrayList<>();
		for (Iterator<Offering> it = RECENT.iterator(); it.hasNext(); ) {
			Offering o = it.next();
			if (!o.player.equals(player.getUUID()) && o.pos.distSqr(pos) <= 16 && !partners.contains(o.player)) {
				partners.add(o.player);
			}
		}
		RECENT.add(new Offering(pos, player.getUUID(), now));
		if (partners.isEmpty()) return 1F;
		multiplier = 1.4F + 0.2F * Math.min(3, partners.size());
		for (UUID id : partners) {
			PlayerHaunt partner = data.player(id);
			if (partner.level() > 1F) partner.setLevel(Math.max(1F, partner.level() - 6F));
			ServerPlayer other = level.getServer().getPlayerList().getPlayer(id);
			if (other != null) {
				Compat.actionBar(other, Component.translatable("social.herobrine.coop").withStyle(ChatFormatting.GOLD));
				Achievements.award(other, "coop_ritual");
			}
		}
		data.setDirty();
		level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 30, 0.8, 1.0, 0.8, 0.05);
		Compat.actionBar(player, Component.translatable("social.herobrine.coop").withStyle(ChatFormatting.GOLD));
		Achievements.award(player, "coop_ritual");
		return multiplier;
	}

	private static void broadcast(MinecraftServer server, Component message) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.sendSystemMessage(message);
		}
	}

	public static void reset() {
		chosen = null;
		chosenUntil = 0;
		lastChosenDay = -1;
		BETRAYED.clear();
		RECENT.clear();
	}

	private Social() {
	}
}
