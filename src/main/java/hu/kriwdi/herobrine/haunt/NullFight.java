package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.NullBossEntity;
import hu.kriwdi.herobrine.world.Build;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A Null elleni harc: a fordított oltár fölött, magasan az ürességben lebegő aréna épül (központi korong
 * fedezék-oszlopokkal, hat kisebb sziget hidakkal). A harc közben az aréna szétesik: a 2. fázisban a hidak és a
 * szigetek, a 3.-ban a korong széle. Aki leesik, azt a semmi visszaköpi (sebződve). Ha Null elesik, eltűnik
 * az Endből egy újabb idézésig.
 */
public final class NullFight {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(NullFight::reset);
	}

	public static final int ARENA_Y = 150;
	public static final int DISC = 20;
	private static final int SATELLITE_DIST = 34;
	public static final int UPPER_Y = 8, TOP_Y = 15, LOWER_Y = -9;

	private static BlockPos altar;
	private static BlockPos center;
	private static ServerLevel arenaLevel;
	private static final Set<BlockPos> ARENA = new HashSet<>();
	private static final Set<UUID> PARTICIPANTS = new HashSet<>();
	private static int emptySeconds;

	public static boolean active() {
		return center != null;
	}

	public static BlockPos center() {
		return center;
	}

	public static Set<UUID> participants() {
		return PARTICIPANTS;
	}

	/** A fordított oltárról indítva. */
	public static void start(ServerLevel level, BlockPos altarPos) {
		if (active()) return;
		altar = altarPos.immutable();
		center = new BlockPos(altarPos.getX(), ARENA_Y, altarPos.getZ());
		arenaLevel = level;
		PARTICIPANTS.clear();
		emptySeconds = 0;
		HauntData data = HauntData.get(level.getServer());
		data.nullBanished = false;
		data.setDirty();
		building = hu.kriwdi.herobrine.world.BuildQueue.begin(level);
		build(level, center, level.getRandom());
		hu.kriwdi.herobrine.world.BuildQueue.Job job = building;
		building = null;
		List<ServerPlayer> waiting = level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(altar).inflate(48.0),
				p -> p.isAlive() && !p.isSpectator());
		for (ServerPlayer player : waiting) WorldUtil.playTo(player, ModSounds.STATIC, 0.8F, 0.4F);
		job.submit(() -> summon(level));
	}

	/** Az aréna kész: a játékosok és Null átkerülnek. */
	private static void summon(ServerLevel level) {
		if (center == null || arenaLevel != level) return;
		List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(altar).inflate(48.0),
				p -> p.isAlive() && !p.isSpectator());
		int i = 0;
		for (ServerPlayer player : players) {
			double angle = i++ * Math.PI * 2 / Math.max(1, players.size());
			player.teleportTo(center.getX() + 0.5 + Math.cos(angle) * 6, center.getY() + 1, center.getZ() + 0.5 + Math.sin(angle) * 6);
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 4, 0, false, false));
			PARTICIPANTS.add(player.getUUID());
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("null").withStyle(ChatFormatting.DARK_PURPLE)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("null.herobrine.summoned").withStyle(ChatFormatting.GRAY)));
			WorldUtil.playTo(player, ModSounds.STATIC, 1.0F, 0.5F);
		}
		NullBossEntity boss = Compat.create(ModEntities.NULL_BOSS, level);
		if (boss == null) {
			end(level, false);
			return;
		}
		Compat.snap(boss, center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5, 0F, 0F);
		boss.setup(level, center, PARTICIPANTS.size());
		level.addFreshEntity(boss);
	}

	// ---------------- Az aréna ----------------

	private static BlockState checker(int x, int z) {
		return ((x + z) & 1) == 0 ? Build.id("magenta_concrete") : Build.id("black_concrete");
	}

	private static void build(ServerLevel level, BlockPos c, RandomSource random) {
		ARENA.clear();
		// A fő korong: sötét, repedezett, néhol "hiányzó textúra" foltokkal; alatta lelógó obszidián
		for (int dx = -DISC; dx <= DISC; dx++) {
			for (int dz = -DISC; dz <= DISC; dz++) {
				if (!Build.inCircle(dx, dz, DISC)) continue;
				double dist = Math.sqrt(dx * dx + dz * dz);
				boolean patch = Math.floorMod((dx / 4) * 31 + (dz / 4) * 17 + (int) (c.asLong() & 7), 13) == 0;
				BlockState state = dist > DISC - 1.5 || patch ? checker(dx, dz)
						: Build.mix(random, Build.id("black_concrete"), 6, Build.s(Blocks.OBSIDIAN), 2, Build.s(Blocks.END_STONE_BRICKS), 1,
						Build.s(Blocks.CRYING_OBSIDIAN), 0.4F);
				place(level, c.offset(dx, 0, dz), state);
				if (dist < DISC - 2 && random.nextFloat() < 0.25F) {
					int len = 1 + random.nextInt(dist < DISC / 2.0 ? 5 : 3);
					for (int k = 1; k <= len; k++) place(level, c.offset(dx, -k, dz), Build.s(Blocks.OBSIDIAN));
				}
			}
		}
		// Fedezék-oszlopok két gyűrűben
		for (int i = 0; i < 8; i++) {
			double angle = Math.PI / 8 + i * Math.PI / 4;
			BlockPos pillar = c.offset((int) Math.round(Math.cos(angle) * 13), 1, (int) Math.round(Math.sin(angle) * 13));
			int h = 4 + random.nextInt(4);
			for (int k = 0; k < h; k++) place(level, pillar.above(k), k == h - 1 ? Build.s(Blocks.CRYING_OBSIDIAN) : k % 3 == 1 ? checker(i, k) : Build.s(Blocks.OBSIDIAN));
		}
		for (int i = 0; i < 4; i++) {
			double angle = Math.PI / 4 + i * Math.PI / 2;
			BlockPos pillar = c.offset((int) Math.round(Math.cos(angle) * 6), 1, (int) Math.round(Math.sin(angle) * 6));
			for (int k = 0; k < 3; k++) place(level, pillar.above(k), k == 2 ? Build.s(Blocks.CRYING_OBSIDIAN) : Build.s(Blocks.OBSIDIAN));
		}
		// Felső szint: négy lebegő terasz, lépcsőkkel a korongról
		for (int i = 0; i < 4; i++) {
			double angle = i * Math.PI / 2;
			BlockPos t = c.offset((int) Math.round(Math.cos(angle) * 15), UPPER_Y, (int) Math.round(Math.sin(angle) * 15));
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					place(level, t.offset(dx, 0, dz), Math.abs(dx) == 3 || Math.abs(dz) == 3 ? checker(dx, dz) : Build.s(Blocks.PURPUR_BLOCK));
				}
			}
			place(level, t.above(), Build.s(Blocks.END_ROD));
			// Lépcső: a korongtól felfelé
			double side = angle + Math.PI / 2;
			for (int k = 0; k < UPPER_Y; k++) {
				double r = 15 - (UPPER_Y - k) * 1.0;
				int x = (int) Math.round(Math.cos(angle) * r + Math.cos(side) * 4), z = (int) Math.round(Math.sin(angle) * r + Math.sin(side) * 4);
				place(level, c.offset(x, k, z), Build.s(Blocks.OBSIDIAN));
			}
		}
		// Legfelső szint: három kis lebegő sziget
		for (int i = 0; i < 3; i++) {
			double angle = Math.PI / 6 + i * 2 * Math.PI / 3;
			BlockPos t = c.offset((int) Math.round(Math.cos(angle) * 7), TOP_Y, (int) Math.round(Math.sin(angle) * 7));
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					if (Build.inCircle(dx, dz, 2.4)) place(level, t.offset(dx, 0, dz), Build.s(Blocks.CRYING_OBSIDIAN));
				}
			}
			place(level, t.above(), Build.s(Blocks.END_ROD));
		}
		// Alsó, töredezett gyűrű: aki lecsúszik a peremről, talán megkapaszkodik
		for (int dx = -DISC - 8; dx <= DISC + 8; dx++) {
			for (int dz = -DISC - 8; dz <= DISC + 8; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist < DISC + 3 || dist > DISC + 7) continue;
				if (Math.floorMod(Math.round(Math.atan2(dz, dx) * 12), 5) == 0) continue;
				place(level, c.offset(dx, LOWER_Y, dz), random.nextInt(5) == 0 ? checker(dx, dz) : Build.s(Blocks.OBSIDIAN));
			}
		}
		// Nyolc szatellit-sziget hidakkal
		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4;
			BlockPos sat = c.offset((int) Math.round(Math.cos(angle) * SATELLITE_DIST), 0, (int) Math.round(Math.sin(angle) * SATELLITE_DIST));
			for (int dx = -4; dx <= 4; dx++) {
				for (int dz = -4; dz <= 4; dz++) {
					if (Build.inCircle(dx, dz, 4)) place(level, sat.offset(dx, 0, dz), Build.mix(random, Build.s(Blocks.PURPUR_BLOCK), 3, Build.id("black_concrete"), 2));
				}
			}
			place(level, sat.above(), Build.s(Blocks.END_ROD));
			for (int k = DISC; k <= SATELLITE_DIST - 4; k++) {
				place(level, c.offset((int) Math.round(Math.cos(angle) * k), 0, (int) Math.round(Math.sin(angle) * k)), Build.s(Blocks.PURPUR_SLAB));
			}
		}
	}

	/** Hibázó valóság: néhány blokk egy pillanatra másra cserélődik, aztán visszaáll. */
	private static void flicker(ServerLevel level, RandomSource random, int count) {
		if (ARENA.isEmpty()) return;
		List<BlockPos> all = new ArrayList<>(ARENA);
		BlockState[] glitch = {Build.id("magenta_concrete"), Build.id("black_concrete"), Build.s(Blocks.CRYING_OBSIDIAN), Build.s(Blocks.END_STONE),
				Build.s(Blocks.PURPUR_BLOCK), Build.s(Blocks.OBSIDIAN), Build.id("white_concrete")};
		for (int i = 0; i < count; i++) {
			BlockPos pos = all.get(random.nextInt(all.size()));
			BlockState original = level.getBlockState(pos);
			if (original.isAir() || !original.isCollisionShapeFullBlock(level, pos)) continue;
			BlockState swap = glitch[random.nextInt(glitch.length)];
			level.setBlock(pos, swap, 3);
			Scheduler.later(6 + random.nextInt(20), () -> {
				if (active() && level.getBlockState(pos) == swap) level.setBlock(pos, original, 3);
			});
		}
	}

	/** Az aréna építése közben ide gyűlnek a blokkok (BuildQueue), és több tick alatt kerülnek a helyükre. */
	private static hu.kriwdi.herobrine.world.BuildQueue.Job building;

	private static void place(ServerLevel level, BlockPos pos, BlockState state) {
		if (building != null) building.set(pos, state);
		else level.setBlock(pos, state, 3);
		ARENA.add(pos.immutable());
	}

	/** Egy gyűrű szétesése: előbb magenta figyelmeztetés, aztán eltűnik. */
	public static void crumble(ServerLevel level, double minDist, double maxDist, int warnTicks) {
		if (center == null) return;
		List<BlockPos> doomed = new ArrayList<>();
		for (BlockPos pos : ARENA) {
			double dx = pos.getX() - center.getX(), dz = pos.getZ() - center.getZ();
			double dist = Math.sqrt(dx * dx + dz * dz);
			if (dist >= minDist && dist <= maxDist && !level.getBlockState(pos).isAir()) doomed.add(pos);
		}
		BlockState warn = Build.id("magenta_concrete");
		for (BlockPos pos : doomed) level.setBlock(pos, warn, 3);
		Scheduler.later(warnTicks, () -> {
			for (BlockPos pos : doomed) {
				if (level.getBlockState(pos).isAir()) continue;
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
				if (level.getRandom().nextInt(4) == 0) {
					level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.02);
				}
			}
			ARENA.removeAll(doomed);
		});
	}

	/** "Törlés": a talaj eltűnik egy időre (figyelmeztetés után), majd visszaáll. */
	public static void delete(ServerLevel level, BlockPos around, int radius, int warnTicks, int holeTicks) {
		Map<BlockPos, BlockState> original = new HashMap<>();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				BlockPos pos = around.offset(dx, 0, dz);
				if (!ARENA.contains(pos) || level.getBlockState(pos).isAir()) continue;
				original.put(pos, level.getBlockState(pos));
				level.setBlock(pos, ((dx + dz) & 1) == 0 ? Build.id("magenta_concrete") : Build.id("black_concrete"), 3);
			}
		}
		Scheduler.later(warnTicks, () -> {
			original.keySet().forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3));
			Scheduler.later(holeTicks, () -> original.forEach((pos, state) -> {
				if (active() && ARENA.contains(pos) && level.getBlockState(pos).isAir()) level.setBlock(pos, state, 3);
			}));
		});
	}

	// ---------------- Menet közben ----------------

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		if (!active() || arenaLevel == null) return;
		ServerLevel level = arenaLevel;
		int present = 0;
		for (UUID id : PARTICIPANTS) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null || !player.isAlive() || player.level() != level) continue;
			double dx = player.getX() - center.getX() - 0.5, dz = player.getZ() - center.getZ() - 0.5;
			if (dx * dx + dz * dz > 64 * 64) continue;
			present++;
			// Leesett: a semmi visszaköpi
			if (player.getY() < center.getY() - 22) {
				player.teleportTo(center.getX() + 0.5, center.getY() + 2, center.getZ() + 0.5);
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
				Compat.hurt(player, level.damageSources().magic(), 6F);
				Compat.actionBar(player, Component.translatable("null.herobrine.spat_out").withStyle(ChatFormatting.DARK_PURPLE));
			}
		}
		// Csatlakozhat, aki a harc közben odaér
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(center).inflate(SATELLITE_DIST + 6, 24, SATELLITE_DIST + 6),
				p -> p.isAlive() && !p.isSpectator())) {
			PARTICIPANTS.add(player.getUUID());
		}
		NullBossEntity bossNow = NullBossEntity.active();
		int stageNow = bossNow == null ? 1 : bossNow.stage();
		flicker(level, level.getRandom(), 8 + stageNow * 8);
		for (UUID id : PARTICIPANTS) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null || player.level() != level || level.getRandom().nextInt(5 - stageNow) != 0) continue;
			// A hangok elcsúsznak: dadogó recsegés, rossz hangmagasságon
			float base = 0.5F + level.getRandom().nextFloat();
			for (int k = 0; k < 3; k++) {
				int n = k;
				Scheduler.later(n * 2, () -> WorldUtil.playTo(player, ModSounds.STATIC, 0.5F, base + n * 0.15F));
			}
		}
		emptySeconds = present == 0 ? emptySeconds + 1 : 0;
		if (emptySeconds >= 20) {
			NullBossEntity boss = NullBossEntity.active();
			if (boss != null) boss.retreat();
			end(level, false);
		}
	}

	/** A harc vége: az aréna eltűnik, a résztvevők visszakerülnek az oltárhoz. */
	public static void end(ServerLevel level, boolean won) {
		if (!active()) return;
		HauntData data = HauntData.get(level.getServer());
		BlockPos back = altar.above();
		for (UUID id : PARTICIPANTS) {
			ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
			if (player == null || !player.isAlive() || player.level() != level) continue;
			if (won) {
				player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("null.herobrine.defeated").withStyle(ChatFormatting.LIGHT_PURPLE)));
				player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("null.herobrine.defeated_sub").withStyle(ChatFormatting.GRAY)));
				Achievements.award(player, "null_and_void");
				give(player, new ItemStack(ModItems.NULL_SHARD, 8 + level.getRandom().nextInt(6)));
				give(player, new ItemStack(Items.EXPERIENCE_BOTTLE, 16));
				give(player, new ItemStack(ModItems.NULL_DAGGER));
				give(player, new ItemStack(ModItems.NULLITE_UPGRADE_SMITHING_TEMPLATE));
				give(player, new ItemStack(hu.kriwdi.herobrine.darkness.DarkBlocks.DARKNESS_KEY));
			}
			ServerPlayer target = player;
			Scheduler.later(60, () -> {
				if (!target.isAlive() || target.level() != level) return;
				target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 6, 0, false, false));
				target.teleportTo(back.getX() + 0.5, back.getY() + 1, back.getZ() + 0.5);
			});
		}
		if (won) {
			data.nullBanished = true;
			NullMeter.calmAll(level.getServer());
			data.nullKills++;
		} else {
			data.nullBanished = false;
		}
		data.setDirty();
		// Az aréna rétegesen szétesik
		List<BlockPos> blocks = new ArrayList<>(ARENA);
		Scheduler.later(80, () -> {
			for (BlockPos pos : blocks) {
				if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			}
		});
		ARENA.clear();
		PARTICIPANTS.clear();
		center = null;
		altar = null;
		arenaLevel = null;
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) Compat.drop(player, stack);
	}

	public static void reset() {
		ARENA.clear();
		PARTICIPANTS.clear();
		center = null;
		altar = null;
		arenaLevel = null;
		emptySeconds = 0;
	}

	private NullFight() {
	}
}
