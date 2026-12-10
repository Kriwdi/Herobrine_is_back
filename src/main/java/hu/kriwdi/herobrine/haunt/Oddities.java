package hu.kriwdi.herobrine.haunt;

import net.minecraft.world.entity.EntityTypes;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Herobrine legendás furcsaságai. A világot csak természetes blokkokon módosítja,
 * a védett zónákon (ágyak, ládák stb. körül) kívül. Minden változás végleges.
 */
public final class Oddities {

	public enum Type {
		WHISPER, DRONE, CHIME, FOOTSTEPS, BREATH,
		MINING, KNOCK, DOOR, LIGHTNING, LEAVES, TUNNEL, PYRAMID, SIGN, BOOK,
		DARKNESS, STATIC, HEARTBEAT, RUMBLE, POSSESS, ANIMALS,
		SHADES, BLACKOUT, TORCH_RING, SIEGE, CLONES;

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** Mennyire nagy esemény (a feszültség-görbéhez). */
		public Tension.Weight weight() {
			return switch (this) {
				case WHISPER, DRONE, CHIME, FOOTSTEPS, BREATH, RUMBLE, STATIC, MINING, KNOCK -> Tension.Weight.SMALL;
				case SHADES, BLACKOUT, TORCH_RING, SIEGE, CLONES -> Tension.Weight.BIG;
				default -> Tension.Weight.MEDIUM;
			};
		}
	}

	private static final int RED = 0x8B0000;

	public static boolean trigger(ServerLevel level, ServerPlayer player, Phase phase, RandomSource random) {
		List<Type> pool = new ArrayList<>();
		boolean world = HerobrineConfig.get().worldChanges;

		// 1. fázis: csak finom, hallható jelek.
		add(pool, Type.WHISPER, 3);
		add(pool, Type.DRONE, 2);
		add(pool, Type.CHIME, 1);
		add(pool, Type.FOOTSTEPS, 2);
		add(pool, Type.RUMBLE, 1);

		if (phase.atLeast(Phase.MISCHIEF)) {
			add(pool, Type.BREATH, 2);
			add(pool, Type.MINING, 2);
			add(pool, Type.KNOCK, 1);
			add(pool, Type.DOOR, 2);
			add(pool, Type.LIGHTNING, 1);
			add(pool, Type.BOOK, 2);
			add(pool, Type.STATIC, 1);
			if (HerobrineConfig.get().corruption) {
				add(pool, Type.ANIMALS, 2);
				add(pool, Type.POSSESS, phase.atLeast(Phase.HOSTILE) ? 3 : 1);
			}
			if (world) {
				add(pool, Type.LEAVES, 3);
				add(pool, Type.TUNNEL, 2);
				add(pool, Type.PYRAMID, 2);
				add(pool, Type.SIGN, 2);
			}
		}
		if (phase.atLeast(Phase.HOSTILE)) {
			add(pool, Type.DARKNESS, 2);
			add(pool, Type.HEARTBEAT, 2);
			add(pool, Type.SHADES, 2);
			add(pool, Type.BLACKOUT, 1);
		}
		if (phase.atLeast(Phase.HUNT)) {
			add(pool, Type.SHADES, 2);
			add(pool, Type.BLACKOUT, 2);
			add(pool, Type.CLONES, 3);
			add(pool, Type.SIEGE, 2);
			if (world) add(pool, Type.TORCH_RING, 2);
		}

		// Hangulat: a sértett Herobrine hangosabb, a kíváncsi közelebb jön.
		PlayerHaunt moodHaunt = HauntData.get(level.getServer()).player(player.getUUID());
		switch (Moods.of(moodHaunt)) {
			case CURIOUS -> {
				add(pool, Type.FOOTSTEPS, 2);
				if (phase.atLeast(Phase.MISCHIEF)) add(pool, Type.BREATH, 2);
			}
			case OFFENDED -> {
				if (phase.atLeast(Phase.MISCHIEF)) {
					add(pool, Type.DOOR, 2);
					add(pool, Type.LIGHTNING, 1);
				}
			}
			default -> {
			}
		}

		// A feszültség-görbe: csend az események után, nincs ismétlés, nagy esemény csak nyugodtabb időben.
		if (!Tension.ready(player)) return false;
		// Az újabb, interaktív jelenségek (utánzás, hallucináció, véres eső...)
		if (random.nextFloat() < 0.4F && Phenomena.trigger(level, player, phase, random)) {
			return true;
		}
		pool.removeIf(type -> !Tension.allows(player, "o:" + type.id(), type.weight()));
		// Több próbálkozás, mert nem minden jelenség lehetséges mindenhol.
		for (int i = 0; i < 4 && !pool.isEmpty(); i++) {
			Type type = pool.get(random.nextInt(pool.size()));
			if (run(level, player, type, random)) {
				Tension.record(player, "o:" + type.id(), type.weight(), phase);
				return true;
			}
			pool.removeIf(t -> t == type);
		}
		return false;
	}

