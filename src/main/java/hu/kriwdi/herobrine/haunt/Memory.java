package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tanuló Herobrine: megjegyzi, hol töltöd az időd (bázis, bánya), és oda jár vissza.
 * Az otthonodban gyakrabban jelenik meg, és ha sokáig távol voltál, néha nyoma marad, hogy járt ott.
 */
public final class Memory {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Memory::reset);
	}

	/** Egy "hely" mérete blokkban. */
	private static final int CELL = 24;
	/** Ennyi mintavétel (30 mp-enként) után számít otthonnak egy hely: kb. 10 perc. */
	private static final int HOME_MIN = 20;
	private static final int MAX_SPOTS = 12;
	private static final long AWAY_TIME = 20L * 60 * 6;

	private static final Map<UUID, Long> AWAY_SINCE = new HashMap<>();

	public static long cell(BlockPos pos) {
		long cx = Math.floorDiv(pos.getX(), CELL);
		long cz = Math.floorDiv(pos.getZ(), CELL);
		return (cx << 32) | (cz & 0xFFFFFFFFL);
	}

	private static int cx(long cell) {
		return (int) (cell >> 32);
	}

	private static int cz(long cell) {
		return (int) cell;
	}

	/** A leggyakoribb hely (ha már elég sokat volt ott), különben null. */
	public static Long home(PlayerHaunt haunt) {
		Long best = null;
		int bestCount = HOME_MIN - 1;
		for (var entry : haunt.hotspots.entrySet()) {
			if (entry.getValue() > bestCount) {
				best = entry.getKey();
				bestCount = entry.getValue();
			}
		}
		return best;
	}

	/** Az otthon közepe (x, z; y = 0), ha már van otthona. */
	public static net.minecraft.core.BlockPos homePos(PlayerHaunt haunt) {
		Long home = home(haunt);
		if (home == null) return null;
		return new net.minecraft.core.BlockPos(cx(home) * CELL + CELL / 2, 0, cz(home) * CELL + CELL / 2);
	}

	public static boolean atHome(ServerPlayer player, PlayerHaunt haunt) {
		if (player.level().dimension() != Level.OVERWORLD) return false;
		Long home = home(haunt);
		if (home == null) return false;
		long here = cell(player.blockPosition());
		return Math.abs(cx(here) - cx(home)) <= 1 && Math.abs(cz(here) - cz(home)) <= 1;
	}

	/** Megjelenési szorzó: az otthonodban tudja, hol keressen. */
	public static float multiplier(ServerPlayer player, PlayerHaunt haunt) {
		if (!atHome(player, haunt)) return 1F;
		Long home = home(haunt);
		return home != null && haunt.hotspots.getOrDefault(home, 0) >= 60 ? 1.8F : 1.5F;
	}

	/** Másodpercenként hívódik. */
	public static void tick(MinecraftServer server, HauntData data, long now) {
		boolean sample = now % 600 == 0;
		RandomSource random = server.overworld().getRandom();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.level().dimension() != Level.OVERWORLD) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (sample) {
				remember(haunt, cell(player.blockPosition()));
				data.setDirty();
			}
			if (atHome(player, haunt)) {
				Long since = AWAY_SINCE.remove(player.getUUID());
				if (since != null && now - since >= AWAY_TIME) {
					returnedHome((ServerLevel) player.level(), player, data, haunt, random);
				}
			} else if (home(haunt) != null) {
				AWAY_SINCE.putIfAbsent(player.getUUID(), now);
			}
		}
	}

	private static void remember(PlayerHaunt haunt, long cell) {
		haunt.hotspots.merge(cell, 1, (a, b) -> Math.min(999, a + b));
		if (haunt.hotspots.size() > MAX_SPOTS) {
			// A legkevésbé látogatott helyet elfelejti (de nem az épp most látogatottat).
			Long worst = null;
			int worstCount = Integer.MAX_VALUE;
			for (var entry : haunt.hotspots.entrySet()) {
				if (entry.getKey() != cell && entry.getValue() < worstCount) {
					worst = entry.getKey();
					worstCount = entry.getValue();
				}
			}
			if (worst != null) haunt.hotspots.remove(worst);
		}
	}

	/** Hazaértél, és valami nem stimmel. */
	private static void returnedHome(ServerLevel level, ServerPlayer player, HauntData data, PlayerHaunt haunt, RandomSource random) {
		if (haunt.appeased || HauntDirector.isSilent(data, haunt) || !haunt.phase().atLeast(Phase.MISCHIEF)
				|| Wards.isWarded(level, player.blockPosition()) || Wards.isSacred(level, player.blockPosition())
				|| random.nextFloat() > 0.4F) {
			return;
		}
		Scheduler.later(40 + random.nextInt(60), () -> {
			if (player.isRemoved()) return;
			boolean done = switch (random.nextInt(3)) {
				case 0 -> openDoors(level, player);
				case 1 -> HerobrineConfig.get().worldChanges && Phenomena.run(level, player, Phenomena.Type.NAME_SIGN, random);
				default -> HerobrineConfig.get().worldChanges && Phenomena.run(level, player, Phenomena.Type.TORCH_OUT, random);
			};
			if (!done) done = openDoors(level, player);
			if (done) {
				WorldUtil.playTo(player, ModSounds.CREAK, 0.6F, 0.8F);
				Compat.actionBar(player, Component.translatable("memory.herobrine.visited").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			}
		});
	}

	/** Minden ajtó nyitva, pedig becsuktad. */
	private static boolean openDoors(ServerLevel level, ServerPlayer player) {
		int opened = 0;
		BlockPos center = player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-12, -4, -12), center.offset(12, 4, 12))) {
			BlockState state = level.getBlockState(pos);
			if (state.getBlock() instanceof DoorBlock && state.hasProperty(DoorBlock.OPEN) && !state.getValue(DoorBlock.OPEN)
					&& state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && !Protection.isProtected(level, pos)) {
				level.setBlock(pos, state.setValue(DoorBlock.OPEN, true), Block.UPDATE_ALL);
				BlockState upper = level.getBlockState(pos.above());
				if (upper.getBlock() == state.getBlock()) {
					level.setBlock(pos.above(), upper.setValue(DoorBlock.OPEN, true), Block.UPDATE_ALL);
				}
				if (++opened >= 6) break;
			}
		}
		return opened > 0;
	}

	public static void reset() {
		AWAY_SINCE.clear();
	}

	private Memory() {
	}
}
