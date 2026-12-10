package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.block.HauntedMirrorBlock;
import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.world.BuildQueue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tükörvilág: a kísértett tükörbe nézve éjjel átkerülsz a túloldalra. Ott a környék torz, tükrözött másolata áll,
 * sötétben, fény nélkül; és a tükörképed sem egészen te vagy. Ha a másolatban ágy van, rájössz: ez a saját házad.
 */
public final class MirrorWorld {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(MirrorWorld::reset);
	}

	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, HerobrineMod.id("mirror"));
	private static final int RADIUS = 20, DOWN = 6, UP = 14;
	private static final int TIME_LIMIT = 20 * 120;
	private static final Map<UUID, Visit> VISITS = new HashMap<>();
	private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

	private static final class Visit {
		final long until;
		final boolean bed;
		final BlockPos mirror;
		int age;

		Visit(long until, boolean bed, BlockPos mirror) {
			this.until = until;
			this.bed = bed;
			this.mirror = mirror;
		}
	}

	private MirrorWorld() {
	}

	public static boolean isIn(Level level) {
		return level.dimension() == LEVEL;
	}

	public static void reset() {
		VISITS.clear();
		COOLDOWN.clear();
	}

	public static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
		if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(ModBlocks.HAUNTED_MIRROR)) return InteractionResult.PASS;
		if (isIn(level)) {
			leave(sp, false);
			return InteractionResult.SUCCESS;
		}
		if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
		long now = level.getServer().getTickCount();
		if (!Compat.isDark(level) || level.dimension() != Level.OVERWORLD || now - COOLDOWN.getOrDefault(sp.getUUID(), -1_000_000L) < 20L * 60 * 5) {
			Compat.actionBar(sp, Component.translatable("mirror.herobrine.only_you").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			return InteractionResult.SUCCESS;
		}
		COOLDOWN.put(sp.getUUID(), now);
		enter(sp, level, pos, state.getValue(HauntedMirrorBlock.FACING));
		return InteractionResult.SUCCESS;
	}

	private static void enter(ServerPlayer player, ServerLevel from, BlockPos mirror, Direction facing) {
		MinecraftServer server = from.getServer();
		ServerLevel target = server.getLevel(LEVEL);
		if (target == null) return;
		boolean zAxis = facing.getAxis() == Direction.Axis.Z;
		BuildQueue.Job job = BuildQueue.begin(target);
		boolean bed = copy(from, target, mirror, zAxis, job);
		UUID id = player.getUUID();
		Compat.actionBar(player, Component.translatable("mirror.herobrine.looking").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		job.submit(() -> {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			if (p != null && p.isAlive() && p.level() == from && p.blockPosition().closerThan(mirror, 6)) step(p, from, target, mirror, zAxis, bed);
		});
	}

	private static void step(ServerPlayer player, ServerLevel from, ServerLevel target, BlockPos mirror, boolean zAxis, boolean bed) {
		MinecraftServer server = from.getServer();
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		haunt.oldFrom = Compat.dimId(from);
		haunt.oldX = player.getBlockX();
		haunt.oldY = player.getBlockY();
		haunt.oldZ = player.getBlockZ();
		HauntData.get(server).setDirty();
		VISITS.put(player.getUUID(), new Visit(server.overworld().getGameTime() + TIME_LIMIT, bed, mirror));
		// A tükrözött helyedre kerülsz, a tükör "másik oldalára".
		double x = player.getX(), z = player.getZ();
		if (zAxis) z = 2 * (mirror.getZ() + 0.5) - z;
		else x = 2 * (mirror.getX() + 0.5) - x;
		float yaw = zAxis ? 180F - player.getYRot() : -player.getYRot();
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
		Compat.teleport(player, target, x, player.getY(), z, yaw, player.getXRot());
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("mirror.herobrine.enter").withStyle(ChatFormatting.DARK_GRAY)));
		WorldUtil.playTo(player, ModSounds.REVERSE_STEP, 1.0F, 0.7F);
		Achievements.award(player, "mirror");
	}

	/** A környék tükrözött, torz másolata; igaz, ha van benne ágy. */
	private static boolean copy(ServerLevel from, ServerLevel to, BlockPos mirror, boolean zAxis, BuildQueue.Placer out) {
		for (int cx = (mirror.getX() - RADIUS) >> 4; cx <= (mirror.getX() + RADIUS) >> 4; cx++) {
			for (int cz = (mirror.getZ() - RADIUS) >> 4; cz <= (mirror.getZ() + RADIUS) >> 4; cz++) to.getChunk(cx, cz);
		}
		boolean bed = false;
		BlockPos.MutableBlockPos src = new BlockPos.MutableBlockPos(), dst = new BlockPos.MutableBlockPos();
		Mirror flip = zAxis ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				boolean edge = dx * dx + dz * dz > RADIUS * RADIUS;
				for (int dy = -DOWN; dy <= UP; dy++) {
					src.set(mirror.getX() + dx, mirror.getY() + dy, mirror.getZ() + dz);
					dst.set(zAxis ? src.getX() : mirror.getX() - dx, src.getY(), zAxis ? mirror.getZ() - dz : src.getZ());
					BlockState state = edge ? Blocks.AIR.defaultBlockState() : from.getBlockState(src);
					if (state.getBlock() instanceof BedBlock) bed = true;
					out.set(dst, distort(from, src, state.mirror(flip)));
				}
			}
		}
		return bed;
	}

	private static BlockState distort(ServerLevel level, BlockPos pos, BlockState state) {
		if (state.isAir()) return state;
		if (state.getLightEmission() > 0 && !state.is(ModBlocks.HAUNTED_MIRROR)) return Blocks.AIR.defaultBlockState();
		if (!state.getFluidState().isEmpty()) return state.getFluidState().isSource() ? state : Blocks.AIR.defaultBlockState();
		long h = pos.asLong() * 0x9E3779B97F4A7C15L;
		int r = (int) ((h >>> 40) & 1023);
		if (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)) return state.is(Blocks.GLASS) ? Blocks.TINTED_GLASS.defaultBlockState() : state;
		boolean full = state.isCollisionShapeFullBlock(level, pos);
		if (!full || level.getBlockEntity(pos) != null) return state;
		if (r % 17 == 0) return Blocks.SOUL_SOIL.defaultBlockState();
		if (r % 19 == 0) return Blocks.BLACKSTONE.defaultBlockState();
		if (r % 29 == 0) return Blocks.DEEPSLATE.defaultBlockState();
		return state;
	}

	/** Tickenként. */
	public static void tick(MinecraftServer server) {
		if (VISITS.isEmpty() || server.getTickCount() % 5 != 0) return;
		long now = server.overworld().getGameTime();
		for (UUID id : java.util.List.copyOf(VISITS.keySet())) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			Visit visit = VISITS.get(id);
			if (player == null || !isIn(player.level())) {
				VISITS.remove(id);
				continue;
			}
			ServerLevel level = (ServerLevel) player.level();
			visit.age += 5;
			if (visit.age == 80 && visit.bed) {
				Achievements.award(player, "same_place");
				Chronicle.note(player, "same_place", null, true);
				Compat.actionBar(player, Component.translatable("mirror.herobrine.same_place").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
				WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.7F);
			}
			// A tükörképed: Herobrine, aki úgy mozog, ahogy te.
			if (visit.age == 20 * 25) {
				BlockPos at = WorldUtil.behind(level, player, 10);
				if (at != null) HauntDirector.spawnAt(level, player, at, HerobrineEntity.Mode.STALK, Phase.HOSTILE, TIME_LIMIT);
			}
			Entity hero = HauntDirector.getActive(server);
			if (hero != null && hero.level() == level && hero.distanceToSqr(player) < 2.5) {
				leave(player, true);
				continue;
			}
			if (now > visit.until) leave(player, true);
		}
	}

	public static void leave(ServerPlayer player, boolean caught) {
		VISITS.remove(player.getUUID());
		MinecraftServer server = player.level().getServer();
		if (HauntDirector.getActive(server) != null && HauntDirector.getActive(server).level() == player.level()) HauntDirector.removeActive(server);
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		ServerLevel back = null;
		for (ServerLevel l : server.getAllLevels()) if (Compat.dimId(l).equals(haunt.oldFrom)) back = l;
		BlockPos to = new BlockPos(haunt.oldX, haunt.oldY, haunt.oldZ);
		if (back == null || isIn(back)) {
			back = server.overworld();
			to = Compat.spawnPos(back);
		}
		haunt.oldFrom = "";
		HauntData.get(server).setDirty();
		BlockPos stand = WorldUtil.findGround(back, to.getX(), to.getY() + 2, to.getZ(), 6);
		if (stand == null) stand = to;
		Compat.teleport(player, back, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, player.getYRot() + 180F, 0F);
		if (caught) {
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("mirror.herobrine.caught").withStyle(ChatFormatting.DARK_RED)));
			player.addEffect(new MobEffectInstance(Compat.NAUSEA, 120, 0));
			Compat.hurt(player, back.damageSources().magic(), 3.0F);
			HauntLog.change(player, haunt, 3.0F, "mirror");
			WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.9F);
		} else {
			WorldUtil.playTo(player, ModSounds.REVERSE_STEP, 0.8F, 1.2F);
		}
	}

	public static void onJoin(ServerPlayer player) {
		if (isIn(player.level()) && !VISITS.containsKey(player.getUUID())) leave(player, false);
	}
}