	private static void add(List<Type> pool, Type type, int weight) {
		for (int i = 0; i < weight; i++) {
			pool.add(type);
		}
	}

	public static boolean run(ServerLevel level, ServerPlayer player, Type type, RandomSource random) {
		return switch (type) {
			case WHISPER -> sound(player, ModSounds.WHISPER, 0.5F, random);
			case DRONE -> sound(player, ModSounds.DRONE, 0.6F, random);
			case CHIME -> sound(player, ModSounds.CHIME, 0.5F, random);
			case BREATH -> {
				WorldUtil.playBehind(player, ModSounds.BREATH, 1.5, 0.7F, 0.9F + random.nextFloat() * 0.2F);
				yield true;
			}
			case HEARTBEAT -> sound(player, ModSounds.HEARTBEAT, 0.9F, random);
			case STATIC -> sound(player, ModSounds.STATIC, 0.5F, random);
			case RUMBLE -> sound(player, ModSounds.RUMBLE, 0.7F, random);
			case FOOTSTEPS -> footsteps(level, player, random);
			case MINING -> mining(level, player, random);
			case KNOCK -> knock(level, player, random);
			case DOOR -> door(level, player);
			case LIGHTNING -> lightning(level, player, random);
			case LEAVES -> leaves(level, player, random);
			case TUNNEL -> tunnel(level, player, random);
			case PYRAMID -> pyramid(level, player, random);
			case SIGN -> sign(level, player, random);
			case BOOK -> book(level, player, random);
			case DARKNESS -> darkness(level, player);
			case POSSESS -> Corruption.possessNear(level, player, phaseOf(level, player), false);
			case ANIMALS -> Corruption.corruptAnimals(level, player, phaseOf(level, player));
			case SHADES -> shades(level, player, random);
			case BLACKOUT -> blackout(player);
			case TORCH_RING -> torchRing(level, player);
			case SIEGE -> siege(level, player, random);
			case CLONES -> clones(level, player, random);
		};
	}

	private static Phase phaseOf(ServerLevel level, ServerPlayer player) {
		Phase phase = HauntData.get(level.getServer()).player(player.getUUID()).phase();
		return phase == Phase.NONE ? Phase.WATCHING : phase;
	}

	private static boolean sound(ServerPlayer player, SoundEvent sound, float volume, RandomSource random) {
		// Kicsit oldalról és távolabbról szóljon.
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = 4 + random.nextDouble() * 6;
		WorldUtil.playTo(player, sound, player.getX() + Math.cos(angle) * dist, player.getEyeY(),
				player.getZ() + Math.sin(angle) * dist, volume, 0.85F + random.nextFloat() * 0.3F);
		return true;
	}

	// ---------------- Hangok egymás után ----------------

