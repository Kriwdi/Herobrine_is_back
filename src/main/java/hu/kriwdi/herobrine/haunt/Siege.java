package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Ostrom: ha a harag a csúcson van (90+), éjjel, az otthonodban Herobrine a teljes seregét rád küldi.
 * Négy hullám jön, egyre erősebb (a végén a Hóhér), Herobrine a távolból nézi. Ha kitartasz, a serege visszavonul,
 * a haragja csillapodik, és jutalmat hagy hátra. Ha meghalsz vagy elmenekülsz, az otthonod "elesik".
 */
public final class Siege {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Siege::reset);
	}

	private static final long[] WAVES = {20L * 4, 20L * 34, 20L * 64, 20L * 94};
	private static final long TIMEOUT = 20L * 60 * 5;
	private static final long COOLDOWN = 24000L * 3;

	private static final class State {
		final BlockPos center;
		final long start;
		final ServerBossEvent bar;
		int maxSeen = 1;
		int clearSeconds;

		State(BlockPos center, long start, ServerBossEvent bar) {
			this.center = center;
			this.start = start;
			this.bar = bar;
		}
	}

	private static final Map<UUID, State> SIEGES = new HashMap<>();
	private static final Map<UUID, Long> LAST = new HashMap<>();

	public static boolean active(ServerPlayer player) {
		return SIEGES.containsKey(player.getUUID());
	}

	/** Másodpercenként: indítás és a folyamatban lévő ostromok. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (active(player) || player.isCreative() || player.isSpectator()) continue;
			if (player.level().dimension() != Level.OVERWORLD || !(player.level() instanceof ServerLevel level) || !Compat.isDark(level)) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (haunt.level() < 90F || haunt.appeased || HauntDirector.isSilent(data, haunt) || !Memory.atHome(player, haunt)) continue;
			if (level.getGameTime() - LAST.getOrDefault(player.getUUID(), -COOLDOWN) < COOLDOWN) continue;
			if (player.getRandom().nextInt(600) != 0) continue;
			start(player);
		}
		Iterator<Map.Entry<UUID, State>> it = SIEGES.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, State> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			State state = entry.getValue();
			if (player == null || !(player.level() instanceof ServerLevel level)) {
				state.bar.removeAllPlayers();
				it.remove();
				continue;
			}
			long elapsed = server.getTickCount() - state.start;
			for (int wave = 0; wave < WAVES.length; wave++) {
				if (elapsed >= WAVES[wave] && elapsed < WAVES[wave] + 20) wave(level, player, wave);
			}
			int remaining = enemies(level, state.center);
			state.maxSeen = Math.max(state.maxSeen, remaining);
			boolean allWaves = elapsed > WAVES[WAVES.length - 1] + 20;
			state.bar.setProgress(allWaves ? (float) remaining / state.maxSeen : 1F - (float) elapsed / (WAVES[WAVES.length - 1] + 20) * 0.5F);
			if (player.distanceToSqr(state.center.getX(), state.center.getY(), state.center.getZ()) > 96 * 96) {
				end(player, state, false, "siege.herobrine.fled");
				it.remove();
				continue;
			}
			if (allWaves) {
				state.clearSeconds = remaining == 0 ? state.clearSeconds + 1 : 0;
				if (state.clearSeconds >= 4 || elapsed > TIMEOUT) {
					end(player, state, true, null);
					it.remove();
				}
			}
		}
	}

	/** Ostrom indítása (parancsból is). */
	public static boolean start(ServerPlayer player) {
		if (active(player) || !(player.level() instanceof ServerLevel level)) return false;
		ServerBossEvent bar = Compat.bossEvent(Component.translatable("siege.herobrine.bar"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
		bar.addPlayer(player);
		SIEGES.put(player.getUUID(), new State(player.blockPosition(), level.getServer().getTickCount(), bar));
		LAST.put(player.getUUID(), level.getGameTime());
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("siege.herobrine.title").withStyle(ChatFormatting.DARK_RED)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("siege.herobrine.subtitle").withStyle(ChatFormatting.GRAY)));
		WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.5F);
		if (!HauntDirector.isActive(level.getServer())) {
			BlockPos pos = WorldUtil.findStandPos(level, player, 20, 32, true, false);
			if (pos != null) HauntDirector.spawnAt(level, player, pos, HerobrineEntity.Mode.STALK, Phase.HUNT, 20 * 120);
		}
		return true;
	}

	private static void wave(ServerLevel level, ServerPlayer player, int wave) {
		RandomSource random = level.getRandom();
		Corruption.summonMinions(level, player, 3 + wave * 2);
		for (int i = 0; i < 1 + wave; i++) spawnNear(level, player, ModEntities.CULTIST, random);
		if (wave >= 2) spawnNear(level, player, ModEntities.KNIGHT, random);
		if (wave == 3) spawnNear(level, player, ModEntities.EXECUTIONER, random);
		Compat.actionBar(player, Component.translatable("siege.herobrine.wave", wave + 1, WAVES.length).withStyle(ChatFormatting.RED));
		WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.7F + wave * 0.1F);
	}

	private static <T extends Mob> void spawnNear(ServerLevel level, ServerPlayer player, EntityType<T> type, RandomSource random) {
		BlockPos pos = WorldUtil.findStandPos(level, player, 8, 18, false, false);
		if (pos == null) return;
		T mob = Compat.create(type, level);
		if (mob == null) return;
		Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
		Compat.finalizeSpawn(mob, level, false);
		mob.addTag("hb_siege");
		mob.setTarget(player);
		level.addFreshEntity(mob);
	}

	private static int enemies(ServerLevel level, BlockPos center) {
		return level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(center).inflate(48.0),
				mob -> mob.isAlive() && (mob instanceof HeroMob || Corruption.hasWhiteEyes(mob))
						&& mob.getType() != ModEntities.LOST_SOUL && mob.getType() != ModEntities.STALKER).size();
	}

	private static void end(ServerPlayer player, State state, boolean won, String failKey) {
		state.bar.removeAllPlayers();
		HauntData data = HauntData.get(player.level().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (won) {
			HauntLog.change(player, haunt, -15F, "siege_won");
			RandomSource random = player.getRandom();
			give(player, new ItemStack(Items.EMERALD, 6 + random.nextInt(7)));
			give(player, new ItemStack(Items.DIAMOND, 1 + random.nextInt(3)));
			give(player, new ItemStack(Items.GOLDEN_APPLE, 1 + random.nextInt(2)));
			if (random.nextFloat() < 0.15F) give(player, new ItemStack(ModItems.HEROBRINE_DISC));
			player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("siege.herobrine.won").withStyle(ChatFormatting.GOLD)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("siege.herobrine.won_sub").withStyle(ChatFormatting.GRAY)));
			WorldUtil.playTo(player, ModSounds.CHIME, 1.0F, 1.0F);
			Achievements.award(player, "siege");
		} else {
			HauntLog.change(player, haunt, 10F, "siege_lost");
			Compat.actionBar(player, Component.translatable(failKey).withStyle(ChatFormatting.DARK_RED));
			WorldUtil.playTo(player, ModSounds.BOSS_LAUGH, 1.0F, 0.7F);
		}
		data.setDirty();
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) Compat.drop(player, stack);
	}

	/** Ha a játékos meghal ostrom közben, az otthona elesett. */
	public static void onDeath(ServerPlayer player) {
		State state = SIEGES.remove(player.getUUID());
		if (state != null) end(player, state, false, "siege.herobrine.fallen");
	}

	public static void reset() {
		for (State state : SIEGES.values()) state.bar.removeAllPlayers();
		SIEGES.clear();
		LAST.clear();
	}

	private Siege() {
	}
}
