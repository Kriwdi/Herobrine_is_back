package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.world.BuildQueue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Az álomvilág: alvás közben néha átkerülsz a környezeted kifehérített, torz másolatába. Herobrine is ott van,
 * és közeledik. Találd meg a kijáratot (a fekete kaput a fényoszlop alatt), mielőtt utolér.
 */
public final class Dreams {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Dreams::reset);
	}

	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, HerobrineMod.id("dream"));
	private static final int RADIUS = 26, DOWN = 10, UP = 22;
	private static final int TIME_LIMIT = 20 * 150;

	public enum Kind { CHASE, MAZE, LOOP }

	/** Az álom: honnan jöttél, hol a kijárat; a hurok-szobánál a szoba közepe, az ajtó és a körök száma. */
	private static final class Dream {
		final ResourceKey<Level> from;
		final BlockPos bed;
		BlockPos exit;
		final long until;
		final Kind kind;
		BlockPos room;
		int loops;

		Dream(ResourceKey<Level> from, BlockPos bed, BlockPos exit, long until, Kind kind) {
			this.from = from;
			this.bed = bed;
			this.exit = exit;
			this.until = until;
			this.kind = kind;
		}
	}

	/** A labirintus- és hurok-álmok messze, a "valódi" másolatoktól külön épülnek. */
	private static final int FAR = 1_000_000;

	private static final Map<UUID, Dream> DREAMS = new HashMap<>();
	private static final java.util.Set<UUID> PENDING = new java.util.HashSet<>();

	public static boolean isIn(Level level) {
		return level.dimension() == LEVEL;
	}

	public static boolean dreaming(ServerPlayer player) {
		return DREAMS.containsKey(player.getUUID());
	}

	/** Belépés az álomba (alvás közben). */
	public static boolean enter(ServerPlayer player, BlockPos bed) {
		MinecraftServer server = player.level().getServer();
		ServerLevel dream = server.getLevel(LEVEL);
		ServerLevel from = (ServerLevel) player.level();
		if (dream == null || isIn(from) || dreaming(player) || PENDING.contains(player.getUUID())) return false;
		float roll = player.getRandom().nextFloat();
		Kind kind = roll < 0.5F ? Kind.CHASE : roll < 0.75F ? Kind.MAZE : Kind.LOOP;
		long until = server.overworld().getGameTime() + TIME_LIMIT + 200;
		// Az álom több tick alatt épül fel (BuildQueue); addig alszol tovább.
		BuildQueue.Job job = BuildQueue.begin(dream);
		Dream d;
		BlockPos stand;
		switch (kind) {
			case MAZE -> {
				BlockPos origin = new BlockPos(bed.getX(), 120, bed.getZ() + FAR);
				BlockPos[] ends = DreamRooms.maze(job, dream, origin, player.getRandom());
				stand = ends[0];
				d = new Dream(from.dimension(), bed, ends[1], until, kind);
				d.room = ends[2];
			}
			case LOOP -> {
				BlockPos center = new BlockPos(bed.getX(), 160, bed.getZ() + FAR + 80);
				DreamRooms.loopRoom(job, dream, center, 0);
				stand = center;
				d = new Dream(from.dimension(), bed, null, until, kind);
				d.room = center;
			}
			default -> {
				copy(from, dream, bed, job);
				stand = null;
				d = new Dream(from.dimension(), bed, null, until, kind);
			}
		}
		UUID id = player.getUUID();
		PENDING.add(id);
		job.submit(() -> {
			PENDING.remove(id);
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			if (p == null || p.level() != from || !p.isAlive()) return;
			BlockPos at = stand;
			if (kind == Kind.CHASE) {
				d.exit = placeExit(dream, bed, p);
				if (d.exit == null) return;
				at = standAbove(dream, bed);
			}
			finish(p, server, dream, from, bed, d, at);
		});
		return true;
	}

	private static void finish(ServerPlayer player, MinecraftServer server, ServerLevel dream, ServerLevel from, BlockPos bed, Dream d, BlockPos stand) {
		Kind kind = d.kind;
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		haunt.dreamFrom = Compat.dimId(from);
		haunt.dreamX = bed.getX();
		haunt.dreamY = bed.getY();
		haunt.dreamZ = bed.getZ();
		HauntData.get(server).setDirty();
		DREAMS.put(player.getUUID(), d);
		Compat.teleport(player, dream, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, kind == Kind.LOOP ? 180F : player.getYRot(), 0F);
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("dream.herobrine.title").withStyle(ChatFormatting.WHITE)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("dream.herobrine.subtitle." + kind.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GRAY)));
		WorldUtil.playTo(player, ModSounds.DRONE, 0.9F, 1.3F);
		final BlockPos start = stand;
		if (kind == Kind.CHASE) {
			// Herobrine messze, a kijárattal ellentétes oldalon jelenik meg, és közeledik.
			Scheduler.later(60, () -> {
				if (!dreaming(player) || !isIn(player.level())) return;
				int dx = Integer.signum(start.getX() - d.exit.getX()), dz = Integer.signum(start.getZ() - d.exit.getZ());
				BlockPos at = standAbove(dream, start.offset(dx * 14 + 1, 0, dz * 14 + 1));
				HauntDirector.spawnAt(dream, player, at, HerobrineEntity.Mode.STALK, Phase.HOSTILE, TIME_LIMIT);
			});
		} else if (kind == Kind.MAZE) {
			// A labirintus közepéről indul, fél perc múlva.
			Scheduler.later(20 * 30, () -> {
				if (!dreaming(player) || !isIn(player.level())) return;
				HauntDirector.spawnAt(dream, player, d.room, HerobrineEntity.Mode.STALK, Phase.MISCHIEF, TIME_LIMIT);
			});
		}
	}

	/** A környék kifehérített, torz másolata. */
	private static void copy(ServerLevel from, ServerLevel dream, BlockPos center, BuildQueue.Placer out) {
		for (int cx = (center.getX() - RADIUS) >> 4; cx <= (center.getX() + RADIUS) >> 4; cx++) {
			for (int cz = (center.getZ() - RADIUS) >> 4; cz <= (center.getZ() + RADIUS) >> 4; cz++) dream.getChunk(cx, cz);
		}
		BlockPos.MutableBlockPos src = new BlockPos.MutableBlockPos();
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				boolean edge = dx * dx + dz * dz > RADIUS * RADIUS;
				for (int dy = -DOWN; dy <= UP; dy++) {
					src.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					BlockState state = edge ? Blocks.AIR.defaultBlockState() : bleach(from, src, from.getBlockState(src));
					out.set(src, state);
				}
			}
		}
	}

	private static BlockState bleach(ServerLevel level, BlockPos pos, BlockState state) {
		if (state.isAir()) return state;
		long h = pos.asLong() * 0x9E3779B97F4A7C15L;
		int r = (int) ((h >>> 40) & 1023);
		if (!state.getFluidState().isEmpty()) return r % 9 == 0 ? hu.kriwdi.herobrine.world.Build.id("white_stained_glass") : Blocks.AIR.defaultBlockState();
		boolean full = state.isCollisionShapeFullBlock(level, pos) || level.getBlockEntity(pos) != null;
		if (!full) return state.getLightEmission() > 0 ? Blocks.AIR.defaultBlockState() : state;
		if (r % 23 == 0) return Blocks.AIR.defaultBlockState();
		if (r % 7 == 0) return Blocks.CALCITE.defaultBlockState();
		if (r % 11 == 0) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
		if (r % 13 == 0) return Blocks.BONE_BLOCK.defaultBlockState();
		return hu.kriwdi.herobrine.world.Build.id("white_concrete");
	}

	private static BlockPos standAbove(ServerLevel level, BlockPos pos) {
		for (int y = pos.getY() + 12; y > pos.getY() - 12; y--) {
			BlockPos p = new BlockPos(pos.getX(), y, pos.getZ());
			if (!level.getBlockState(p.below()).isAir() && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) return p;
		}
		return pos;
	}

	/** A kijárat: fekete kapu, fölötte fényoszlop. */
	private static BlockPos placeExit(ServerLevel dream, BlockPos bed, ServerPlayer player) {
		for (int i = 0; i < 12; i++) {
			double a = player.getRandom().nextDouble() * Math.PI * 2;
			int dist = 16 + player.getRandom().nextInt(6);
			BlockPos at = standAbove(dream, bed.offset((int) (Math.cos(a) * dist), 0, (int) (Math.sin(a) * dist)));
			if (dream.getBlockState(at.below()).isAir()) continue;
			for (int u = -2; u <= 2; u++) {
				for (int v = 0; v <= 4; v++) {
					boolean edge = Math.abs(u) == 2 || v == 4;
					dream.setBlock(at.east(u).above(v), edge ? hu.kriwdi.herobrine.world.Build.id("black_concrete") : Blocks.AIR.defaultBlockState(), 3);
				}
			}
			for (int v = 5; v < 30; v++) dream.setBlock(at.above(v), Blocks.END_ROD.defaultBlockState(), 3);
			return at;
		}
		return null;
	}

	/** 5 tickenként. */
	public static void tick(MinecraftServer server) {
		if (DREAMS.isEmpty() || server.getTickCount() % 5 != 0) return;
		long now = server.overworld().getGameTime();
		for (UUID id : java.util.List.copyOf(DREAMS.keySet())) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			Dream dream = DREAMS.get(id);
			if (player == null) {
				DREAMS.remove(id);
				continue;
			}
			if (!isIn(player.level())) {
				DREAMS.remove(id);
				continue;
			}
			ServerLevel level = (ServerLevel) player.level();
			if (dream.kind == Kind.LOOP) tickLoop(level, player, dream);
			if (dream.exit == null) {
				if (now > dream.until) wake(player, false);
				continue;
			}
			Compat.particlesTo(level, player, ParticleTypes.END_ROD, dream.exit.getX() + 0.5, dream.exit.getY() + 1.5, dream.exit.getZ() + 0.5, 6, 0.6, 1.2, 0.1, 0.01);
			if (player.blockPosition().distSqr(dream.exit) <= 4) {
				wake(player, true);
				continue;
			}
			Entity hero = HauntDirector.getActive(server);
			if (hero != null && hero.level() == level && hero.distanceToSqr(player) < 2.5) {
				wake(player, false);
				continue;
			}
			if (now > dream.until) wake(player, false);
		}
	}

	/** Hurok-szoba: az ajtón kilépve ugyanabba a szobába érsz vissza, és minden körben valami más lesz. */
	private static void tickLoop(ServerLevel level, ServerPlayer player, Dream dream) {
		BlockPos c = dream.room;
		if (player.getZ() > c.getZ() - DreamRooms.LOOP_HALF - 2.5) return;
		if (Math.abs(player.getX() - (c.getX() + 0.5)) > 3) return;
		dream.loops++;
		DreamRooms.loopRoom(BuildQueue.direct(level), level, c, dream.loops);
		if (dream.loops >= 3 && dream.exit == null) dream.exit = DreamRooms.loopExit(BuildQueue.direct(level), c);
		Compat.teleport(player, level, c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 180F, 0F);
		WorldUtil.playTo(player, ModSounds.REVERSE_STEP, 0.8F, 1.0F - dream.loops * 0.08F);
		Compat.actionBar(player, Component.translatable("dream.herobrine.loop." + Math.min(dream.loops, 5)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		if (dream.loops == 4) {
			BlockPos corner = c.offset(-DreamRooms.LOOP_HALF + 1, 0, -DreamRooms.LOOP_HALF + 1);
			HauntDirector.spawnAt(level, player, corner, HerobrineEntity.Mode.STALK, Phase.HOSTILE, TIME_LIMIT);
		}
	}

	/** Ébredés: siker (a kijáraton át) vagy kudarc (elkapott / lejárt az idő). */
	public static void wake(ServerPlayer player, boolean escaped) {
		Dream dream = DREAMS.remove(player.getUUID());
		MinecraftServer server = player.level().getServer();
		HauntDirector.removeActive(server);
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		ServerLevel back = dream == null ? null : server.getLevel(dream.from);
		BlockPos bed = dream == null ? null : dream.bed;
		if (back == null) {
			back = server.overworld();
			bed = haunt.dreamFrom.isEmpty() ? Compat.spawnPos(back) : new BlockPos(haunt.dreamX, haunt.dreamY, haunt.dreamZ);
		}
		haunt.dreamFrom = "";
		HauntData.get(server).setDirty();
		BlockPos stand = WorldUtil.findGround(back, bed.getX(), bed.getY() + 2, bed.getZ(), 6);
		if (stand == null) stand = bed.above();
		Compat.teleport(player, back, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, player.getYRot(), 0F);
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		if (escaped) {
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("dream.herobrine.escaped").withStyle(ChatFormatting.GRAY)));
			Achievements.award(player, "lucid_dream");
			reward(player, haunt, dream == null ? Kind.CHASE : dream.kind);
			if (server.getPlayerList().getPlayerCount() == 1 && back.dimension() == Level.OVERWORLD) {
				long time = Compat.dayTime(back);
				// Felébred: a következő reggel (a napszámláló megmarad).
				Compat.setDayTime(back, time - time % 24000L + 24000L);
			}
		} else {
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("dream.herobrine.caught").withStyle(ChatFormatting.DARK_RED)));
			player.addEffect(new MobEffectInstance(Compat.NAUSEA, 160, 0));
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
			Compat.hurt(player, back.damageSources().magic(), 4.0F);
			HauntLog.change(player, haunt, 5.0F, "dream");
			WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.8F);
		}
	}

	/** A megfejtett álom jutalma: tapasztalat, néha egy elveszett lap; öt után achievement. */
	private static void reward(ServerPlayer player, PlayerHaunt haunt, Kind kind) {
		haunt.dreamsSolved++;
		player.giveExperiencePoints(15 + kind.ordinal() * 10);
		if (player.getRandom().nextFloat() < 0.25F + kind.ordinal() * 0.1F) {
			net.minecraft.world.item.ItemStack page = new net.minecraft.world.item.ItemStack(hu.kriwdi.herobrine.ModItems.LOST_PAGE);
			if (!player.getInventory().add(page)) Compat.drop(player, page);
		}
		if (kind != Kind.CHASE) Chronicle.note(player, "dream_" + kind.name().toLowerCase(java.util.Locale.ROOT), null, true);
		if (haunt.dreamsSolved >= 5) Achievements.award(player, "dream_walker");
	}

	/** Belépéskor: aki az álomban jelentkezett ki, felébred. */
	public static void onJoin(ServerPlayer player) {
		if (isIn(player.level()) && !dreaming(player)) wake(player, false);
	}

	public static void reset() {
		DREAMS.clear();
		PENDING.clear();
	}

	private Dreams() {
	}
}
