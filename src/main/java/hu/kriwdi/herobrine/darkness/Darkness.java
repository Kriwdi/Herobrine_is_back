package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import hu.kriwdi.herobrine.item.ShadowCompassItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A Sötétség: az End utáni dimenzió. Itt nincs se Herobrine, se Null; csak a sötét.
 * Belépés az End külső szigetein álló ősi kapun át (Null legyőzése és kulcs kell), kilépés ritka kijárati kapukon.
 */
public final class Darkness {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Darkness::reset);
	}

	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, HerobrineMod.id("the_darkness"));
	/** Blokkok, amelyek a Sötétségben is fényt adhatnak (a többi fényforrást nem lehet itt lerakni). */
	public static final TagKey<Block> LIGHTS = TagKey.create(Registries.BLOCK, HerobrineMod.id("darkness_lights"));
	/** Kézben tartva világítanak (lassítják a Sötétség-mérőt). */
	public static final TagKey<Item> HANDHELD_LIGHTS = TagKey.create(Registries.ITEM, HerobrineMod.id("handheld_lights"));
	/** Csak hamuszénnel kiégethető alapanyagok. */
	public static final TagKey<Item> NEEDS_ASHCOAL = TagKey.create(Registries.ITEM, HerobrineMod.id("needs_ashcoal"));
	public static final TagKey<Structure> EXIT_GATES = TagKey.create(Registries.STRUCTURE, HerobrineMod.id("exit_gates"));

	private static final Map<UUID, Integer> PORTAL_TIME = new HashMap<>();
	private static final Set<UUID> MUST_LEAVE = new HashSet<>();
	private static final Map<UUID, BlockPos> EXIT_CACHE = new HashMap<>();
	private static final Map<UUID, Long> EXIT_CACHE_TIME = new HashMap<>();

	public static boolean isIn(Level level) {
		return level.dimension() == LEVEL;
	}

	/** Herobrine és Null nem léphet ide (és az Endbe sem). */
	public static boolean clean(Level level) {
		return level.dimension() == Level.END || level.dimension() == LEVEL;
	}

	public static void init() {
		DarkBlocks.init();
		UseBlockCallback.EVENT.register(Darkness::onUseBlock);
		ServerTickEvents.END_SERVER_TICK.register(Darkness::tick);
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		BlockState clicked = level.getBlockState(hit.getBlockPos());
		if (clicked.is(DarkBlocks.THRONE_SEAL)) {
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp && hand == InteractionHand.MAIN_HAND) {
				hu.kriwdi.herobrine.entity.dark.TheDarkness.openThrone(server, hit.getBlockPos(), sp);
			}
			return InteractionResult.SUCCESS;
		}
		if (clicked.is(DarkBlocks.DARK_PYLON)) {
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
				hu.kriwdi.herobrine.entity.dark.TheDarkness.onPylonUse(server, hit.getBlockPos(), sp, stack);
			}
			return InteractionResult.SUCCESS;
		}
		if (clicked.is(DarkBlocks.GATE_KEYSTONE)) {
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
				useKeystone(server, sp, hit.getBlockPos(), stack);
			}
			return InteractionResult.SUCCESS;
		}
		// A Sötétségben a szokásos fényforrások kialszanak: le sem lehet rakni őket.
		if (isIn(level) && !player.isCreative() && stack.getItem() instanceof BlockItem blockItem) {
			BlockState placed = blockItem.getBlock().defaultBlockState();
			if (placed.getLightEmission() > 0 && !placed.is(LIGHTS)) {
				if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
					BlockPos at = hit.getBlockPos().relative(hit.getDirection());
					server.sendParticles(ParticleTypes.SMOKE, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
					WorldUtil.playTo(sp, SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.7F);
					Compat.actionBar(sp, Component.translatable("darkness.herobrine.light_dies").withStyle(ChatFormatting.DARK_GRAY));
				}
				return InteractionResult.FAIL;
			}
		}
		return InteractionResult.PASS;
	}

	private static void useKeystone(ServerLevel level, ServerPlayer player, BlockPos keystone, ItemStack stack) {
		if (!stack.is(DarkBlocks.DARKNESS_KEY)) {
			Compat.actionBar(player, Component.translatable("darkness.herobrine.needs_key").withStyle(ChatFormatting.GRAY));
			return;
		}
		HauntData data = HauntData.get(level.getServer());
		if (data.nullKills <= 0 && !data.nullBanished) {
			Compat.actionBar(player, Component.translatable("darkness.herobrine.gate_sealed").withStyle(ChatFormatting.DARK_PURPLE));
			WorldUtil.playTo(player, ModSounds.RUMBLE, 0.6F, 0.6F);
			return;
		}
		Direction.Axis axis = gateAxis(level, keystone);
		if (axis == null) return;
		if (fillPortal(level, keystone, axis)) {
			if (!player.isCreative()) stack.shrink(1);
			level.playSound(null, keystone, SoundEvents.END_PORTAL_SPAWN, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.6F);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, keystone.getX() + 0.5, keystone.getY() + 3, keystone.getZ() + 0.5, 120, 1.2, 2.0, 1.2, 0.05);
			Achievements.award(player, "ancient_gate");
		}
	}

	/** A kapu síkja: amerre a keret folytatódik a zárókő mellett. */
	static Direction.Axis gateAxis(Level level, BlockPos keystone) {
		if (level.getBlockState(keystone.east(2).above()).is(DarkBlocks.ANCIENT_GATE_FRAME)) return Direction.Axis.X;
		if (level.getBlockState(keystone.south(2).above()).is(DarkBlocks.ANCIENT_GATE_FRAME)) return Direction.Axis.Z;
		return null;
	}

	/** A 3x4-es nyílás kitöltése a kapu-hártyával. A zárókő a keret alsó közepe. */
	static boolean fillPortal(Level level, BlockPos keystone, Direction.Axis axis) {
		Direction side = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		boolean any = false;
		for (int u = -1; u <= 1; u++) {
			for (int v = 1; v <= 4; v++) {
				BlockPos pos = keystone.relative(side, u).above(v);
				BlockState state = level.getBlockState(pos);
				if (state.isAir() || state.is(DarkBlocks.DARKNESS_PORTAL)) {
					level.setBlock(pos, DarkBlocks.DARKNESS_PORTAL.defaultBlockState(), 3);
					any = true;
				}
			}
		}
		return any;
	}

	private static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		if (t % 2 == 0) NightstoneArmor.tick(server);
		if (t % 5 == 0) {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				portalTick(player);
			}
		}
		if (t % 20 == 0) {
			HauntData data = HauntData.get(server);
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				PlayerHaunt haunt = data.player(player.getUUID());
				DarknessMeter.tick(player, haunt);
				if (isIn(player.level())) {
					visitBiome(player, haunt);
					Shrines.tick(player);
				}
				if (isIn(player.level()) && (player.getMainHandItem().is(DarkBlocks.HOMEWARD_SHARD) || player.getOffhandItem().is(DarkBlocks.HOMEWARD_SHARD))) {
					homeward(player);
				}
			}
		}
	}

	private static void portalTick(ServerPlayer player) {
		UUID id = player.getUUID();
		boolean inside = !player.isSpectator() && (player.level().getBlockState(player.blockPosition()).is(DarkBlocks.DARKNESS_PORTAL)
				|| player.level().getBlockState(BlockPos.containing(player.getEyePosition())).is(DarkBlocks.DARKNESS_PORTAL));
		if (!inside) {
			PORTAL_TIME.remove(id);
			MUST_LEAVE.remove(id);
			return;
		}
		if (MUST_LEAVE.contains(id)) return;
		int time = PORTAL_TIME.merge(id, 1, Integer::sum);
		if (player.level() instanceof ServerLevel level && time % 2 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 12, 0.4, 0.8, 0.4, 0.02);
		}
		if (time >= (player.isCreative() ? 1 : 8)) {
			PORTAL_TIME.remove(id);
			MUST_LEAVE.add(id);
			travel(player);
		}
	}

	/** Átlépés a kapun: az Endből a Sötétségbe, onnan vissza az Endbe. */
	public static void travel(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		if (isIn(player.level())) {
			ServerLevel end = server.getLevel(Level.END);
			if (end == null) return;
			BlockPos to = haunt.hasGate ? new BlockPos(haunt.gateX, haunt.gateY, haunt.gateZ) : new BlockPos(100, 50, 0);
			Compat.teleport(player, end, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, player.getYRot(), player.getXRot());
			Achievements.award(player, "way_home");
			player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("darkness.herobrine.escaped").withStyle(ChatFormatting.GRAY)));
		} else {
			ServerLevel dark = server.getLevel(LEVEL);
			if (dark == null) return;
			if (player.level().dimension() == Level.END) {
				haunt.hasGate = true;
				haunt.gateX = player.getBlockX();
				haunt.gateY = player.getBlockY();
				haunt.gateZ = player.getBlockZ();
			}
			BlockPos to = arrival(dark, player.getBlockX(), player.getBlockZ());
			Compat.teleport(player, dark, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, player.getYRot(), player.getXRot());
			Achievements.award(player, "into_darkness");
			player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("darkness.herobrine.arrive").withStyle(ChatFormatting.DARK_GRAY)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("darkness.herobrine.arrive_sub").withStyle(ChatFormatting.GRAY)));
			if (!haunt.gotShard) {
				haunt.gotShard = true;
				if (!player.getInventory().add(new ItemStack(DarkBlocks.HOMEWARD_SHARD))) {
					Compat.drop(player, new ItemStack(DarkBlocks.HOMEWARD_SHARD));
				}
			}
			WorldUtil.playTo(player, ModSounds.DRONE, 0.8F, 0.5F);
		}
		HauntData.get(server).setDirty();
	}

	/** Érkezési pont a Sötétségben: a felszín, vagy ha nincs talaj, egy kis lebegő pihenő. */
	static BlockPos arrival(ServerLevel level, int x, int z) {
		level.getChunk(x >> 4, z >> 4);
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (top > Compat.minY(level) + 8) {
			BlockPos pos = new BlockPos(x, top, z);
			if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) return pos;
		}
		BlockPos center = new BlockPos(x, 100, z);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				level.setBlock(center.offset(dx, -1, dz), (Math.abs(dx) == 2 || Math.abs(dz) == 2 ? DarkBlocks.POLISHED_GLOOMSTONE : DarkBlocks.GLOOMSTONE_BRICKS).defaultBlockState(), 3);
				for (int h = 0; h < 3; h++) level.setBlock(center.offset(dx, h, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
			}
		}
		level.setBlock(center.offset(2, 0, 2), DarkBlocks.CHISELED_GLOOMSTONE.defaultBlockState(), 3);
		level.setBlock(center.offset(2, 1, 2), DarkBlocks.ANCIENT_LANTERN.defaultBlockState(), 3);
		return center;
	}

	/** A Visszaút-szilánk megmutatja a legközelebbi kijárati kapu irányát. */
	private static void homeward(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		UUID id = player.getUUID();
		long now = level.getGameTime();
		BlockPos exit = EXIT_CACHE.get(id);
		Long since = EXIT_CACHE_TIME.get(id);
		if (since == null || now - since > 20 * 30 || (exit != null && exit.distSqr(player.blockPosition()) < 32 * 32 && now - since > 100)) {
			exit = level.findNearestMapStructure(EXIT_GATES, player.blockPosition(), 64, false);
			if (exit == null) EXIT_CACHE.remove(id);
			else EXIT_CACHE.put(id, exit);
			EXIT_CACHE_TIME.put(id, now);
		}
		if (exit == null) {
			Compat.actionBar(player, Component.translatable("darkness.herobrine.shard_lost").withStyle(ChatFormatting.DARK_GRAY));
			return;
		}
		double dx = exit.getX() + 0.5 - player.getX();
		double dz = exit.getZ() + 0.5 - player.getZ();
		int distance = (int) Math.sqrt(dx * dx + dz * dz);
		Compat.actionBar(player, Component.translatable("darkness.herobrine.shard", distance, ShadowCompassItem.direction(dx, dz)).withStyle(ChatFormatting.AQUA));
	}

	public static final int BIOME_COUNT = 9;

	/** Új biom: a neve megjelenik, és ha mind a kilencet bejárta, achievement. */
	private static void visitBiome(ServerPlayer player, PlayerHaunt haunt) {
		player.level().getBiome(player.blockPosition()).unwrapKey().ifPresent(key -> {
			String id = key.identifier().getPath();
			if (!key.identifier().getNamespace().equals(HerobrineMod.MOD_ID) || !haunt.darkBiomes.add(id)) return;
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("biome.herobrine." + id).withStyle(ChatFormatting.GRAY)));
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			if (haunt.darkBiomes.size() >= BIOME_COUNT) Achievements.award(player, "darkness_explorer");
			HauntData.get(player.level().getServer()).setDirty();
		});
	}

	public static void forget(ServerPlayer player) {
		PORTAL_TIME.remove(player.getUUID());
		MUST_LEAVE.remove(player.getUUID());
		EXIT_CACHE.remove(player.getUUID());
		EXIT_CACHE_TIME.remove(player.getUUID());
	}

	/** Szerver leállásakor: a régi világ portál-, kijárat- és gyorsítótár-adatai ne szivárogjanak át egy másik világba. */
	public static void reset() {
		PORTAL_TIME.clear();
		MUST_LEAVE.clear();
		EXIT_CACHE.clear();
		EXIT_CACHE_TIME.clear();
	}

	private Darkness() {
	}
}