	private static boolean footsteps(ServerLevel level, ServerPlayer player, RandomSource random) {
		int steps = 5 + random.nextInt(5);
		for (int i = 0; i < steps; i++) {
			final int step = i;
			Scheduler.later(8 + i * 9, () -> {
				if (player.isRemoved()) return;
				double dist = 9.0 - step * 0.7;
				Vec3 look = player.getLookAngle();
				double x = player.getX() - look.x * dist;
				double z = player.getZ() - look.z * dist;
				BlockPos below = BlockPos.containing(x, player.getY() - 0.5, z);
				BlockState ground = level.getBlockState(below);
				SoundEvent sound = ground.isAir() ? SoundEvents.STONE_STEP : ground.getSoundType().getStepSound();
				WorldUtil.playTo(player, sound, x, player.getY(), z, 0.35F, 0.9F);
			});
		}
		return true;
	}

	private static boolean mining(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos wall = findSolidNear(level, player.blockPosition(), 5, random);
		if (wall == null) {
			return false;
		}
		int hits = 6 + random.nextInt(6);
		for (int i = 0; i < hits; i++) {
			Scheduler.later(5 + i * 6, () -> WorldUtil.playTo(player, SoundEvents.STONE_HIT,
					wall.getX() + 0.5, wall.getY() + 0.5, wall.getZ() + 0.5, 0.6F, 0.8F));
		}
		Scheduler.later(10 + hits * 6, () -> WorldUtil.playTo(player, SoundEvents.STONE_BREAK,
				wall.getX() + 0.5, wall.getY() + 0.5, wall.getZ() + 0.5, 0.8F, 0.8F));
		return true;
	}

	private static boolean knock(ServerLevel level, ServerPlayer player, RandomSource random) {
		// Ha van ajtó a közelben, azon kopog, és utána ott hagy valamit a küszöbön.
		BlockPos door = findDoorNear(level, player.blockPosition(), 12);
		BlockPos wall = door != null ? door : findSolidNear(level, player.blockPosition(), 4, random);
		if (wall == null) {
			return false;
		}
		int knocks = 3;
		for (int i = 0; i < knocks; i++) {
			Scheduler.later(4 + i * 12, () -> WorldUtil.playTo(player, ModSounds.KNOCK,
					wall.getX() + 0.5, wall.getY() + 0.5, wall.getZ() + 0.5, 0.8F, 1.0F));
		}
		if (door != null && random.nextFloat() < 0.6F) {
			Scheduler.later(4 + knocks * 12 + 20, () -> leaveAtDoor(level, player, door, random));
		}
		return true;
	}

