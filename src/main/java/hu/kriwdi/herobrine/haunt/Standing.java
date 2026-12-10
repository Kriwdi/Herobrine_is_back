package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.mob.LostSoulEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A játékos "állása" (B12):
 * <ul>
 *   <li><b>Hírnév:</b> a kultisták, az elveszett lelkek és a falusiak külön-külön emlékeznek rád.</li>
 *   <li><b>Nehézség-dinamika:</b> ha sokat halsz, a kísértés finomodik; ha sokáig könnyen megy, durvul.</li>
 *   <li><b>"Nem néztem oda":</b> egy teljes Hunt fázist úgy túlélni, hogy egyszer sem nézel rá.</li>
 * </ul>
 */
public final class Standing {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Standing::reset);
	}

	public static final int FRIENDLY = 40, HOSTILE = -40;
	private static final Map<UUID, Long> LAST_SOUL_GIFT = new HashMap<>();

	private Standing() {
	}

	public static void reset() {
		LAST_SOUL_GIFT.clear();
	}

	private static PlayerHaunt haunt(ServerPlayer player) {
		return HauntData.get(player.level().getServer()).player(player.getUUID());
	}

	private static void change(ServerPlayer player, int cult, int souls, int villagers) {
		PlayerHaunt h = haunt(player);
		int oldCult = h.repCult, oldSouls = h.repSouls, oldVillagers = h.repVillagers;
		h.repCult = Mth.clamp(h.repCult + cult, -100, 100);
		h.repSouls = Mth.clamp(h.repSouls + souls, -100, 100);
		h.repVillagers = Mth.clamp(h.repVillagers + villagers, -100, 100);
		HauntData.get(player.level().getServer()).setDirty();
		announce(player, "cult", oldCult, h.repCult);
		announce(player, "souls", oldSouls, h.repSouls);
		announce(player, "villagers", oldVillagers, h.repVillagers);
		if (h.repCult >= FRIENDLY && h.repSouls >= FRIENDLY && h.repVillagers >= FRIENDLY) Achievements.award(player, "everyones_friend");
	}

	/** Ha egy frakció átlépi a barátságos/ellenséges határt, szól. */
	private static void announce(ServerPlayer player, String faction, int before, int after) {
		String key = null;
		if (before < FRIENDLY && after >= FRIENDLY) key = "friendly";
		else if (before > HOSTILE && after <= HOSTILE) key = "hostile";
		else if ((before >= FRIENDLY && after < FRIENDLY) || (before <= HOSTILE && after > HOSTILE)) key = "neutral";
		if (key == null) return;
		Compat.actionBar(player, Component.translatable("standing.herobrine." + faction + "." + key).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}

	/** Gyilkosság: ki kinek a barátja. */
	public static void onKill(LivingEntity victim, ServerPlayer killer) {
		if (victim instanceof CultistEntity) change(killer, -5, 0, 2);
		else if (victim instanceof Villager) change(killer, 5, -1, -15);
		else if (victim instanceof LostSoulEntity) change(killer, 1, -10, 0);
		else if (victim instanceof HeroMob) change(killer, -1, 0, 1);
	}

	/** Ördögűzés: a lelkek hálásak érte, a kultusz nem. */
	public static void onExorcism(ServerPlayer player) {
		change(player, -3, 6, 1);
	}

	/** Megbékítés: a kultusz tiszteli, aki szóba áll vele. */
	public static void onAppeased(ServerPlayer player) {
		change(player, 8, 0, 0);
	}

	public static boolean cultFriendly(LivingEntity target) {
		return target instanceof ServerPlayer player && haunt(player).repCult >= FRIENDLY;
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		long now = server.getTickCount();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) continue;
			PlayerHaunt h = data.player(player.getUUID());
			trackHunt(player, h, data);
			if (now % 1200 == 0) villagers(player, h);
			if (h.repSouls >= FRIENDLY) soulGift(player, now);
			else if (h.repSouls <= HOSTILE && now % 600 == 0) soulsWail(player, h);
		}
	}

	private static void trackHunt(ServerPlayer player, PlayerHaunt h, HauntData data) {
		boolean hunt = h.phase() == Phase.HUNT && !HauntDirector.isSilent(data, h);
		if (hunt && !h.huntActive) {
			h.huntActive = true;
			h.huntLooked = false;
			data.setDirty();
		} else if (!hunt && h.huntActive) {
			h.huntActive = false;
			if (!h.huntLooked && player.isAlive()) {
				Achievements.award(player, "didnt_look");
				Chronicle.note(player, "didnt_look", null, true);
			}
			data.setDirty();
		}
	}

	/** Herobrine-entitás látta-e a játékost (HerobrineEntity.onSeen hívja). */
	public static void onSeen(PlayerHaunt h) {
		if (h.huntActive) h.huntLooked = true;
	}

	/** A falusiak pletykálnak: a hírneved az áraikban is megjelenik. */
	private static void villagers(ServerPlayer player, PlayerHaunt h) {
		if (h.repVillagers > -15 && h.repVillagers < 15) return;
		ServerLevel level = (ServerLevel) player.level();
		for (Villager villager : level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(24.0))) {
			if (h.repVillagers <= HOSTILE) villager.getGossips().add(player.getUUID(), GossipType.MINOR_NEGATIVE, 10);
			else if (h.repVillagers >= FRIENDLY) villager.getGossips().add(player.getUUID(), GossipType.MINOR_POSITIVE, 10);
		}
	}

	/** Barátságos lelkek: néha egy elveszett lélek odajön, és hagy valamit. */
	private static void soulGift(ServerPlayer player, long now) {
		Long last = LAST_SOUL_GIFT.get(player.getUUID());
		if (last != null && now - last < 20L * 60 * 15) return;
		ServerLevel level = (ServerLevel) player.level();
		var souls = level.getEntitiesOfClass(LostSoulEntity.class, player.getBoundingBox().inflate(12.0));
		if (souls.isEmpty() || player.getRandom().nextInt(20) != 0) return;
		LAST_SOUL_GIFT.put(player.getUUID(), now);
		LostSoulEntity soul = souls.get(0);
		ItemStack gift = switch (player.getRandom().nextInt(4)) {
			case 0 -> new ItemStack(ModItems.LOST_PAGE);
			case 1 -> new ItemStack(Items.EXPERIENCE_BOTTLE, 3);
			case 2 -> new ItemStack(Items.GLOW_BERRIES, 4);
			default -> new ItemStack(Items.AMETHYST_SHARD, 2);
		};
		Compat.drop(soul, gift);
		WorldUtil.playTo(player, ModSounds.CHIME, soul.getX(), soul.getY(), soul.getZ(), 0.7F, 1.4F);
		Compat.actionBar(player, Component.translatable("standing.herobrine.souls.gift").withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
	}

	/** Ellenséges lelkek: felsikoltanak, ha meglátnak, és ő meghallja. */
	private static void soulsWail(ServerPlayer player, PlayerHaunt h) {
		ServerLevel level = (ServerLevel) player.level();
		var souls = level.getEntitiesOfClass(LostSoulEntity.class, player.getBoundingBox().inflate(16.0));
		if (souls.isEmpty()) return;
		LostSoulEntity soul = souls.get(0);
		WorldUtil.playTo(player, ModSounds.SCREAM, soul.getX(), soul.getY(), soul.getZ(), 0.6F, 1.3F);
		HauntLog.change(player, h, 0.5F, "souls");
	}

	// ---------------- Nehézség-dinamika ----------------

	public static void onDeath(ServerPlayer player) {
		PlayerHaunt h = haunt(player);
		h.recentDeaths = Math.min(10, h.recentDeaths + 1);
		h.calmDays = 0;
		HauntData.get(player.level().getServer()).setDirty();
	}

	/** Naponta: a halálok emléke halványul, a nyugodt napok gyűlnek. */
	public static void onNewDay(PlayerHaunt h) {
		h.recentDeaths = Math.max(0, h.recentDeaths - 1);
		h.calmDays = Math.min(30, h.calmDays + 1);
	}

	/** A megjelenések és furcsaságok szorzója. */
	public static float difficulty(PlayerHaunt h) {
		if (h.recentDeaths >= 5) return 0.5F;
		if (h.recentDeaths >= 3) return 0.7F;
		if (h.calmDays >= 10) return 1.3F;
		if (h.calmDays >= 5) return 1.15F;
		return 1.0F;
	}
}
