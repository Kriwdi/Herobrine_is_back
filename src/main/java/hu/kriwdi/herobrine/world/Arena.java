package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Herobrine kastélya: egy hatalmas, a lávatenger fölé emelkedő erőd a Netherben.
 * Az Elfeledett térkép jelöli ki a helyét, és akkor épül fel, amikor egy játékos a közelébe ér.
 * Csapdák, őrök és spawnerek védik; a donjon tetején, a trónteremben van az idéző oltár.
 * Ha Herobrine-t legyőzik, a kastély összeomlik, és csak egy új kastélyban lehet újra kihívni.
 */
public final class Arena {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Arena::reset);
	}

	/** A kastély udvarának padlómagassága. */
	public static final int FLOOR_Y = 72;
	/** Az oltár helye a kastély középpontjához képest (a trónterem közepén). */
	public static final int ALTAR_DY = 22;
	public static final int ALTAR_DZ = -16;
	private static final int CAVERN_RADIUS = 50;
	private static final int ISLAND_RADIUS = 34;
	private static final int FLAGS_FAST = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final int FLAGS = Block.UPDATE_CLIENTS;

	private static final Deque<Runnable> JOB = new ArrayDeque<>();
	/** Lépés, ami a feldolgozást a következő tickre halasztja (látványos, lassú összeomláshoz). */
	private static final Runnable YIELD = () -> { };
	/** Lépés, ami addig vár, amíg a kastély összes chunkja be nem töltődött. */
	private static final Runnable WAIT_CHUNKS = () -> { };
	private static ServerLevel jobLevel;
	private static final List<long[]> FORCED = new ArrayList<>();
	private static Runnable onJobDone;
	private static boolean collapsing;

	// ---------------- Hely és állapot ----------------

	/** Hely kijelölése a játékostól 500-900 blokkra. */
	public static void chooseLocation(ServerPlayer player, HauntData data) {
		RandomSource random = player.getRandom();
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = 500 + random.nextDouble() * 400;
		data.arenaX = (int) (player.getX() + Math.cos(angle) * dist);
		data.arenaZ = (int) (player.getZ() + Math.sin(angle) * dist);
		data.arenaY = FLOOR_Y;
		data.hasArena = true;
		data.arenaBuilt = false;
		data.castleVersion = HauntData.CASTLE_VERSION;
		data.setDirty();
	}

	/** A kastély középpontja (udvar, padlószint). */
	public static BlockPos origin(HauntData data) {
		return new BlockPos(data.arenaX, data.arenaY, data.arenaZ);
	}

	/** Az idéző oltár helye a trónteremben. */
	public static BlockPos center(HauntData data) {
		return origin(data).offset(0, ALTAR_DY, ALTAR_DZ);
	}

	public static boolean isBusy() {
		return !JOB.isEmpty();
	}

	public static boolean isCollapsing() {
		return collapsing;
	}

	/** A kastély területe (csapdák, menekülés figyelése). */
	public static AABB bounds(HauntData data) {
		BlockPos o = origin(data);
		return new AABB(o.getX() - 36, o.getY() - 6, o.getZ() - 36, o.getX() + 37, o.getY() + 48, o.getZ() + 60);
	}

	/** Másodpercenként: a kastély felépítése, ha egy játékos a közelébe ér. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		if (!data.hasArena || data.arenaBuilt || isBusy()) return;
		ServerLevel nether = server.getLevel(Level.NETHER);
		if (nether == null) return;
		for (ServerPlayer player : nether.players()) {
			double dx = player.getX() - data.arenaX;
			double dz = player.getZ() - data.arenaZ;
			if (dx * dx + dz * dz > 112 * 112) continue;
			startBuild(nether, data, false);
			hu.kriwdi.herobrine.haunt.Achievements.award(player, "sanctum");
			return;
		}
	}

	/** Minden tickben: építés/összeomlás lépései és a csapdák. */
	public static void serverTick(MinecraftServer server) {
		if (!JOB.isEmpty()) {
			long start = System.nanoTime();
			while (!JOB.isEmpty() && System.nanoTime() - start < 25_000_000L) {
				Runnable step = JOB.peek();
				if (step == WAIT_CHUNKS) {
					if (!chunksReady()) break;
					JOB.poll();
					continue;
				}
				JOB.poll();
				if (step == YIELD) break;
				step.run();
			}
			if (JOB.isEmpty()) {
				releaseChunks(server);
				collapsing = false;
				if (onJobDone != null) {
					Runnable done = onJobDone;
					onJobDone = null;
					done.run();
				}
			}
			return;
		}
		if (server.getTickCount() % 4 == 0) {
			Traps.tick(server);
		}
	}

	public static void startBuild(ServerLevel level, HauntData data, boolean immediate) {
		BlockPos origin = origin(data);
		data.arenaBuilt = true;
		data.castleVersion = HauntData.CASTLE_VERSION;
		data.setDirty();
		forceChunks(level, origin, CAVERN_RADIUS + 12);
		JOB.add(WAIT_CHUNKS);
		for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(origin)) < 70 * 70)) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 30, 0));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 60, 0));
		}
		queueBuild(level, origin, level.getRandom());
		onJobDone = () -> {
			populate(level, origin, level.getRandom());
			HerobrineMod.LOGGER.info("Herobrine's castle has risen at {}", origin);
		};
		if (immediate) {
			while (!JOB.isEmpty()) JOB.poll().run(); // a várakozó lépések itt üresek
			releaseChunks(level.getServer());
			Runnable done = onJobDone;
			onJobDone = null;
			if (done != null) done.run();
		}
	}

	private static boolean chunksReady() {
		if (jobLevel == null) return true;
		for (long[] chunk : FORCED) {
			if (!jobLevel.hasChunk((int) chunk[0], (int) chunk[1])) return false;
		}
		return true;
	}

	private static void forceChunks(ServerLevel level, BlockPos center, int radius) {
		jobLevel = level;
		for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
			for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
				if (level.setChunkForced(cx, cz, true)) {
					FORCED.add(new long[]{cx, cz});
				}
			}
		}
	}

	private static void releaseChunks(MinecraftServer server) {
		ServerLevel nether = server.getLevel(Level.NETHER);
		if (nether != null) {
			for (long[] chunk : FORCED) {
				nether.setChunkForced((int) chunk[0], (int) chunk[1], false);
			}
		}
		FORCED.clear();
	}

	// ---------------- Építés ----------------

	private static void set(ServerLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, FLAGS);
	}

	private static BlockState stair(Block block, Direction facing, boolean top) {
		return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
	}

	private static void queueBuild(ServerLevel level, BlockPos o, RandomSource random) {
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState lava = Blocks.LAVA.defaultBlockState();
		int top = Math.min(o.getY() + 46, 118);

		// 1) A barlang kivájása, alul lávatenger
		for (int y = o.getY() - 37; y <= top; y++) {
			final int fy = y;
			JOB.add(() -> {
				BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
				for (int dx = -CAVERN_RADIUS; dx <= CAVERN_RADIUS; dx++) {
					for (int dz = -CAVERN_RADIUS; dz <= CAVERN_RADIUS; dz++) {
						int d2 = dx * dx + dz * dz;
						// a barlangfal szabálytalan: a széle hullámzik
						double edge = CAVERN_RADIUS - 2.5 + 2.5 * Math.sin(dx * 0.31 + fy * 0.2) * Math.cos(dz * 0.27);
						if (d2 > edge * edge) continue;
						pos.set(o.getX() + dx, fy, o.getZ() + dz);
						BlockState current = level.getBlockState(pos);
						if (current.is(Blocks.BEDROCK)) continue;
						BlockState target = fy <= o.getY() - 33 ? lava : air;
						if (current != target) level.setBlock(pos, target, FLAGS_FAST);
					}
				}
			});
		}

		// 2) A lebegő sziget (fordított kúp)
		JOB.add(() -> {
			BlockState blackstone = Blocks.BLACKSTONE.defaultBlockState();
			BlockState basalt = Blocks.BASALT.defaultBlockState();
			BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
			for (int dy = -2; dy >= -31; dy--) {
				double r = dy >= -5 ? ISLAND_RADIUS : ISLAND_RADIUS * Math.pow(1.0 - (-dy - 5) / 27.0, 0.75);
				for (int dx = -ISLAND_RADIUS - 1; dx <= ISLAND_RADIUS + 1; dx++) {
					for (int dz = -ISLAND_RADIUS - 1; dz <= ISLAND_RADIUS + 1; dz++) {
						double dist = Math.max(Math.abs(dx), Math.abs(dz)) * 0.55 + Math.sqrt(dx * dx + dz * dz) * 0.45;
						double jitter = Math.sin(dx * 0.7 + dz * 0.3 + dy) * 1.3;
						if (dist > r + jitter) continue;
						float roll = random.nextFloat();
						set(level, o.offset(dx, dy, dz), roll < 0.07F ? magma : roll < 0.35F ? basalt : blackstone);
					}
				}
			}
		});

		// 3) Udvar padlója
		JOB.add(() -> {
			BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
			BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
			BlockState chiseled = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
			BlockState path = Blocks.NETHER_BRICKS.defaultBlockState();
			for (int dx = -33; dx <= 33; dx++) {
				for (int dz = -33; dz <= 33; dz++) {
					BlockState state;
					if (Math.abs(dx) <= 2 && dz >= -2) state = path;
					else if (dx % 6 == 0 && dz % 6 == 0) state = chiseled;
					else state = random.nextFloat() < 0.15F ? cracked : bricks;
					set(level, o.offset(dx, -1, dz), state);
				}
			}
		});

		// 4) Külső falak, kapu
		JOB.add(() -> outerWalls(level, o, random));
		// 5) Saroktornyok
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				final BlockPos tower = o.offset(sx * 32, 0, sz * 32);
				final Direction door = sz > 0 ? Direction.NORTH : Direction.SOUTH;
				JOB.add(() -> tower(level, tower, door, random));
			}
		}
		// 6) Híd a barlang faláig
		JOB.add(() -> bridge(level, o, random));
		// 7) Donjon
		for (int dy = 0; dy <= 44; dy++) {
			final int fdy = dy;
			JOB.add(() -> keepLayer(level, o, fdy, random));
		}
		JOB.add(() -> keepInterior(level, o, random));
		JOB.add(() -> throneRoom(level, o, random));
		// 8) Udvar díszei és csapdák helye
		JOB.add(() -> courtyard(level, o, random));
		JOB.add(() -> Traps.build(level, o));
	}

	private static void outerWalls(ServerLevel level, BlockPos o, RandomSource random) {
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState trim = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int dx = -32; dx <= 32; dx++) {
			for (int dz = -32; dz <= 32; dz++) {
				boolean ring = Math.abs(dx) >= 31 || Math.abs(dz) >= 31;
				if (!ring) continue;
				for (int dy = 0; dy <= 12; dy++) {
					set(level, o.offset(dx, dy, dz), dy == 12 ? trim : random.nextFloat() < 0.12F ? cracked : bricks);
				}
				boolean outer = Math.abs(dx) == 32 || Math.abs(dz) == 32;
				if (outer && (dx + dz) % 2 == 0) {
					set(level, o.offset(dx, 13, dz), bricks);
				}
			}
		}
		// Kapu a déli falon
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = 31; dz <= 32; dz++) {
				for (int dy = 0; dy <= 7; dy++) {
					set(level, o.offset(dx, dy, dz), dy == 7 ? trim : air);
				}
				set(level, o.offset(dx, -1, dz), Blocks.NETHER_BRICKS.defaultBlockState());
			}
		}
		// Félig felhúzott rács
		for (int dx = -3; dx <= 3; dx++) {
			set(level, o.offset(dx, 6, 32), Blocks.IRON_BARS.defaultBlockState());
		}
		// Fáklyák a falakon
		for (int i = -24; i <= 24; i += 12) {
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				BlockPos wall = o.offset(dir.getStepX() * 30 + (dir.getAxis() == Direction.Axis.Z ? i : 0), 5,
						dir.getStepZ() * 30 + (dir.getAxis() == Direction.Axis.X ? i : 0));
				if (Math.abs(wall.getX() - o.getX()) <= 3 && wall.getZ() - o.getZ() == 30) continue;
				set(level, wall, Blocks.SOUL_LANTERN.defaultBlockState());
			}
		}
	}

	private static void tower(ServerLevel level, BlockPos center, Direction doorSide, RandomSource random) {
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState floor = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > 5.6) continue;
				for (int dy = -1; dy <= 27; dy++) {
					BlockPos pos = center.offset(dx, dy, dz);
					if (dist > 4.4) {
						if (dy <= 26) set(level, pos, random.nextFloat() < 0.1F ? cracked : bricks);
						else if ((dx + dz) % 2 == 0) set(level, pos, bricks);
					} else if (dy == -1 || dy == 9 || dy == 18 || dy == 26) {
						set(level, pos, floor);
					} else {
						set(level, pos, air);
					}
				}
			}
		}
		// Létra a déli belső falon, lyukakkal a szinteken
		for (int dy = 0; dy <= 26; dy++) {
			BlockPos ladder = center.offset(0, dy, 4);
			set(level, ladder, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
		}
		// Ajtó az udvar felé
		BlockPos door = center.relative(doorSide, 5);
		for (int w = -1; w <= 1; w++) {
			for (int dy = 0; dy <= 2; dy++) {
				BlockPos pos = door.relative(doorSide.getClockWise(), w).above(dy);
				set(level, pos, air);
				set(level, pos.relative(doorSide.getOpposite()), air);
			}
		}
		// Kilátó a tetőn: lámpások
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			set(level, center.relative(dir, 3).above(27), Blocks.SOUL_LANTERN.defaultBlockState());
		}
		set(level, center.above(5), Blocks.SOUL_LANTERN.defaultBlockState());
	}

	private static void bridge(ServerLevel level, BlockPos o, RandomSource random) {
		BlockState bricks = Blocks.NETHER_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_NETHER_BRICKS.defaultBlockState();
		BlockState fence = Blocks.NETHER_BRICK_FENCE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int dz = 33; dz <= 62; dz++) {
			for (int dx = -3; dx <= 3; dx++) {
				BlockPos pos = o.offset(dx, -1, dz);
				if (Math.abs(dx) == 3) {
					set(level, pos, bricks);
					set(level, pos.above(), fence);
				} else {
					set(level, pos, random.nextFloat() < 0.15F ? cracked : bricks);
				}
				// alagút a barlang falában
				if (dz > 46) {
					for (int dy = 0; dy <= 4; dy++) {
						if (Math.abs(dx) < 3 || dy > 1) set(level, pos.above(dy + 1), air);
					}
				}
			}
			if (dz % 6 == 0) {
				set(level, o.offset(3, 1, dz), Blocks.NETHER_BRICK_WALL.defaultBlockState());
				set(level, o.offset(3, 2, dz), Blocks.SOUL_LANTERN.defaultBlockState());
				set(level, o.offset(-3, 1, dz), Blocks.NETHER_BRICK_WALL.defaultBlockState());
				set(level, o.offset(-3, 2, dz), Blocks.SOUL_LANTERN.defaultBlockState());
			}
			// lánc tartja a hidat alulról
			if (dz % 8 == 4) {
				for (int d = 2; d < 10; d++) set(level, o.offset(0, -d, dz), Compat.CHAIN);
			}
		}
	}

	/** A donjon falai, födémei és tornya rétegenként (x: -14..14, z: -30..-2). */
	private static void keepLayer(ServerLevel level, BlockPos o, int dy, RandomSource random) {
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
		BlockState floor = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
		BlockState trim = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int dx = -14; dx <= 14; dx++) {
			for (int dz = -30; dz <= -2; dz++) {
				BlockPos pos = o.offset(dx, dy, dz);
				boolean wall = Math.abs(dx) >= 13 || dz <= -29 || dz >= -3;
				boolean corner = Math.abs(dx) >= 12 && (dz <= -28 || dz >= -4);
				if (dy <= 34) {
					if (wall || corner) {
						BlockState state = dy == 10 || dy == 21 || dy == 34 ? trim
								: random.nextFloat() < 0.1F ? cracked : random.nextFloat() < 0.02F ? gilded : bricks;
						set(level, pos, state);
					} else if (dy == 10 || dy == 21 || dy == 34) {
						set(level, pos, dy == 34 ? bricks : floor);
					} else {
						set(level, pos, air);
					}
				} else if (dy == 35) {
					// tető mellvéd
					boolean edge = Math.abs(dx) == 14 || dz == -30 || dz == -2;
					set(level, pos, edge && (dx + dz) % 2 == 0 ? bricks : air);
				} else {
					// központi torony a tetőn
					int r = dy >= 42 ? 1 : 3;
					boolean in = Math.abs(dx) <= r && Math.abs(dz + 16) <= r;
					boolean shell = in && (Math.abs(dx) == r || Math.abs(dz + 16) == r);
					if (dy == 44 && dx == 0 && dz == -16) set(level, pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
					else if (shell) set(level, pos, dy == 41 ? gilded : bricks);
					else if (in) set(level, pos, air);
				}
			}
		}
	}

	private static void keepInterior(ServerLevel level, BlockPos o, RandomSource random) {
		BlockState air = Blocks.AIR.defaultBlockState();
		// Bejárat a déli falon
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -3; dz <= -2; dz++) {
				for (int dy = 0; dy <= 5; dy++) set(level, o.offset(dx, dy, dz), air);
			}
		}
		// Lépcső az 1. szintről a 2.-ra (keleti fal mentén, észak felé emelkedik)
		Block stairs = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
		for (int k = 0; k <= 10; k++) {
			for (int dx = 10; dx <= 11; dx++) {
				BlockPos step = o.offset(dx, k, -5 - k);
				set(level, step, stair(stairs, Direction.NORTH, false));
				for (int d = 1; d <= k; d++) set(level, step.below(d), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
				for (int h = 1; h <= 3; h++) set(level, step.above(h), air);
			}
		}
		// Lépcső a 2. szintről a trónterembe (nyugati fal mentén, dél felé emelkedik)
		for (int k = 0; k <= 10; k++) {
			for (int dx = -11; dx <= -10; dx++) {
				BlockPos step = o.offset(dx, 11 + k, -27 + k);
				set(level, step, stair(stairs, Direction.SOUTH, false));
				for (int d = 1; d <= k; d++) set(level, step.below(d), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
				for (int h = 1; h <= 3; h++) set(level, step.above(h), air);
			}
		}
		// Korlát a lépcsőnyílások mellett
		for (int dz = -15; dz <= -5; dz++) set(level, o.offset(9, 11, dz), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
		for (int dz = -26; dz <= -17; dz++) set(level, o.offset(-9, 22, dz), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());

		// 1. szint: csarnok oszlopokkal és parázstartókkal
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int z = -24; z <= -8; z += 8) {
				for (int dy = 0; dy <= 9; dy++) set(level, o.offset(sx * 6, dy, z), Blocks.POLISHED_BASALT.defaultBlockState());
			}
			set(level, o.offset(sx * 3, 0, -26), Blocks.SOUL_SOIL.defaultBlockState());
			set(level, o.offset(sx * 3, 1, -26), Blocks.SOUL_FIRE.defaultBlockState());
		}
		for (int z = -26; z <= -6; z += 5) set(level, o.offset(0, 9, z), Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));

		// 2. szint: börtöncellák az északi oldalon, könyvtár
		for (int cell = 0; cell < 3; cell++) {
			int x0 = -8 + cell * 6;
			for (int dx = x0; dx <= x0 + 4; dx++) {
				for (int dy = 11; dy <= 14; dy++) {
					set(level, o.offset(dx, dy, -23), dx == x0 || dx == x0 + 4 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState());
				}
			}
			set(level, o.offset(x0 + 2, 11, -27), Blocks.SOUL_LANTERN.defaultBlockState());
		}
		for (int dz = -20; dz <= -8; dz++) {
			for (int dy = 11; dy <= 14; dy++) {
				if (dz % 4 != 0) set(level, o.offset(-12, dy, dz), Blocks.BOOKSHELF.defaultBlockState());
			}
		}
		for (int z = -20; z <= -6; z += 7) set(level, o.offset(0, 20, z), Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
		chest(level, o.offset(-11, 11, -7), Direction.EAST, random);
		chest(level, o.offset(11, 0, -27), Direction.WEST, random);
	}

	private static void throneRoom(ServerLevel level, BlockPos o, RandomSource random) {
		BlockPos a = o.offset(0, ALTAR_DY, ALTAR_DZ);
		BlockState basalt = Blocks.POLISHED_BASALT.defaultBlockState();
		BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
		BlockState chiseled = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
		// Padlóminta
		for (int dx = -12; dx <= 12; dx++) {
			for (int dz = -28; dz <= -4; dz++) {
				if ((dx + dz) % 4 == 0 && random.nextFloat() < 0.5F) set(level, o.offset(dx, 21, dz), chiseled);
			}
		}
		// Oszlopok
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int z : new int[]{-23, -9}) {
				for (int dy = 22; dy <= 33; dy++) {
					set(level, o.offset(sx * 7, dy, z), dy == 26 || dy == 31 ? gilded : basalt);
				}
				set(level, o.offset(sx * 7, 32, z + 1), Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
			}
		}
		// Lávacsatorna a keleti fal mentén, alatta tömör
		for (int dz = -28; dz <= -4; dz++) {
			set(level, o.offset(12, 20, dz), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
			set(level, o.offset(12, 21, dz), Blocks.AIR.defaultBlockState());
		}
		// Lávakürtők a keleti falban (a 2. fázisban nyílnak meg)
		for (int z : vents()) {
			set(level, o.offset(13, 30, z), Blocks.AIR.defaultBlockState());
			set(level, o.offset(13, 31, z), Blocks.MAGMA_BLOCK.defaultBlockState());
		}
		// Ablakok a nyugati falon (kilátás a lávatengerre)
		for (int z = -26; z <= -6; z += 5) {
			for (int dy = 25; dy <= 30; dy++) {
				set(level, o.offset(-13, dy, z), Blocks.IRON_BARS.defaultBlockState());
				set(level, o.offset(-14, dy, z), Blocks.AIR.defaultBlockState());
			}
		}
		// Csillárok
		for (int z = -24; z <= -8; z += 8) {
			for (int dy = 30; dy <= 33; dy++) set(level, o.offset(0, dy, z), Compat.CHAIN);
			set(level, o.offset(0, 29, z), Blocks.SHROOMLIGHT.defaultBlockState());
		}
		// A trón az északi falnál
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -28; dz <= -25; dz++) {
				int dist = Math.max(Math.abs(dx), dz + 28);
				if (dist <= 3) set(level, o.offset(dx, 22, dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
			}
		}
		set(level, o.offset(0, 23, -27), stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.NORTH, false));
		set(level, o.offset(-1, 23, -27), Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
		set(level, o.offset(1, 23, -27), Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
		for (int dy = 23; dy <= 31; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				if (dy > 29 && Math.abs(dx) == 2) continue;
				set(level, o.offset(dx, dy, -28), dy == 28 && Math.abs(dx) == 1 ? Blocks.SEA_LANTERN.defaultBlockState()
						: dy == 31 ? gilded : Blocks.BLACKSTONE.defaultBlockState());
			}
		}
		set(level, o.offset(0, 32, -28), Blocks.CRYING_OBSIDIAN.defaultBlockState());

		// Az idéző oltár a terem közepén (még nem ég)
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				set(level, a.offset(dx, -1, dz), chiseled);
			}
		}
		set(level, a, Blocks.NETHERRACK.defaultBlockState());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				set(level, a.offset(dx, 0, dz), Blocks.GOLD_BLOCK.defaultBlockState());
			}
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			set(level, a.relative(dir, 2), Blocks.REDSTONE_TORCH.defaultBlockState());
		}
		HeroFeature.sign(level, a.south(4), 8, "sign.herobrine.arena.1", "sign.herobrine.arena.2");
	}

	/** A lávakürtők z-eltolásai a keleti falban. */
	static int[] vents() {
		return new int[]{-24, -16, -8};
	}

	private static void courtyard(ServerLevel level, BlockPos o, RandomSource random) {
		// Parázstartók az út mentén
		for (int z = 6; z <= 26; z += 10) {
			for (int sx = -1; sx <= 1; sx += 2) {
				BlockPos base = o.offset(sx * 5, 0, z);
				set(level, base, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
				set(level, base.above(), Blocks.SOUL_SOIL.defaultBlockState());
				set(level, base.above(2), Blocks.SOUL_FIRE.defaultBlockState());
			}
		}
		// Két szobor a kapu mögött: Herobrine őrzői, világító szemmel
		for (int sx = -1; sx <= 1; sx += 2) {
			BlockPos s = o.offset(sx * 8, 0, 26);
			for (int dy = 0; dy <= 2; dy++) set(level, s.above(dy), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
			for (int dy = 3; dy <= 6; dy++) set(level, s.above(dy), Blocks.BLACKSTONE.defaultBlockState());
			set(level, s.above(3).relative(Direction.WEST), Blocks.BLACKSTONE_WALL.defaultBlockState());
			set(level, s.above(3).relative(Direction.EAST), Blocks.BLACKSTONE_WALL.defaultBlockState());
			set(level, s.above(7), Blocks.SEA_LANTERN.defaultBlockState());
		}
		// Kis kápolnák spawnerekkel az udvar két oldalán
		for (int sx = -1; sx <= 1; sx += 2) {
			BlockPos c = o.offset(sx * 21, 0, 8);
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
					for (int dy = 0; dy <= 3; dy++) {
						BlockPos pos = c.offset(dx, dy, dz);
						if (dy == 3) set(level, pos, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
						else if (edge && !(dx == -sx * 2 && Math.abs(dz) <= 1 && dy <= 1)) set(level, pos, Blocks.NETHER_BRICK_FENCE.defaultBlockState());
						else if (!edge) set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
			}
			spawner(level, c, Compat.vanillaEntity("wither_skeleton"), random);
		}
		// Csontok és pókhálók szétszórva
		for (int i = 0; i < 40; i++) {
			int dx = random.nextInt(57) - 28;
			int dz = random.nextInt(57) - 28;
			if (Math.abs(dx) <= 3 || (Math.abs(dx) <= 15 && dz <= -1)) continue;
			BlockPos pos = o.offset(dx, 0, dz);
			if (!level.isEmptyBlock(pos)) continue;
			set(level, pos, random.nextBoolean() ? Blocks.BONE_BLOCK.defaultBlockState() : Blocks.COBWEB.defaultBlockState());
		}
		// Kincsesládák a tornyokban
		chest(level, o.offset(-32, 0, -33 + 4), Direction.SOUTH, random);
		chest(level, o.offset(32, 0, 30), Direction.NORTH, random);
		// Blaze spawnerek a tornyok tetején
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				spawner(level, o.offset(sx * 32, 27, sz * 32), Compat.vanillaEntity("blaze"), random);
			}
		}
		// Kultista spawner a 2. szinten
		spawner(level, o.offset(6, 11, -14), ModEntities.CULTIST, random);
	}

	private static void chest(ServerLevel level, BlockPos pos, Direction facing, RandomSource random) {
		set(level, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
		RandomizableContainer.setBlockEntityLootTable(level, random, pos, HeroFeature.loot("castle"));
	}

	private static void spawner(ServerLevel level, BlockPos pos, EntityType<?> type, RandomSource random) {
		set(level, pos, Blocks.SPAWNER.defaultBlockState());
		if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner && type != null) {
			spawner.setEntityId(type, random);
		}
	}

	/** Az őrség benépesítése az építés végén. */
	private static void populate(ServerLevel level, BlockPos o, RandomSource random) {
		guard(level, ModEntities.CULTIST, o.offset(-6, 0, 16), random);
		guard(level, ModEntities.CULTIST, o.offset(6, 0, 16), random);
		guard(level, ModEntities.CULTIST, o.offset(-10, 0, 4), random);
		guard(level, ModEntities.CULTIST, o.offset(10, 0, 4), random);
		guard(level, ModEntities.KNIGHT, o.offset(-3, 0, 1), random);
		guard(level, ModEntities.KNIGHT, o.offset(3, 0, 1), random);
		guard(level, Compat.vanillaEntity("wither_skeleton"), o.offset(-32, 0, -30), random);
		guard(level, Compat.vanillaEntity("wither_skeleton"), o.offset(32, 0, 30), random);
		guard(level, ModEntities.EXECUTIONER, o.offset(0, 11, -12), random);
		guard(level, Compat.vanillaEntity("wither_skeleton"), o.offset(-5, 11, -8), random);
		guard(level, Compat.vanillaEntity("wither_skeleton"), o.offset(5, 11, -20), random);
		guard(level, ModEntities.LOST_SOUL, o.offset(-6, 11, -25), random);
		guard(level, ModEntities.LOST_SOUL, o.offset(6, 11, -25), random);
		hu.kriwdi.herobrine.entity.mob.GateWarden.spawn(level, o.offset(0, 0, 22), random);
	}

	private static void guard(ServerLevel level, EntityType<?> type, BlockPos pos, RandomSource random) {
		if (type == null) return;
		var entity = Compat.createForStructure(type, level);
		if (!(entity instanceof Mob mob)) return;
		Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
		Compat.finalizeSpawn(mob, level, true);
		mob.setPersistenceRequired();
		level.addFreshEntity(mob);
	}

	// ---------------- Összeomlás ----------------

	/** A legyőzött Herobrine kastélya összeomlik; utána új kastélyt jelöl ki a térkép. */
	public static void collapse(ServerLevel level, HauntData data) {
		if (!data.hasArena || isBusy()) return;
		BlockPos o = origin(data);
		collapsing = true;
		RandomSource random = level.getRandom();
		forceChunks(level, o, 40);
		JOB.add(WAIT_CHUNKS);
		for (ServerPlayer player : level.getPlayers(p -> bounds(data).contains(p.position()))) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 45, 0));
			player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket(
					Component.translatable("castle.herobrine.collapse").withStyle(ChatFormatting.GOLD)));
		}
		// fentről lefelé, rétegenként; minden réteg pár tick
		for (int dy = 46; dy >= 0; dy--) {
			final int fdy = dy;
			for (int wait = 0; wait < 3; wait++) JOB.add(YIELD);
			JOB.add(() -> collapseLayer(level, o, fdy, random));
		}
		onJobDone = () -> {
			data.hasArena = false;
			data.arenaBuilt = false;
			data.setDirty();
			HerobrineMod.LOGGER.info("Herobrine's castle at {} has collapsed", o);
		};
	}

	private static void collapseLayer(ServerLevel level, BlockPos o, int dy, RandomSource random) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int falling = 0;
		for (int dx = -36; dx <= 36; dx++) {
			for (int dz = -36; dz <= 36; dz++) {
				pos.set(o.getX() + dx, o.getY() + dy, o.getZ() + dz);
				BlockState state = level.getBlockState(pos);
				if (state.isAir()) continue;
				if (!state.getFluidState().isEmpty()) {
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
					continue;
				}
				// alul romok maradnak
				float keep = dy <= 2 ? 0.55F : dy <= 6 ? 0.2F : 0.04F;
				float roll = random.nextFloat();
				if (roll < keep) continue;
				if (roll < keep + 0.025F && falling < 40 && state.isCollisionShapeFullBlock(level, pos)) {
					FallingBlockEntity.fall(level, pos.immutable(), state);
					falling++;
				} else {
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
				}
			}
		}
		if (dy % 3 == 0) {
			for (int i = 0; i < 4; i++) {
				double x = o.getX() + random.nextInt(60) - 30;
				double z = o.getZ() + random.nextInt(60) - 30;
				level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, o.getY() + dy, z, 1, 0, 0, 0, 0);
			}
			level.playSound(null, o.above(dy), Compat.EXPLODE, SoundSource.BLOCKS, 6.0F, 0.6F + random.nextFloat() * 0.3F);
			level.playSound(null, o.above(dy), ModSounds.RUMBLE, SoundSource.BLOCKS, 6.0F, 0.6F);
		}
	}

	// ---------------- Csapdák ----------------

	/**
	 * A kastély csapdái. A helyük a kastély alaprajzából számolódik, így mentés nélkül is mindig megvannak.
	 * Rejtett jelük: repedezett tégla a padlóban.
	 */
	public static final class Traps {
		enum Type { PIT, ARROWS, FLAME, SOUL, AMBUSH, BRIDGE }

		record Trap(Type type, BlockPos trigger, int size, BlockPos aux) {
		}

		private static final Map<Long, Long> COOLDOWN = new HashMap<>();
		private static final Map<Long, List<BlockPos>> OPEN_PITS = new HashMap<>();
		private static List<Trap> cache;
		private static BlockPos cacheOrigin;

		/** Az új (2.+ verziójú) kastélyok csapdái a helyükből vetett véletlen szerint mások: más típus, más helyen. */
		static List<Trap> traps(BlockPos o, boolean varied) {
			if (cache != null && o.equals(cacheOrigin)) return cache;
			if (varied) {
				cache = variedTraps(o);
				cacheOrigin = o;
				return cache;
			}
			List<Trap> list = new ArrayList<>();
			// Beszakadó padló a lávába vezető aknák fölött az úton
			list.add(new Trap(Type.PIT, o.offset(0, -1, 20), 1, null));
			list.add(new Trap(Type.PIT, o.offset(-1, -1, 9), 1, null));
			// Nyílzápor a falakból
			list.add(new Trap(Type.ARROWS, o.offset(1, -1, 14), 0, o.offset(0, 3, 14)));
			list.add(new Trap(Type.ARROWS, o.offset(-2, 10, -10), 0, o.offset(-2, 13, -10)));
			list.add(new Trap(Type.ARROWS, o.offset(3, 10, -18), 0, o.offset(3, 13, -18)));
			// Lángcsapdák
			list.add(new Trap(Type.FLAME, o.offset(2, -1, 25), 0, null));
			list.add(new Trap(Type.FLAME, o.offset(-3, 10, -14), 0, null));
			list.add(new Trap(Type.FLAME, o.offset(0, 10, -6), 0, null));
			// Lélek-csapda
			list.add(new Trap(Type.SOUL, o.offset(-1, -1, 4), 0, null));
			list.add(new Trap(Type.SOUL, o.offset(4, 10, -21), 0, null));
			// Rajtaütés a donjon csarnokában
			list.add(new Trap(Type.AMBUSH, o.offset(0, -1, -16), 2, o.offset(0, 0, -3)));
			// Beszakadó hídszakasz
			list.add(new Trap(Type.BRIDGE, o.offset(0, -1, 41), 2, null));
			cache = list;
			cacheOrigin = o;
			return list;
		}

		private static List<Trap> variedTraps(BlockPos o) {
			RandomSource r = RandomSource.create(o.asLong() * 341873128712L + 132897987541L);
			List<Trap> list = new ArrayList<>();
			// Udvari út (y = -1): bármilyen csapda lehet, a gödör aknát váj a sziget kőzetébe.
			int[] groundZ = {4, 9, 14, 20, 25, 30};
			boolean pit = false;
			for (int z : groundZ) {
				if (r.nextFloat() > 0.75F) continue;
				int dx = r.nextInt(3) - 1;
				BlockPos trigger = o.offset(dx, -1, z);
				Type type = switch (r.nextInt(5)) {
					case 0, 1 -> Type.PIT;
					case 2 -> Type.ARROWS;
					case 3 -> Type.FLAME;
					default -> Type.SOUL;
				};
				if (type == Type.PIT) pit = true;
				list.add(new Trap(type, trigger, type == Type.PIT ? 1 : 0, type == Type.ARROWS ? o.offset(0, 3, z) : null));
			}
			if (!pit) list.add(new Trap(Type.PIT, o.offset(0, -1, 20), 1, null));
			// A donjon felső szintje (y = 10): gödör nem lehet (alatta terem van).
			int[][] upper = {{-2, -10}, {3, -18}, {-3, -14}, {0, -6}, {4, -21}, {-4, -19}};
			for (int[] c : upper) {
				if (r.nextFloat() > 0.65F) continue;
				BlockPos trigger = o.offset(c[0], 10, c[1]);
				Type type = switch (r.nextInt(3)) {
					case 0 -> Type.ARROWS;
					case 1 -> Type.FLAME;
					default -> Type.SOUL;
				};
				list.add(new Trap(type, trigger, 0, type == Type.ARROWS ? trigger.above(3) : null));
			}
			// Rajtaütés és beszakadó híd: kastélyonként 70% eséllyel.
			if (r.nextFloat() < 0.7F) list.add(new Trap(Type.AMBUSH, o.offset(0, -1, -16), 2, o.offset(0, 0, -3)));
			if (r.nextFloat() < 0.7F) list.add(new Trap(Type.BRIDGE, o.offset(0, -1, 37 + r.nextInt(8)), 2, null));
			return list;
		}

		/** A csapdák jelölése és az aknák kiépítése (építéskor). */
		static void build(ServerLevel level, BlockPos o) {
			cache = null;
			BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
			BlockState crackedNether = Blocks.CRACKED_NETHER_BRICKS.defaultBlockState();
			for (Trap trap : traps(o, true)) {
				switch (trap.type) {
					case PIT -> {
						for (int dx = -trap.size; dx <= trap.size; dx++) {
							for (int dz = -trap.size; dz <= trap.size; dz++) {
								BlockPos tile = trap.trigger.offset(dx, 0, dz);
								level.setBlock(tile, crackedNether, FLAGS);
								for (int d = 1; d <= 6; d++) {
									level.setBlock(tile.below(d), d >= 5 ? Blocks.LAVA.defaultBlockState() : Blocks.AIR.defaultBlockState(), FLAGS);
								}
							}
						}
					}
					case ARROWS, FLAME, SOUL -> level.setBlock(trap.trigger, trap.trigger.getY() < o.getY() ? crackedNether : cracked, FLAGS);
					case AMBUSH, BRIDGE -> {
					}
				}
			}
		}

		static void tick(MinecraftServer server) {
			HauntData data = HauntData.get(server);
			if (!data.hasArena || !data.arenaBuilt || data.castleVersion < HauntData.MIN_CASTLE_VERSION) return;
			ServerLevel level = server.getLevel(Level.NETHER);
			if (level == null) return;
			BlockPos o = origin(data);
			AABB box = bounds(data);
			long now = server.getTickCount();
			restorePits(level, now);
			for (ServerPlayer player : level.players()) {
				if (player.isSpectator() || player.isCreative() || !box.contains(player.position())) continue;
				BlockPos under = BlockPos.containing(player.getX(), player.getY() - 0.3, player.getZ());
				for (Trap trap : traps(o, data.castleVersion >= 2)) {
					if (Math.abs(under.getX() - trap.trigger.getX()) > trap.size
							|| Math.abs(under.getZ() - trap.trigger.getZ()) > trap.size
							|| under.getY() != trap.trigger.getY()) continue;
					long key = trap.trigger.asLong();
					long cooldown = trap.type == Type.AMBUSH ? 20L * 60 * 8 : 20L * 25;
					if (now - COOLDOWN.getOrDefault(key, -1_000_000L) < cooldown) continue;
					COOLDOWN.put(key, now);
					fire(level, player, trap, now);
				}
			}
		}

		private static void fire(ServerLevel level, ServerPlayer player, Trap trap, long now) {
			RandomSource random = level.getRandom();
			switch (trap.type) {
				case PIT, BRIDGE -> {
					level.playSound(null, trap.trigger, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1.5F, 0.6F);
					level.sendParticles(ParticleTypes.SMOKE, trap.trigger.getX() + 0.5, trap.trigger.getY() + 1.1, trap.trigger.getZ() + 0.5,
							25, trap.size + 0.5, 0.05, trap.size + 0.5, 0.01);
					hu.kriwdi.herobrine.haunt.Scheduler.later(12, () -> {
						List<BlockPos> removed = new ArrayList<>();
						for (int dx = -trap.size; dx <= trap.size; dx++) {
							for (int dz = -trap.size; dz <= trap.size; dz++) {
								BlockPos tile = trap.trigger.offset(dx, 0, dz);
								BlockState state = level.getBlockState(tile);
								if (state.isAir()) continue;
								FallingBlockEntity.fall(level, tile, state);
								removed.add(tile.immutable());
							}
						}
						OPEN_PITS.put(now + 20L * 30, removed);
						level.playSound(null, trap.trigger, ModSounds.RUMBLE, SoundSource.BLOCKS, 1.2F, 0.8F);
					});
				}
				case ARROWS -> {
					Vec3 target = player.getEyePosition();
					for (int i = 0; i < 7; i++) {
						Vec3 from = Vec3.atCenterOf(trap.aux).add(random.nextGaussian() * 2, random.nextGaussian() * 0.5, random.nextGaussian() * 2);
						Vec3 dir = target.subtract(from).normalize();
						Compat.shootArrow(level, from, dir.add(0, 0.05, 0), 1.8F, 6.0F, 3.0);
					}
					level.playSound(null, trap.aux, SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.5F, 0.7F);
					level.playSound(null, trap.aux, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0F, 0.6F);
				}
				case FLAME -> {
					level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.5, player.getZ(), 120, 1.2, 1.0, 1.2, 0.08);
					level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 0.2, player.getZ(), 15, 1, 0.2, 1, 0.1);
					level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F);
					player.igniteForSeconds(6);
					Compat.hurt(player, level.damageSources().inFire(), 4.0F);
				}
				case SOUL -> {
					player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
					player.addEffect(new MobEffectInstance(Compat.SLOWNESS, 100, 1));
					level.sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 1, player.getZ(), 40, 2, 1, 2, 0.05);
					level.playSound(null, player.blockPosition(), ModSounds.WHISPER, SoundSource.HOSTILE, 1.5F, 0.6F);
					for (int i = 0; i < 3; i++) {
						BlockPos pos = WorldUtil.findStandPos(level, player, 3, 6, false, false);
						if (pos != null) guard(level, ModEntities.SHADE, pos, random);
					}
				}
				case AMBUSH -> {
					// A bejárat bezárul, a csarnokba őrök özönlenek.
					for (int dx = -2; dx <= 2; dx++) {
						for (int dy = 0; dy <= 4; dy++) {
							level.setBlock(trap.aux.offset(dx, dy, 0), Blocks.IRON_BARS.defaultBlockState(), Block.UPDATE_ALL);
						}
					}
					level.playSound(null, trap.aux, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 2.0F, 0.5F);
					level.playSound(null, player.blockPosition(), ModSounds.STINGER, SoundSource.HOSTILE, 1.0F, 0.9F);
					BlockPos hall = trap.trigger.above();
					guard(level, ModEntities.KNIGHT, hall.offset(-6, 0, -6), random);
					guard(level, ModEntities.KNIGHT, hall.offset(6, 0, 6), random);
					guard(level, ModEntities.CULTIST, hall.offset(6, 0, -6), random);
					guard(level, ModEntities.CULTIST, hall.offset(-6, 0, 6), random);
					guard(level, ModEntities.CRAWLER, hall.offset(0, 0, -9), random);
					for (int i = 0; i < 4; i++) {
						level.sendParticles(ParticleTypes.LARGE_SMOKE, hall.getX() + (i < 2 ? -6 : 6), hall.getY() + 1, hall.getZ() + (i % 2 == 0 ? -6 : 6), 20, 0.4, 0.8, 0.4, 0.02);
					}
					hu.kriwdi.herobrine.haunt.Scheduler.later(20 * 45, () -> {
						for (int dx = -2; dx <= 2; dx++) {
							for (int dy = 0; dy <= 4; dy++) {
								level.setBlock(trap.aux.offset(dx, dy, 0), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
							}
						}
						level.playSound(null, trap.aux, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 2.0F, 0.8F);
					});
				}
			}
		}

		/** A beszakadt padló 30 másodperc múlva visszaáll (ha nem áll ott senki). */
		private static void restorePits(ServerLevel level, long now) {
			OPEN_PITS.entrySet().removeIf(entry -> {
				if (entry.getKey() > now) return false;
				for (BlockPos tile : entry.getValue()) {
					if (!level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(tile.above())).isEmpty()) {
						return false;
					}
				}
				BlockState state = Blocks.CRACKED_NETHER_BRICKS.defaultBlockState();
				for (BlockPos tile : entry.getValue()) {
					level.setBlock(tile, state, Block.UPDATE_ALL);
				}
				return true;
			});
		}

		public static void reset() {
			COOLDOWN.clear();
			OPEN_PITS.clear();
			cache = null;
		}

		private Traps() {
		}
	}

	@SuppressWarnings("unused")
	private static double angle(double x, double z) {
		return Mth.atan2(z, x);
	}

	public static void reset() {
		JOB.clear();
		FORCED.clear();
		jobLevel = null;
		onJobDone = null;
		collapsing = false;
		Traps.reset();
	}

	/** A parancsból: azonnali építés a megadott helyen. */
	public static void buildHere(ServerLevel level, HauntData data, BlockPos pos) {
		data.arenaX = pos.getX();
		data.arenaZ = pos.getZ();
		data.arenaY = FLOOR_Y;
		data.hasArena = true;
		startBuild(level, data, false);
	}

	private Arena() {
	}
}
