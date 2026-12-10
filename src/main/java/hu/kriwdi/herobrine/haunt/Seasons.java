package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;

import java.time.LocalDate;
import java.time.Month;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Valós dátumhoz kötött események.
 * <ul>
 *   <li>Halloween (okt. 24 – nov. 2.): több jelenség, tökfejű szolgák éjjel.</li>
 *   <li>Téli napforduló (dec. 20–23.): a leghosszabb éjszaka, az éj fele olyan gyorsan telik.</li>
 *   <li>Április 1.: Herobrine nyilvánosan "bocsánatot kér", és aznap nem erősödik a kísértés.</li>
 * </ul>
 */
public final class Seasons {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Seasons::reset);
	}

	public enum Season { NONE, HALLOWEEN, SOLSTICE, APRIL_FOOLS }

	public static final String TAG_PUMPKIN = "hb_pumpkin";
	private static final int APOLOGY_LINES = 5;

	private static Season cached = Season.NONE;
	private static long cachedDay = Long.MIN_VALUE;
	private static long apologyDay = Long.MIN_VALUE;
	private static long lastTime = -1;
	private static final Map<UUID, Long> LAST_PUMPKIN = new HashMap<>();

	private Seasons() {
	}

	public static void reset() {
		cachedDay = Long.MIN_VALUE;
		apologyDay = Long.MIN_VALUE;
		lastTime = -1;
		LAST_PUMPKIN.clear();
	}

	public static Season current() {
		long epochDay = LocalDate.now().toEpochDay();
		if (epochDay != cachedDay) {
			cachedDay = epochDay;
			cached = of(LocalDate.now());
		}
		return cached;
	}

	static Season of(LocalDate date) {
		Month m = date.getMonth();
		int d = date.getDayOfMonth();
		if ((m == Month.OCTOBER && d >= 24) || (m == Month.NOVEMBER && d <= 2)) return Season.HALLOWEEN;
		if (m == Month.DECEMBER && d >= 20 && d <= 23) return Season.SOLSTICE;
		if (m == Month.APRIL && d == 1) return Season.APRIL_FOOLS;
		return Season.NONE;
	}

	/** Megjelenések és furcsaságok szorzója. */
	public static float activity() {
		return switch (current()) {
			case HALLOWEEN -> 1.5F;
			case APRIL_FOOLS -> 0.5F;
			default -> 1.0F;
		};
	}

	/** Április 1-jén a kísértés nem nő. */
	public static boolean noGrowth() {
		return current() == Season.APRIL_FOOLS;
	}

	/** Másodpercenként (a HauntDirector 20 tickes ágából). */
	public static void tick(MinecraftServer server) {
		if (!HerobrineConfig.get().naturalHaunting) return;
		Season season = current();
		ServerLevel overworld = server.overworld();
		switch (season) {
			case HALLOWEEN -> halloween(server, overworld);
			case SOLSTICE -> solstice(overworld);
			case APRIL_FOOLS -> aprilFools(server, overworld);
			default -> {
			}
		}
	}

	// ---------------- Halloween ----------------

	private static void halloween(MinecraftServer server, ServerLevel level) {
		long t = Compat.dayTime(level) % 24000L;
		if (t < 13000 || t > 23000) return;
		HauntData data = HauntData.get(server);
		long now = server.getTickCount();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || player.isCreative()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (!haunt.phase().atLeast(Phase.MISCHIEF) || HauntDirector.isSilent(data, haunt)) continue;
			Long last = LAST_PUMPKIN.get(player.getUUID());
			if (last != null && now - last < 20L * 60 * 4) continue;
			if (player.getRandom().nextFloat() > 0.2F || Wards.isWarded(level, player.blockPosition())) continue;
			LAST_PUMPKIN.put(player.getUUID(), now);
			int count = haunt.phase().atLeast(Phase.HUNT) ? 3 : haunt.phase().atLeast(Phase.HOSTILE) ? 2 : 1;
			for (int i = 0; i < count; i++) pumpkinServant(level, player, player.getRandom());
		}
	}

	private static void pumpkinServant(ServerLevel level, ServerPlayer player, RandomSource random) {
		double a = random.nextDouble() * Math.PI * 2, r = 16 + random.nextDouble() * 10;
		int x = (int) Math.floor(player.getX() + Math.cos(a) * r), z = (int) Math.floor(player.getZ() + Math.sin(a) * r);
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
		if (Math.abs(pos.getY() - player.getY()) > 12 || !level.getBlockState(pos.below()).isSolid()) return;
		@SuppressWarnings("unchecked") EntityType<? extends Mob> type = (EntityType<? extends Mob>) Compat.vanillaEntity(random.nextBoolean() ? "zombie" : "skeleton");
		Mob mob = type.create(level, EntitySpawnReason.EVENT);
		if (mob == null) return;
		Compat.snap(mob, x + 0.5, pos.getY(), z + 0.5, random.nextFloat() * 360F, 0F);
		Compat.finalizeSpawn(mob, level, false);
		mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(random.nextInt(3) == 0 ? Items.CARVED_PUMPKIN : Items.JACK_O_LANTERN));
		mob.setDropChance(EquipmentSlot.HEAD, 0.25F);
		mob.addTag(TAG_PUMPKIN);
		level.addFreshEntity(mob);
		Corruption.corrupt(level, mob);
		mob.setTarget(player);
	}

	// ---------------- Napforduló ----------------

	/** Az éjszaka fele olyan gyorsan telik: öt másodpercenként 50 tickkel visszaállítjuk. */
	private static void solstice(ServerLevel level) {
		if (level.getServer().getTickCount() % 100 != 0) return;
		long now = Compat.dayTime(level);
		long t = now % 24000L;
		boolean moving = lastTime >= 0 && now > lastTime && now - lastTime <= 200;
		lastTime = now;
		if (!moving || t < 13000 || t > 22800) return;
		Compat.setDayTime(level, now - 50);
		lastTime = now - 50;
	}

	// ---------------- Április 1. ----------------

	private static void aprilFools(MinecraftServer server, ServerLevel level) {
		long day = Compat.dayTime(level) / 24000L;
		if (day == apologyDay) return;
		long t = Compat.dayTime(level) % 24000L;
		if (t < 2000 || t > 10000 || server.getPlayerList().getPlayers().isEmpty()) return;
		if (level.getRandom().nextInt(120) != 0) return;
		apologyDay = day;
		int line = level.getRandom().nextInt(APOLOGY_LINES);
		Whispers.broadcast(server, Component.literal("<Herobrine> ").append(Component.translatable("season.herobrine.apology." + line)));
		Scheduler.later(20 * 8, () -> Whispers.broadcast(server,
				Component.translatable("season.herobrine.apology.after").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)));
	}
}
