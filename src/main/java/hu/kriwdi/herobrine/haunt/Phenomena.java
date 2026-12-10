package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Herobrine újabb, interaktívabb jelenségei: utánozza, amit építesz, kioltja a fáklyádat, felírja a nevedet,
 * hallucinációk, eltűnő állatok, véres eső, hirtelen csend, torz hangok, felcserélt tárgyak, karcolás a falban...
 * Ide tartozik a Herobrine zenelemez és a szent helyek (templom, obeliszk) megrongálása is.
 */
public final class Phenomena {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Phenomena::reset);
	}

	public enum Type {
		IMITATE, TORCH_OUT, NAME_SIGN, REFLECTION, HALLUCINATION, ANIMALS_VANISH, BLOOD_RAIN,
		WRONG_SOUNDS, CHILDREN, SCRATCH, CREAK, SCREAM, ITEM_SWAP, PHANTOM_PAIN, DOPPELGANGER,
		TAB_GHOST, FAKE_CHAT, ECHO_STEPS, MIMIC, TAB_TWIN, FAKE_DEATH, ACCUSE,
		WRONG_SUNRISE, MAP_DOT, REVERSE_STEPS;

		/** Mennyire nagy esemény (a feszültség-görbéhez). */
		public Tension.Weight weight() {
			return switch (this) {
				case CHILDREN, SCRATCH, CREAK, ECHO_STEPS, MIMIC, WRONG_SOUNDS, REVERSE_STEPS -> Tension.Weight.SMALL;
				case HALLUCINATION, BLOOD_RAIN, SCREAM, PHANTOM_PAIN -> Tension.Weight.BIG;
				default -> Tension.Weight.MEDIUM;
			};
		}
	}

	private record Placed(Block block, long tick) {
	}

	private record Phantom(UUID mob, UUID player, long until) {
	}

	private static final Map<UUID, Placed> LAST_PLACED = new HashMap<>();
	private static final List<Phantom> PHANTOMS = new ArrayList<>();
	private static final Map<UUID, Long> DESECRATION_MESSAGE = new HashMap<>();
	private static final Map<UUID, Long> DISC_COOLDOWN = new HashMap<>();

	// ---------------- Választás ----------------

	/** Megpróbál egy új jelenséget futtatni (a régi furcsaságok mellett). */
	public static boolean trigger(ServerLevel level, ServerPlayer player, Phase phase, RandomSource random) {
		List<Type> pool = pool(level, player, phase);
		pool.removeIf(type -> !Tension.allows(player, "p:" + type.name(), type.weight()));
		for (int i = 0; i < 4 && !pool.isEmpty(); i++) {
			Type type = pool.get(random.nextInt(pool.size()));
			if (run(level, player, type, random)) {
				Tension.record(player, "p:" + type.name(), type.weight(), phase);
				return true;
			}
			pool.removeIf(t -> t == type);
		}
		return false;
	}

	/** A fázisnak, hangulatnak és emlékezetnek megfelelő súlyozott jelenség-készlet (a streamer-szavazás is ebből választ). */
	public static List<Type> pool(ServerLevel level, ServerPlayer player, Phase phase) {
		boolean world = HerobrineConfig.get().worldChanges;
		List<Type> pool = new ArrayList<>();
		add(pool, Type.CHILDREN, 2);
		add(pool, Type.SCRATCH, 2);
		add(pool, Type.CREAK, 2);
		add(pool, Type.ECHO_STEPS, 2);
		add(pool, Type.MIMIC, 2);
		if (phase.atLeast(Phase.MISCHIEF)) {
			add(pool, Type.WRONG_SOUNDS, 2);
			add(pool, Type.ITEM_SWAP, 1);
			add(pool, Type.REFLECTION, 1);
			add(pool, Type.ANIMALS_VANISH, 2);
			add(pool, Type.DOPPELGANGER, 2);
			add(pool, Type.TAB_GHOST, 2);
			add(pool, Type.FAKE_CHAT, 2);
			if (world) {
				add(pool, Type.IMITATE, 3);
				add(pool, Type.NAME_SIGN, 2);
				add(pool, Type.TORCH_OUT, 2);
			}
		}
		if (phase.atLeast(Phase.MISCHIEF)) {
			add(pool, Type.REVERSE_STEPS, 2);
			add(pool, Type.MAP_DOT, 2);
			if (SkyTricks.isDawn(level)) add(pool, Type.WRONG_SUNRISE, 4);
			add(pool, Type.TAB_TWIN, 1);
			if (level.getServer().getPlayerList().getPlayerCount() > 1) add(pool, Type.ACCUSE, 1);
		}
		if (phase.atLeast(Phase.HOSTILE)) {
			add(pool, Type.HALLUCINATION, 2);
			add(pool, Type.BLOOD_RAIN, 2);
			add(pool, Type.SCREAM, 1);
			add(pool, Type.PHANTOM_PAIN, 1);
			add(pool, Type.FAKE_DEATH, 1);
		}
		// Hangulat és fázis-emlékezet.
		PlayerHaunt haunt = HauntData.get(level.getServer()).player(player.getUUID());
		switch (Moods.of(haunt)) {
			case PLAYFUL -> {
				if (phase.atLeast(Phase.MISCHIEF)) {
					add(pool, Type.ITEM_SWAP, 1);
					add(pool, Type.FAKE_CHAT, 1);
					add(pool, Type.TAB_GHOST, 1);
					add(pool, Type.TAB_TWIN, 1);
					if (world) add(pool, Type.IMITATE, 1);
				}
				add(pool, Type.MIMIC, 1);
			}
			case CURIOUS -> {
				add(pool, Type.ECHO_STEPS, 2);
				if (phase.atLeast(Phase.MISCHIEF)) add(pool, Type.REFLECTION, 1);
			}
			case OFFENDED -> {
				if (phase.atLeast(Phase.MISCHIEF) && world) add(pool, Type.TORCH_OUT, 2);
				if (phase.atLeast(Phase.HOSTILE)) add(pool, Type.SCREAM, 1);
			}
			default -> {
			}
		}
		// Emlékszik: aki már volt vadászat alatt, annál a nyugodt fázisban is maradnak nyomok.
		if (haunt.peakPhase >= Phase.HUNT.ordinal() && !phase.atLeast(Phase.HOSTILE)) {
			add(pool, Type.SCRATCH, 2);
			if (world) add(pool, Type.TORCH_OUT, 1);
		}
		return pool;
	}

	private static void add(List<Type> pool, Type type, int weight) {
		for (int i = 0; i < weight; i++) pool.add(type);
	}

	public static boolean run(ServerLevel level, ServerPlayer player, Type type, RandomSource random) {
		return switch (type) {
			case IMITATE -> imitate(level, player, random);
			case TORCH_OUT -> torchOut(level, player, random);
			case NAME_SIGN -> nameSign(level, player, random);
			case REFLECTION -> reflection(level, player, random);
			case HALLUCINATION -> hallucination(level, player, random);
			case ANIMALS_VANISH -> animalsVanish(level, player, random);
			case BLOOD_RAIN -> bloodRain(level, player);
			case WRONG_SOUNDS -> wrongSounds(player, random);
			case CHILDREN -> distant(player, ModSounds.CHILDREN, 0.6F, random);
			case SCRATCH -> scratch(level, player, random);
			case CREAK -> distant(player, ModSounds.CREAK, 0.7F, random);
			case SCREAM -> distant(player, ModSounds.SCREAM, 0.5F, random);
			case ITEM_SWAP -> itemSwap(player, random);
			case PHANTOM_PAIN -> phantomPain(level, player);
			case DOPPELGANGER -> doppelganger(level, player);
			case TAB_GHOST -> Whispers.tabGhost(level, player, random);
			case FAKE_CHAT -> Whispers.fakeChat(level, player, random);
			case ECHO_STEPS -> Whispers.echoSteps(level, player, random);
			case MIMIC -> Whispers.mimic(level, player, random);
			case TAB_TWIN -> Whispers.tabTwin(level, player, random);
			case WRONG_SUNRISE -> SkyTricks.wrongSunrise(level, player, random);
			case MAP_DOT -> SkyTricks.mapDot(level, player, random);
			case REVERSE_STEPS -> Whispers.reverseSteps(level, player, random);
			case FAKE_DEATH -> Whispers.fakeDeath(level, player, random);
			case ACCUSE -> Whispers.accuse(level, player, random);
		};
	}

	private static boolean distant(ServerPlayer player, SoundEvent sound, float volume, RandomSource random) {
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = 8 + random.nextDouble() * 10;
		WorldUtil.playTo(player, sound, player.getX() + Math.cos(angle) * dist, player.getEyeY(),
				player.getZ() + Math.sin(angle) * dist, volume, 0.9F + random.nextFloat() * 0.2F);
		return true;
	}

	// ---------------- Interakciók ----------------

	/** Utánozza az utoljára lerakott blokkodat valahol a közeledben. */
	private static boolean imitate(ServerLevel level, ServerPlayer player, RandomSource random) {
		Placed placed = LAST_PLACED.get(player.getUUID());
		if (placed == null || level.getServer().getTickCount() - placed.tick > 20L * 60 * 5) return false;
		Block block = placed.block;
		if (block instanceof EntityBlock || block.defaultBlockState().isAir()) return false;
		BlockPos pos = WorldUtil.findStandPos(level, player, 6, 12, false, false);
		if (pos == null || Protection.isProtected(level, pos) || Wards.isSacred(level, pos)) return false;
		level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
		WorldUtil.playTo(player, block.defaultBlockState().getSoundType().getPlaceSound(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0F, 0.8F);
		return true;
	}

	/** Kialszik a fáklya melletted (a fáklya leesik, felveheted). */
	private static boolean torchOut(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		List<BlockPos> torches = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-7, -3, -7), center.offset(7, 4, 7))) {
			BlockState state = level.getBlockState(pos);
			if ((state.getBlock() instanceof TorchBlock || state.getBlock() instanceof WallTorchBlock)
					&& !state.is(Blocks.REDSTONE_TORCH) && !state.is(Blocks.REDSTONE_WALL_TORCH)
					&& !(state.getBlock() instanceof hu.kriwdi.herobrine.block.WardTorchBlock)) {
				torches.add(pos.immutable());
			}
		}
		if (torches.isEmpty()) return false;
		BlockPos pos = torches.get(random.nextInt(torches.size()));
		if (Protection.isProtected(level, pos)) return false;
		level.destroyBlock(pos, true);
		level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 12, 0.1, 0.2, 0.1, 0.01);
		WorldUtil.playTo(player, SoundEvents.FIRE_EXTINGUISH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.7F, 0.6F);
		return true;
	}

	/** A neved egy táblán, nem messze tőled. */
	private static boolean nameSign(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos pos = WorldUtil.findStandPos(level, player, 5, 10, false, false);
		if (pos == null || Protection.isProtected(level, pos) || !level.isEmptyBlock(pos)) return false;
		double dx = player.getX() - (pos.getX() + 0.5);
		double dz = player.getZ() - (pos.getZ() + 0.5);
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		int rotation = Mth.floor((180.0F + yaw) * 16.0F / 360.0F + 0.5F) & 15;
		level.setBlock(pos, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rotation), Block.UPDATE_ALL);
		String name = Streamer.name(player);
		Compat.writeSign(level, pos, new Component[]{
				Component.empty(),
				Component.literal(name).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x8B0000))),
				Component.translatable("sign.herobrine.name").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x8B0000))),
				Component.empty()});
		return true;
	}

	/** Megjelenik a víz túloldalán, a "tükörképedben". */
	private static boolean reflection(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		BlockPos water = null;
		for (int i = 0; i < 40 && water == null; i++) {
			BlockPos pos = center.offset(random.nextInt(25) - 12, random.nextInt(7) - 3, random.nextInt(25) - 12);
			if (level.getFluidState(pos).is(FluidTags.WATER) && level.isEmptyBlock(pos.above())) water = pos;
		}
		if (water == null || HauntDirector.isActive(level.getServer())) return false;
		Vec3 dir = Vec3.atCenterOf(water).subtract(player.position()).normalize();
		BlockPos across = WorldUtil.findGround(level, (int) (water.getX() + dir.x * 6), water.getY() + 3, (int) (water.getZ() + dir.z * 6), 6);
		if (across == null) return false;
		Phase phase = HauntData.get(level.getServer()).player(player.getUUID()).phase();
		return HauntDirector.spawnAt(level, player, across, HerobrineEntity.Mode.STALK, phase == Phase.NONE ? Phase.WATCHING : phase, 20 * 12);
	}

	/** Egy alak, ami szétfoszlik, ha közel mész hozzá. */
	private static boolean hallucination(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos pos = WorldUtil.findStandPos(level, player, 12, 20, true, false);
		if (pos == null) return false;
		String[] kinds = {"zombie", "skeleton", "creeper", "enderman"};
		EntityType<?> type = Compat.vanillaEntity(kinds[random.nextInt(kinds.length)]);
		Entity entity = type == null ? null : Compat.create(type, level);
		if (!(entity instanceof Mob mob)) return false;
		double dx = player.getX() - (pos.getX() + 0.5);
		double dz = player.getZ() - (pos.getZ() + 0.5);
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0F);
		mob.setNoAi(true);
		mob.setSilent(true);
		mob.setYHeadRot(yaw);
		mob.addTag("hb_checked");
		mob.addTag("hb_phantom");
		if (!level.addFreshEntity(mob)) return false;
		PHANTOMS.add(new Phantom(mob.getUUID(), player.getUUID(), level.getServer().getTickCount() + 20L * 15));
		return true;
	}

	/** A közeli állatok eltűnnek (máshol bukkannak fel). */
	private static boolean animalsVanish(ServerLevel level, ServerPlayer player, RandomSource random) {
		List<Animal> animals = level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(24),
				a -> !a.isLeashed() && !a.hasCustomName() && !a.isPassenger());
		if (animals.isEmpty()) return false;
		int count = Math.min(animals.size(), 1 + random.nextInt(3));
		for (int i = 0; i < count; i++) {
			Animal animal = animals.get(random.nextInt(animals.size()));
			level.sendParticles(ParticleTypes.LARGE_SMOKE, animal.getX(), animal.getY() + 0.5, animal.getZ(), 15, 0.3, 0.4, 0.3, 0.02);
			double angle = random.nextDouble() * Math.PI * 2;
			BlockPos ground = WorldUtil.findGround(level, (int) (animal.getX() + Math.cos(angle) * 48), (int) animal.getY() + 10,
					(int) (animal.getZ() + Math.sin(angle) * 48), 20);
			if (ground != null) {
				animal.teleportTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5);
			}
		}
		WorldUtil.playTo(player, ModSounds.VANISH, 0.4F, 1.3F);
		return true;
	}

	/** Véres eső hull körülötted. */
	private static boolean bloodRain(ServerLevel level, ServerPlayer player) {
		for (int t = 0; t < 20 * 15; t += 4) {
			Scheduler.later(t, () -> {
				if (player.isRemoved()) return;
				Compat.particlesTo(level, player, Compat.redDust(), player.getX(), player.getY() + 8, player.getZ(), 40, 10, 2, 10, 0.0);
				Compat.particlesTo(level, player, ParticleTypes.DRIPPING_LAVA, player.getX(), player.getY() + 6, player.getZ(), 6, 8, 1, 8, 0.0);
			});
		}
		WorldUtil.playTo(player, SoundEvents.WEATHER_RAIN, 0.6F, 0.5F);
		return true;
	}

	/** Megszokott hangok, rosszul: torz tehén, gyerekes nevetés helyett suttogás, creeper-szisszenés mögötted. */
	private static boolean wrongSounds(ServerPlayer player, RandomSource random) {
		SoundEvent[] sounds = {SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundEvents.VILLAGER_AMBIENT, SoundEvents.CREEPER_PRIMED,
				SoundEvents.CHEST_OPEN, SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.PLAYER_HURT};
		SoundEvent sound = sounds[random.nextInt(sounds.length)];
		WorldUtil.playBehind(player, sound, 2.5, 0.8F, 0.35F + random.nextFloat() * 0.15F);
		return true;
	}

	/** Karcolás a falban, közvetlenül melletted. */
	private static boolean scratch(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		for (int i = 0; i < 20; i++) {
			BlockPos pos = center.offset(random.nextInt(5) - 2, random.nextInt(3), random.nextInt(5) - 2);
			if (Compat.solid(level, pos, level.getBlockState(pos))) {
				for (int k = 0; k < 3; k++) {
					Scheduler.later(k * 25, () -> WorldUtil.playTo(player, ModSounds.SCRATCH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.8F, 0.9F));
				}
				return true;
			}
		}
		return distant(player, ModSounds.SCRATCH, 0.6F, random);
	}

	/** A kezedben lévő tárgy helyet cserél egy másikkal. */
	private static boolean itemSwap(ServerPlayer player, RandomSource random) {
		Inventory inventory = player.getInventory();
		int selected = Compat.selectedSlot(player);
		int other = 9 + random.nextInt(27);
		ItemStack held = inventory.getItem(selected);
		ItemStack swap = inventory.getItem(other);
		if (held.isEmpty() && swap.isEmpty()) return false;
		inventory.setItem(selected, swap);
		inventory.setItem(other, held);
		WorldUtil.playTo(player, ModSounds.WHISPER, 0.4F, 1.4F);
		return true;
	}

	/** Fantomfájdalom: a sérülés hangja és rándulása, sebzés nélkül. */
	private static boolean phantomPain(ServerLevel level, ServerPlayer player) {
		WorldUtil.playTo(player, SoundEvents.PLAYER_HURT, 1.0F, 0.8F);
		player.addEffect(new MobEffectInstance(Compat.NAUSEA, 80, 0));
		player.addEffect(new MobEffectInstance(Compat.SLOWNESS, 40, 0));
		return true;
	}

	/** A saját másod: a te bőrödet viseli, fehér szemmel, és figyel. */
	private static boolean doppelganger(ServerLevel level, ServerPlayer player) {
		if (HauntDirector.isActive(level.getServer())) return false;
		BlockPos pos = WorldUtil.findStandPos(level, player, 16, 28, true, WorldUtil.isInCave(level, player));
		if (pos == null || !HauntDirector.spawnAt(level, player, pos, HerobrineEntity.Mode.STALK, Phase.WATCHING, 20 * 20)) return false;
		if (HauntDirector.getActive(level.getServer()) instanceof HerobrineEntity copy) {
			copy.setSkinOwner(player.getUUID());
			Achievements.award(player, "reflection");
		}
		return true;
	}

	// ---------------- Herobrine viselkedése ----------------

	/**
	 * Követő módban: utánozza a guggolásodat; ha nem nézed, egy pillanat alatt közelebb kerül;
	 * ha ránézel, néha hátat fordít.
	 */
	/** Elbújások száma (megjelenésenként legfeljebb 3) és mikor bújt el utoljára. */
	private static final Map<UUID, int[]> HIDING = new HashMap<>();

	/**
	 * Lopakodás közbeni viselkedés. Igazzal tér vissza, ha ebben a tickben elbújt vagy kikukucskált
	 * (ilyenkor nem tűnik el a ránézéstől).
	 */
	public static boolean stalkerInteraction(HerobrineEntity herobrine, ServerLevel level, ServerPlayer target, boolean looked, Phase phase) {
		herobrine.setPose(target.isCrouching() ? net.minecraft.world.entity.Pose.CROUCHING : net.minecraft.world.entity.Pose.STANDING);
		RandomSource random = herobrine.getRandom();
		// Alacsony fázisban elbújik, ha észreveszed, aztán később kikukucskál
		if (!phase.atLeast(Phase.MISCHIEF)) {
			int[] state = HIDING.computeIfAbsent(herobrine.getUUID(), id -> new int[]{0, 0});
			if (looked && state[0] < 3 && random.nextFloat() < 0.35F && hideFrom(herobrine, level, target, false)) {
				state[0]++;
				state[1] = herobrine.tickCount;
				return true;
			}
			if (!looked && state[1] > 0 && herobrine.tickCount - state[1] > 60 + random.nextInt(100) && random.nextFloat() < 0.05F
					&& hideFrom(herobrine, level, target, true)) {
				state[1] = 0;
				return true;
			}
		}
		if (!looked && phase.atLeast(Phase.MISCHIEF) && random.nextFloat() < 0.012F && herobrine.distanceToSqr(target) > 64) {
			Vec3 toward = target.position().subtract(herobrine.position()).normalize().scale(3.0);
			BlockPos pos = WorldUtil.findGround(level, (int) (herobrine.getX() + toward.x), (int) herobrine.getY() + 2, (int) (herobrine.getZ() + toward.z), 4);
			if (pos != null && WorldUtil.canStand(level, pos)) {
				herobrine.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			}
		}
		if (looked && random.nextFloat() < 0.01F) {
			float away = (float) (Mth.atan2(herobrine.getZ() - target.getZ(), herobrine.getX() - target.getX()) * (180.0 / Math.PI)) - 90.0F;
			herobrine.setYRot(away);
			herobrine.setYHeadRot(away);
			herobrine.yBodyRot = away;
		}
		return false;
	}

	/**
	 * Elbújás (visible = false): egy közeli hely, ahonnan a játékos nem látja (fa, fal, domb mögött).
	 * Kikukucskálás (visible = true): egy közeli hely, ahonnan éppen kilátszik.
	 */
	private static boolean hideFrom(HerobrineEntity herobrine, ServerLevel level, ServerPlayer target, boolean visible) {
		RandomSource random = herobrine.getRandom();
		Vec3 eye = target.getEyePosition();
		for (int i = 0; i < 20; i++) {
			int dist = visible ? 1 + random.nextInt(2) : 3 + random.nextInt(6);
			double angle = random.nextDouble() * Math.PI * 2;
			BlockPos pos = WorldUtil.findGround(level, (int) Math.floor(herobrine.getX() + Math.cos(angle) * dist), (int) herobrine.getY() + 2,
					(int) Math.floor(herobrine.getZ() + Math.sin(angle) * dist), 5);
			if (pos == null || !WorldUtil.canStand(level, pos)) continue;
			if (pos.distSqr(target.blockPosition()) < 10 * 10) continue;
			Vec3 head = new Vec3(pos.getX() + 0.5, pos.getY() + 1.6, pos.getZ() + 0.5);
			boolean blocked = level.clip(new net.minecraft.world.level.ClipContext(eye, head, net.minecraft.world.level.ClipContext.Block.COLLIDER,
					net.minecraft.world.level.ClipContext.Fluid.NONE, target)).getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
			if (blocked == visible) continue;
			herobrine.getNavigation().stop();
			herobrine.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			return true;
		}
		return false;
	}

	// ---------------- Események ----------------

	/** Blokk lerakás figyelése (utánzáshoz) és a Herobrine zenelemez a zenegépben. */
	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getItem() instanceof BlockItem blockItem) {
			LAST_PLACED.put(player.getUUID(), new Placed(blockItem.getBlock(), level.getServer().getTickCount()));
		}
		BlockState state = level.getBlockState(hit.getBlockPos());
		if (stack.is(ModItems.HEROBRINE_DISC) && state.getBlock() instanceof JukeboxBlock
				&& !state.getValue(JukeboxBlock.HAS_RECORD)) {
			ServerLevel serverLevel = (ServerLevel) level;
			Scheduler.later(60, () -> discEffect(serverLevel, serverPlayer, hit.getBlockPos()));
		}
		return InteractionResult.PASS;
	}

	/**
	 * A lemez hatása a dühtől függ: nyugodt állapotban inkább kiengeszteli, dühösen inkább
	 * fokozatosan 100-ig korbácsolja a haragját, vagy fehérszemű sereget küld.
	 */
	private static void discEffect(ServerLevel level, ServerPlayer player, BlockPos jukebox) {
		if (player.isRemoved()) return;
		BlockState state = level.getBlockState(jukebox);
		if (!(state.getBlock() instanceof JukeboxBlock) || !state.getValue(JukeboxBlock.HAS_RECORD)) return;
		Achievements.award(player, "his_song");
		long now = level.getServer().getTickCount();
		if (now - DISC_COOLDOWN.getOrDefault(player.getUUID(), -1_000_000L) < 20L * 60 * 15) {
			WorldUtil.playTo(player, ModSounds.WHISPER, 0.6F, 0.6F);
			return;
		}
		DISC_COOLDOWN.put(player.getUUID(), now);
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		float rage = haunt.level() / PlayerHaunt.MAX;
		float appease = Math.max(0.1F, 0.55F - 0.45F * rage);
		float army = 0.15F + 0.35F * rage;
		float roll = level.getRandom().nextFloat();
		level.sendParticles(ParticleTypes.SOUL, jukebox.getX() + 0.5, jukebox.getY() + 1.2, jukebox.getZ() + 0.5, 30, 0.4, 0.5, 0.4, 0.03);
		if (roll < appease) {
			Appeasement.appease(player);
		} else if (roll < appease + army) {
			Compat.actionBar(player, Component.translatable("disc.herobrine.army").withStyle(ChatFormatting.DARK_RED));
			WorldUtil.playTo(player, ModSounds.STINGER, 1.0F, 0.8F);
			Corruption.summonMinions(level, player, 5 + haunt.phase().number);
			for (int i = 0; i < 2; i++) {
				BlockPos pos = WorldUtil.findStandPos(level, player, 5, 10, false, false);
				if (pos == null) continue;
				Entity knight = Compat.create(ModEntities.KNIGHT, level);
				if (knight == null) continue;
				Compat.snap(knight, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
				level.addFreshEntity(knight);
			}
			HauntLog.change(player, haunt, 5F, "disc");
		} else {
			haunt.rising = true;
			haunt.appeased = false;
			haunt.angry = true;
			Compat.actionBar(player, Component.translatable("disc.herobrine.rising").withStyle(ChatFormatting.RED));
			WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.7F);
		}
		data.setDirty();
	}

	/** Szent helyek megrongálása: a templom és az obeliszkek. */
	public static void onBlockBreak(Level level, Player player, BlockPos pos, BlockState state) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer) || player.isCreative()) return;
		boolean temple = Wards.isSacred(serverLevel, pos);
		boolean obelisk = !temple && isObeliskPart(serverLevel, pos, state);
		if (!temple && !obelisk) return;
		HauntData data = HauntData.get(serverLevel.getServer());
		PlayerHaunt haunt = data.player(serverPlayer.getUUID());
		if (haunt.appeased) {
			Appeasement.offend(serverPlayer, false);
		} else {
			HauntLog.change(serverPlayer, haunt, temple ? 4F : 3F, "desecrate");
			if (temple) haunt.angry = true;
		}
		data.setDirty();
		long now = serverLevel.getServer().getTickCount();
		if (now - DESECRATION_MESSAGE.getOrDefault(serverPlayer.getUUID(), -1000L) > 200) {
			DESECRATION_MESSAGE.put(serverPlayer.getUUID(), now);
			Compat.actionBar(serverPlayer, Component.translatable(temple ? "desecrate.herobrine.temple" : "desecrate.herobrine.obelisk")
					.withStyle(ChatFormatting.DARK_RED));
			WorldUtil.playBehind(serverPlayer, ModSounds.WHISPER, 1.5, 0.9F, 0.6F);
		}
	}

	/** Obeliszk: obszidián tű, aranyblokk csúccsal és rajta redstone fáklyával. */
	private static boolean isObeliskPart(ServerLevel level, BlockPos pos, BlockState state) {
		if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.CRYING_OBSIDIAN) && !state.is(Blocks.GOLD_BLOCK)
				&& !state.is(Blocks.POLISHED_BLACKSTONE) && !state.is(Blocks.REDSTONE_TORCH)) return false;
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = -2; dy <= 24; dy++) {
					BlockPos top = pos.offset(dx, dy, dz);
					if (level.getBlockState(top).is(Blocks.GOLD_BLOCK) && level.getBlockState(top.above()).is(Blocks.REDSTONE_TORCH)
							&& (level.getBlockState(top.below()).is(Blocks.OBSIDIAN) || level.getBlockState(top.below()).is(Blocks.CRYING_OBSIDIAN))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** Hallucinációk eltüntetése, ha közel mentél vagy lejárt az idejük. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 5 != 0 || PHANTOMS.isEmpty()) return;
		long now = server.getTickCount();
		Iterator<Phantom> it = PHANTOMS.iterator();
		while (it.hasNext()) {
			Phantom phantom = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(phantom.player);
			Entity mob = null;
			for (ServerLevel level : server.getAllLevels()) {
				mob = level.getEntity(phantom.mob);
				if (mob != null) break;
			}
			if (mob == null) {
				it.remove();
				continue;
			}
			boolean near = player != null && player.level() == mob.level() && player.distanceToSqr(mob) < 6 * 6;
			if (near || now > phantom.until || player == null) {
				if (mob.level() instanceof ServerLevel level) {
					level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
					if (player != null) WorldUtil.playTo(player, ModSounds.VANISH, mob.getX(), mob.getY(), mob.getZ(), 0.8F, 1.2F);
				}
				mob.discard();
				it.remove();
			}
		}
	}

	public static void reset() {
		LAST_PLACED.clear();
		PHANTOMS.clear();
		DESECRATION_MESSAGE.clear();
		DISC_COOLDOWN.clear();
	}

	private Phenomena() {
	}
}
