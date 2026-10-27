package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Megbocsátás: aki elárulta Herobrine-t, azt az aranyalma vagy a totem már nem engeszteli ki.
 * Egyetlen út vezet vissza: éjjel (a Netherben bármikor) egy Nether-csillagot kell az áldozógödörbe dobni.
 * Ekkor kezdődik a próba: Herobrine megjelenik és figyel, 90 másodpercen át három hullámban küldi rá a teremtményeit.
 * Aki túléli, annak megbocsát. Aki meghal, annak nem — de később újra megpróbálhatja.
 */
public final class Forgiveness {
	private static final long LENGTH = 20L * 90;
	private static final long[] WAVES = {20L * 5, 20L * 35, 20L * 65};
	private static final Map<UUID, Long> TRIALS = new HashMap<>();

	public static boolean inTrial(ServerPlayer player) {
		return TRIALS.containsKey(player.getUUID());
	}

	/** Az áldozógödörből: elutasítja a kiengesztelést, vagy elindítja a próbát. */
	public static boolean onOffering(ServerLevel level, ItemStack stack, ServerPlayer player, PlayerHaunt haunt) {
		if (!haunt.betrayed || haunt.appeased) return false;
		if (stack.is(Items.ENCHANTED_GOLDEN_APPLE) || stack.is(Items.TOTEM_OF_UNDYING)) {
			Compat.drop(player, stack.copy());
			say(player, "forgive.herobrine_visszateres.refused", ChatFormatting.DARK_RED);
			return true;
		}
		if (!stack.is(Items.NETHER_STAR)) return false;
		if (inTrial(player)) return true;
		if (level.dimension() == Level.OVERWORLD && !Compat.isDark(level)) {
			Compat.drop(player, stack.copy());
			say(player, "forgive.herobrine_visszateres.night", ChatFormatting.GRAY);
			return true;
		}
		start(level, player);
		return true;
	}

	private static void start(ServerLevel level, ServerPlayer player) {
		TRIALS.put(player.getUUID(), (long) level.getServer().getTickCount());
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("forgive.herobrine_visszateres.trial").withStyle(ChatFormatting.DARK_RED)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("forgive.herobrine_visszateres.trial_sub").withStyle(ChatFormatting.GRAY)));
		WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.6F);
		if (!HauntDirector.isActive(level.getServer())) {
			BlockPos pos = WorldUtil.findStandPos(level, player, 10, 16, true, WorldUtil.isInCave(level, player));
			if (pos != null) HauntDirector.spawnAt(level, player, pos, HerobrineEntity.Mode.STALK, Phase.WATCHING, (int) LENGTH + 100);
		}
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		if (TRIALS.isEmpty()) return;
		long now = server.getTickCount();
		Iterator<Map.Entry<UUID, Long>> it = TRIALS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Long> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null) {
				it.remove();
				continue;
			}
			long elapsed = now - entry.getValue();
			for (int wave = 0; wave < WAVES.length; wave++) {
				if (elapsed >= WAVES[wave] && elapsed < WAVES[wave] + 20) {
					Corruption.summonMinions((ServerLevel) player.level(), player, 3 + wave * 2);
					Compat.actionBar(player, Component.translatable("forgive.herobrine_visszateres.wave", wave + 1, WAVES.length).withStyle(ChatFormatting.RED));
					WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.8F);
				}
			}
			if (elapsed >= LENGTH) {
				it.remove();
				HauntData data = HauntData.get(server);
				PlayerHaunt haunt = data.player(player.getUUID());
				haunt.betrayed = false;
				Appeasement.appease(player);
				haunt.bond = 0F;
				data.setDirty();
				player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("forgive.herobrine_visszateres.done").withStyle(ChatFormatting.GOLD)));
				player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("forgive.herobrine_visszateres.done_sub").withStyle(ChatFormatting.GRAY)));
				Achievements.award(player, "forgiven");
			}
		}
	}

	/** A próba alatt meghalt: elbukott. */
	public static void onDeath(ServerPlayer player) {
		if (TRIALS.remove(player.getUUID()) != null) {
			Scheduler.later(40, () -> say(player, "forgive.herobrine_visszateres.failed", ChatFormatting.DARK_RED));
		}
	}

	private static void say(ServerPlayer player, String key, ChatFormatting color) {
		Compat.actionBar(player, Component.translatable(key).withStyle(color));
	}

	public static void reset() {
		TRIALS.clear();
	}

	private Forgiveness() {
	}
}