	private static BlockPos findDoorNear(ServerLevel level, BlockPos center, int radius) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -3, -radius), center.offset(radius, 3, radius))) {
			BlockState state = level.getBlockState(pos);
			if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
				double d = pos.distSqr(center);
				if (d > 4 && d < bestDist) {
					bestDist = d;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	/** A kopogás után a küszöbön (a túloldalon) egy elveszettnek hitt tárgy. */
	private static void leaveAtDoor(ServerLevel level, ServerPlayer player, BlockPos door, RandomSource random) {
		if (player.isRemoved() || player.level() != level) return;
		Direction facing = level.getBlockState(door).getOptionalValue(DoorBlock.FACING).orElse(Direction.NORTH);
		// Az ajtó melyik oldalán állsz? A tárgy a másikra kerül.
		BlockPos front = door.relative(facing), back = door.relative(facing.getOpposite());
		BlockPos outside = player.blockPosition().distSqr(front) < player.blockPosition().distSqr(back) ? back : front;
		if (!level.getBlockState(outside).isAir() && !level.getBlockState(outside).canBeReplaced()) return;
		net.minecraft.world.item.ItemStack stack = LostItems.pick(player, random);
		if (stack.isEmpty()) return;
		net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level,
				outside.getX() + 0.5, outside.getY() + 0.1, outside.getZ() + 0.5, stack, 0, 0, 0);
		item.setPickUpDelay(10);
		level.addFreshEntity(item);
	}

	private static BlockPos findSolidNear(ServerLevel level, BlockPos center, int radius, RandomSource random) {
		for (int i = 0; i < 40; i++) {
			BlockPos pos = center.offset(random.nextInt(radius * 2 + 1) - radius,
					random.nextInt(5) - 1, random.nextInt(radius * 2 + 1) - radius);
			if (pos.distSqr(center) < 4) continue;
			BlockState state = level.getBlockState(pos);
			if (state.isSolidRender() && isNatural(state)) {
				return pos;
			}
		}
		return null;
	}

	// ---------------- Kisebb jelenségek ----------------

	private static boolean door(ServerLevel level, ServerPlayer player) {
		BlockPos center = player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-14, -4, -14), center.offset(14, 4, 14))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(BlockTags.WOODEN_DOORS) && state.getBlock() instanceof DoorBlock door
					&& state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
					&& pos.distSqr(center) > 9) {
				BlockPos doorPos = pos.immutable();
				boolean open = state.getValue(DoorBlock.OPEN);
				door.setOpen(null, level, state, doorPos, !open);
				Scheduler.later(30 + level.getRandom().nextInt(40), () -> {
					BlockState now = level.getBlockState(doorPos);
					if (now.getBlock() instanceof DoorBlock d) {
						d.setOpen(null, level, now, doorPos, open);
					}
				});
				return true;
			}
		}
		return false;
	}

	private static boolean lightning(ServerLevel level, ServerPlayer player, RandomSource random) {
		for (int i = 0; i < 10; i++) {
			double angle = random.nextDouble() * Math.PI * 2;
			double dist = 18 + random.nextDouble() * 22;
			int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
			int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
			if (level.dimension() != Level.NETHER && !level.canSeeSky(top)) continue;
			if (level.dimension() == Level.NETHER) {
				top = WorldUtil.findGround(level, x, Mth.floor(player.getY()), z, 10);
				if (top == null) continue;
			}
			LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (bolt == null) return false;
			bolt.snapTo(Vec3.atBottomCenterOf(top));
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
			return true;
		}
		return false;
	}

	private static boolean darkness(ServerLevel level, ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
		level.sendParticles(player, ParticleTypes.WHITE_ASH, true, true, player.getX(), player.getY() + 1, player.getZ(),
				200, 6, 3, 6, 0.01);
		WorldUtil.playTo(player, ModSounds.HEARTBEAT, 0.8F, 0.9F);
		return true;
	}

	// ---------------- Vadászat (3-4. fázis) ----------------

	/** Árnyékok jönnek elő a sötétből. */
	private static boolean shades(ServerLevel level, ServerPlayer player, RandomSource random) {
		int spawned = 0;
		for (int i = 0; i < 2 + random.nextInt(3); i++) {
			BlockPos pos = WorldUtil.findStandPos(level, player, 6, 16, false, true);
			if (pos == null || level.getMaxLocalRawBrightness(pos) > 9) continue;
			var shade = hu.kriwdi.herobrine.entity.ModEntities.SHADE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (shade == null) continue;
			shade.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
			shade.setTarget(player);
			level.addFreshEntity(shade);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, shade.getX(), shade.getY() + 0.5, shade.getZ(), 10, 0.2, 0.3, 0.2, 0.01);
			spawned++;
		}
		if (spawned > 0) WorldUtil.playTo(player, ModSounds.WHISPER, 0.9F, 0.6F);
		return spawned > 0;
	}

	/** Teljes sötétség pár másodpercre, szívveréssel és suttogással. */
	private static boolean blackout(ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 240, 0));
		WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 1.1F);
		Scheduler.later(30, () -> WorldUtil.playBehind(player, ModSounds.WHISPER, 1.5, 1.0F, 0.7F));
		Scheduler.later(60, () -> WorldUtil.playBehind(player, ModSounds.BREATH, 1.0, 1.0F, 0.8F));
		return true;
	}

	/** Redstone fáklyák gyűrűje körülötted (végleges, a védett zónán kívül). */
	private static boolean torchRing(ServerLevel level, ServerPlayer player) {
		BlockPos center = player.blockPosition();
		if (Protection.isProtected(level, center)) return false;
		int placed = 0;
		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4;
			BlockPos column = center.offset((int) Math.round(Math.cos(angle) * 4), 0, (int) Math.round(Math.sin(angle) * 4));
			BlockPos pos = WorldUtil.findGround(level, column.getX(), column.getY(), column.getZ(), 3);
			if (pos == null || !level.isEmptyBlock(pos) || !isNatural(level.getBlockState(pos.below()))) continue;
			level.setBlock(pos, Blocks.REDSTONE_TORCH.defaultBlockState(), Block.UPDATE_ALL);
			placed++;
		}
		if (placed > 0) WorldUtil.playTo(player, ModSounds.CHIME, 0.8F, 0.6F);
		return placed >= 4;
	}

	/** Ostrom: éjjel fehér szemű csatlósok rohamozzák meg a játékost. */
	private static boolean siege(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!HerobrineConfig.get().corruption || (level.dimension() == Level.OVERWORLD && !level.isDarkOutside())) return false;
		int spawned = Corruption.summonMinions(level, player, 4 + random.nextInt(3));
		if (spawned > 0) WorldUtil.playTo(player, ModSounds.BOSS_ROAR, 0.7F, 0.9F);
		return spawned > 0;
	}

	/** Több Herobrine áll körben és bámul. Csak az egyik igazi… vagy egyik sem. */
	private static boolean clones(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (hu.kriwdi.herobrine.entity.HerobrineBossEntity.isFighting(level.getServer())) return false;
		int spawned = 0;
		for (int i = 0; i < 4; i++) {
			BlockPos pos = WorldUtil.findStandPos(level, player, 12, 24, i < 2, false);
			if (pos == null) continue;
			var clone = hu.kriwdi.herobrine.entity.ModEntities.HEROBRINE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (clone == null) continue;
			clone.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
			clone.setup(player, hu.kriwdi.herobrine.entity.HerobrineEntity.Mode.STALK, Phase.HUNT, 20 * (8 + random.nextInt(6)));
			clone.setDecoy(true);
			level.addFreshEntity(clone);
			spawned++;
		}
		if (spawned > 0) WorldUtil.playTo(player, ModSounds.DRONE, 1.0F, 0.7F);
		return spawned > 0;
	}

	// ---------------- Világváltoztatások (véglegesek) ----------------

	/** Levelek eltüntetése a fákról, csupasz törzsek maradnak. */
	private static boolean leaves(ServerLevel level, ServerPlayer player, RandomSource random) {
		for (int attempt = 0; attempt < 30; attempt++) {
			BlockPos column = randomColumn(player, 14, 40, random);
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below();
			if (!level.isLoaded(top)) continue;
			BlockState state = level.getBlockState(top);
			if (!isNaturalLeaves(state) || Protection.isProtected(level, top)) continue;

			Set<BlockPos> visited = new HashSet<>();
			ArrayDeque<BlockPos> queue = new ArrayDeque<>();
			queue.add(top);
			visited.add(top);
			int removed = 0;
			while (!queue.isEmpty() && removed < 400) {
				BlockPos pos = queue.poll();
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				removed++;
				for (Direction dir : Direction.values()) {
					BlockPos next = pos.relative(dir);
					if (visited.contains(next) || next.distSqr(top) > 7 * 7) continue;
					visited.add(next);
					if (isNaturalLeaves(level.getBlockState(next))) {
						queue.add(next);
					}
				}
			}
			return removed > 10;
		}
		return false;
	}

	private static boolean isNaturalLeaves(BlockState state) {
		if (!state.is(BlockTags.LEAVES)) return false;
		// A játékos által lerakott levelek "persistent" állapotúak: azokat nem bántja.
		return !state.hasProperty(LeavesBlock.PERSISTENT) || !state.getValue(LeavesBlock.PERSISTENT);
	}

	/** 2x2-es alagút egy domboldalba. */
	private static boolean tunnel(ServerLevel level, ServerPlayer player, RandomSource random) {
		for (int attempt = 0; attempt < 30; attempt++) {
			BlockPos column = randomColumn(player, 20, 45, random);
			BlockPos start;
			if (level.dimension() == Level.NETHER || WorldUtil.isInCave(level, player)) {
				start = WorldUtil.findGround(level, column.getX(), Mth.floor(player.getY()), column.getZ(), 8);
			} else {
				start = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
			}
			if (start == null || !level.isLoaded(start)) continue;

			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			Direction side = dir.getClockWise();
			BlockPos face = start.relative(dir);
			// Domboldal kell: előtte két blokk magas természetes fal.
			if (!isNatural(level.getBlockState(face)) || !isNatural(level.getBlockState(face.above()))) continue;
			if (!WorldUtil.isFree(level, start) || !WorldUtil.isFree(level, start.above())) continue;
			if (Protection.isProtected(level, face)) continue;

			int length = 12 + random.nextInt(14);
			int dug = 0;
			for (int i = 1; i <= length; i++) {
				BlockPos base = start.relative(dir, i);
				boolean blocked = false;
				for (int w = 0; w < 2 && !blocked; w++) {
					for (int h = 0; h < 2; h++) {
						BlockPos pos = base.relative(side, w).above(h);
						BlockState state = level.getBlockState(pos);
						if (!state.getFluidState().isEmpty() || hasFluidNeighbour(level, pos)) {
							blocked = true;
							break;
						}
						if (state.isAir()) continue;
						if (!isNatural(state)) {
							blocked = true;
							break;
						}
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
						dug++;
					}
				}
				if (blocked) break;
			}
			return dug >= 8;
		}
		return false;
	}

	private static boolean hasFluidNeighbour(ServerLevel level, BlockPos pos) {
		for (Direction dir : Direction.values()) {
			if (!level.getFluidState(pos.relative(dir)).isEmpty()) return true;
		}
		return false;
	}

	/** Homokpiramis a vízben. */
	private static boolean pyramid(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (level.dimension() != Level.OVERWORLD && !level.dimensionType().hasSkyLight()) {
			return false;
		}
		for (int attempt = 0; attempt < 40; attempt++) {
			BlockPos column = randomColumn(player, 20, 50, random);
			BlockPos surface = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, column).below();
			if (!level.isLoaded(surface) || !level.getFluidState(surface).is(FluidTags.WATER)) continue;

			BlockPos floor = surface;
			while (level.getFluidState(floor).is(FluidTags.WATER) && surface.getY() - floor.getY() < 12) {
				floor = floor.below();
			}
			int depth = surface.getY() - floor.getY();
			if (depth < 2 || depth > 8 || level.getFluidState(floor).is(FluidTags.WATER)) continue;
			if (Protection.isProtected(level, surface)) continue;

			int height = depth + 3;
			for (int k = 0; k < height; k++) {
				int half = height - 1 - k;
				int y = floor.getY() + 1 + k;
				for (int dx = -half; dx <= half; dx++) {
					for (int dz = -half; dz <= half; dz++) {
						BlockPos pos = new BlockPos(floor.getX() + dx, y, floor.getZ() + dz);
						BlockState state = level.getBlockState(pos);
						if (state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.SEAGRASS)
								|| state.is(Blocks.TALL_SEAGRASS) || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)) {
							level.setBlock(pos, Blocks.SAND.defaultBlockState(), Block.UPDATE_CLIENTS);
						}
					}
				}
			}
			return true;
		}
		return false;
	}

	private static final int SIGN_TEXT_COUNT = 10;

	/** Tábla a semmi közepén. Ha látod, betűről betűre íródik fel: előbb a neved, aztán az üzenet. */
	private static boolean sign(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos pos = WorldUtil.findStandPos(level, player, 8, 20, true, false);
		if (pos == null || Protection.isProtected(level, pos)) return false;

		double dx = player.getX() - (pos.getX() + 0.5);
		double dz = player.getZ() - (pos.getZ() + 0.5);
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		int rotation = Mth.floor((180.0F + yaw) * 16.0F / 360.0F + 0.5F) & 15;
		level.setBlock(pos, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rotation), Block.UPDATE_ALL);
		if (!(level.getBlockEntity(pos) instanceof SignBlockEntity)) return true;

		String name = player.getScoreboardName();
		String message = ServerLang.get(player, "sign.herobrine.oddity." + random.nextInt(SIGN_TEXT_COUNT));
		int total = name.length() + message.length();
		for (int i = 1; i <= total; i++) {
			final int shown = i;
			Scheduler.later(30 + i * 4 + (i > name.length() ? 16 : 0), () -> {
				if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
				String line0 = name.substring(0, Math.min(shown, name.length()));
				String line1 = shown > name.length() ? message.substring(0, shown - name.length()) : "";
				writeSign(level, pos, sign, line0, line1, shown == total);
				if (player.distanceToSqr(Vec3.atCenterOf(pos)) < 32 * 32) {
					WorldUtil.playTo(player, SoundEvents.BOOK_PAGE_TURN, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
							0.25F, 1.6F + random.nextFloat() * 0.3F);
				}
			});
		}
		return true;
	}

	private static void writeSign(ServerLevel level, BlockPos pos, SignBlockEntity sign, String line0, String line1, boolean done) {
		Style style = Style.EMPTY.withColor(TextColor.fromRgb(RED));
		SignText text = SignText.EMPTY.asMutable()
				.setLine(1, Component.literal(line0).withStyle(style))
				.setLine(2, Component.literal(line1).withStyle(style)).asImmutable();
		sign.setText(text, net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
		sign.setWaxed(done);
		sign.setChanged();
		BlockState state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
	}

	/** Könyv egy közeli ládába. */
	private static boolean book(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		int radius = 32;
		List<BlockEntity> containers = new ArrayList<>();
		for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
			for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
				if (!level.hasChunk(cx, cz)) continue;
				LevelChunk chunk = level.getChunk(cx, cz);
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity)
							&& be.getBlockPos().distSqr(center) <= (long) radius * radius) {
						containers.add(be);
					}
				}
			}
		}
		if (containers.isEmpty()) return false;
		BlockEntity be = containers.get(random.nextInt(containers.size()));
		Container container = (Container) be;
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			if (container.getItem(slot).isEmpty()) {
				container.setItem(slot, Books.create(player, random));
				container.setChanged();
				return true;
			}
		}
		return false;
	}

	// ---------------- Segédek ----------------

	private static BlockPos randomColumn(ServerPlayer player, double min, double max, RandomSource random) {
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = min + random.nextDouble() * (max - min);
		return BlockPos.containing(player.getX() + Math.cos(angle) * dist, player.getY(), player.getZ() + Math.sin(angle) * dist);
	}

	/** Csak természetes blokkok: kő, föld, homok, kavics, netherrack stb. */
	public static boolean isNatural(BlockState state) {
		return state.is(BlockTags.BASE_STONE_OVERWORLD)
				|| state.is(BlockTags.BASE_STONE_NETHER)
				|| state.is(BlockTags.DIRT)
				|| state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)
				|| state.is(BlockTags.SAND)
				|| state.is(BlockTags.TERRACOTTA)
				|| state.is(BlockTags.NYLIUM)
				|| state.is(Blocks.GRAVEL)
				|| state.is(Blocks.SANDSTONE)
				|| state.is(Blocks.RED_SANDSTONE)
				|| state.is(Blocks.SOUL_SAND)
				|| state.is(Blocks.SOUL_SOIL)
				|| state.is(Blocks.CLAY)
				|| state.is(Blocks.SNOW_BLOCK);
	}

	private Oddities() {
	}
}
