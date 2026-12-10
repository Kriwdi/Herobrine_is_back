package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Biomonként egy kis mellékküldetés a Sötétségben. Az első belépéskor kapod meg; teljesítve egy lore-darabot
 * és tartós fejlesztést ad: minden teljesített küldetés 5%-kal lassítja a sötétség-mérő töltődését.
 * A tárgygyűjtősöknél elég, ha a biomban nálad van a kért mennyiség (elveszi).
 */
public final class SideQuests {
	private record Task(EntityType<?> kill, Item collect, int count) {
	}

	private static final Map<String, Task> TASKS = new LinkedHashMap<>();

	private SideQuests() {
	}

	private static void tasks() {
		if (!TASKS.isEmpty()) return;
		TASKS.put("ashen_plain", new Task(ModEntities.ASH_CRAWLER, null, 5));
		TASKS.put("black_ocean", new Task(null, DarkGear.LANTERN_FISH_FILLET, 4));
		TASKS.put("bone_desert", new Task(ModEntities.BONE_SCORPION, null, 4));
		TASKS.put("field_of_eyes", new Task(ModEntities.WATCHING_EYE, null, 3));
		TASKS.put("glass_spikes", new Task(ModEntities.GLASS_SPIDER, null, 4));
		TASKS.put("heartbeat_swamp", new Task(null, DarkBlocks.HEARTSTONE, 3));
		TASKS.put("ruin_city", new Task(ModEntities.GHOST_CITIZEN, null, 5));
		TASKS.put("shadow_forest", new Task(ModEntities.SHADOW_WOLF, null, 4));
		TASKS.put("silence_zone", new Task(ModEntities.MUTE, null, 3));
	}

	public static void init() {
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed, source) -> {
			if (!(killer instanceof ServerPlayer player) || !Darkness.isIn(level)) return;
			tasks();
			HauntData data = HauntData.get(level.getServer());
			PlayerHaunt haunt = data.player(player.getUUID());
			Task task = TASKS.get(haunt.sideActive);
			if (task == null || task.kill() != killed.getType()) return;
			haunt.sideProgress++;
			data.setDirty();
			if (haunt.sideProgress >= task.count()) complete(player, haunt);
			else describe(player, haunt, task);
		});
	}

	private static Set<String> done(PlayerHaunt haunt) {
		return new HashSet<>(Arrays.asList(haunt.sideDone.split(",")));
	}

	/** Teljesített küldetések után ennyi eséllyel nem nő a sötétség-mérő egy adott másodpercben. */
	public static float resist(PlayerHaunt haunt) {
		int count = 0;
		for (String s : haunt.sideDone.split(",")) if (!s.isEmpty()) count++;
		return Math.min(0.45F, count * 0.05F);
	}

	/** Másodpercenként (a Sötétség tickjéből). */
	public static void tick(MinecraftServer server) {
		tasks();
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!Darkness.isIn(player.level()) || player.isSpectator()) continue;
			ServerLevel level = (ServerLevel) player.level();
			PlayerHaunt haunt = data.player(player.getUUID());
			Holder<Biome> biome = level.getBiome(player.blockPosition());
			String key = biome.unwrapKey().map(k -> k.identifier().getPath()).orElse("");
			Task task = TASKS.get(key);
			if (task == null) continue;
			if (haunt.sideActive.isEmpty() && !done(haunt).contains(key)) {
				haunt.sideActive = key;
				haunt.sideProgress = 0;
				data.setDirty();
				player.sendSystemMessage(Component.translatable("sidequest.herobrine." + key + ".intro").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
				WorldUtil.playTo(player, ModSounds.WHISPER, 0.6F, 1.0F);
				describe(player, haunt, task);
			}
			if (key.equals(haunt.sideActive) && task.collect() != null && server.getTickCount() % 100 == 0) {
				int have = player.getInventory().countItem(task.collect());
				if (have >= task.count()) {
					int left = task.count();
					for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
						var stack = player.getInventory().getItem(i);
						if (!stack.is(task.collect())) continue;
						int take = Math.min(left, stack.getCount());
						stack.shrink(take);
						left -= take;
					}
					complete(player, haunt);
				}
			}
		}
	}

	private static void describe(ServerPlayer player, PlayerHaunt haunt, Task task) {
		Component what = task.kill() != null ? task.kill().getDescription() : task.collect().getName(new net.minecraft.world.item.ItemStack(task.collect()));
		Compat.actionBar(player, Component.translatable("sidequest.herobrine.task", what, haunt.sideProgress, task.count()).withStyle(ChatFormatting.DARK_AQUA));
	}

	private static void complete(ServerPlayer player, PlayerHaunt haunt) {
		String key = haunt.sideActive;
		haunt.sideDone = haunt.sideDone.isEmpty() ? key : haunt.sideDone + "," + key;
		haunt.sideActive = "";
		haunt.sideProgress = 0;
		HauntData.get(player.level().getServer()).setDirty();
		player.sendSystemMessage(Component.translatable("sidequest.herobrine." + key + ".lore").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
		Compat.actionBar(player, Component.translatable("sidequest.herobrine.done", Math.round(resist(haunt) * 100)).withStyle(ChatFormatting.GOLD));
		WorldUtil.playTo(player, ModSounds.CHIME, 0.9F, 0.9F);
		Achievements.award(player, "side_quest");
		hu.kriwdi.herobrine.haunt.Chronicle.note(player, "side_quest", "biome.herobrine." + key, false);
		tasks();
		if (done(haunt).containsAll(TASKS.keySet())) Achievements.award(player, "all_side_quests");
	}
}
