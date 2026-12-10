package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A Régi Világ: alpha-stílusú dimenzió, ahonnan Herobrine származik. Rossz a fény, sűrű a köd,
 * nincsenek mobok, csak ő. Bejárat: a Régi Csákánnyal az oltár netherrackjére kattintva, éjjel.
 * Kijárat: az érkezési oltár netherrackje. Valahol a ködben áll az első háza.
 */
public final class OldWorld {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(OldWorld::reset);
	}

	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, HerobrineMod.id("old_world"));
	private static final BlockPos HOUSE = new BlockPos(168, 0, -136);
	private static final Map<UUID, Long> LAST_SIGHT = new HashMap<>();

	private OldWorld() {
	}

	public static boolean isIn(Level level) {
		return level.dimension() == LEVEL;
	}

	public static void reset() {
		LAST_SIGHT.clear();
	}

	public static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
		if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		if (isIn(level)) {
			if (level.getBlockState(pos).is(Blocks.NETHERRACK) && pos.closerThan(arrival(level), 4)) {
				leave(sp);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}
		if (!player.getItemInHand(hand).is(ModItems.OLD_PICKAXE) || !Altar.isAltar(level, pos)) return InteractionResult.PASS;
		if (!Compat.isDark(level)) {
			Compat.actionBar(sp, Component.translatable("oldworld.herobrine.day").withStyle(ChatFormatting.GRAY));
			return InteractionResult.FAIL;
		}
		enter(sp, pos.above());
		return InteractionResult.SUCCESS;
	}

	public static void enter(ServerPlayer player, BlockPos from) {
		MinecraftServer server = player.level().getServer();
		ServerLevel old = server.getLevel(LEVEL);
		if (old == null || isIn(player.level())) return;
		PlayerHaunt haunt = HauntData.get(server).player(player.getUUID());
		haunt.oldFrom = Compat.dimId(player.level());
		haunt.oldX = from.getX();
		haunt.oldY = from.getY();
		haunt.oldZ = from.getZ();
		HauntData.get(server).setDirty();
		ensureBuilt(old);
		BlockPos at = arrival(old).south(2);
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
		Compat.teleport(player, old, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180F, 0F);
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("oldworld.herobrine.title").withStyle(ChatFormatting.GRAY)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("oldworld.herobrine.subtitle").withStyle(ChatFormatting.DARK_GRAY)));
		WorldUtil.playTo(player, ModSounds.DRONE, 0.8F, 0.7F);
		Achievements.award(player, "old_world");
		Chronicle.note(player, "old_world", null, true);
		LAST_SIGHT.put(player.getUUID(), (long) server.getTickCount());
	}

	public static void leave(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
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
		BlockPos stand = WorldUtil.findGround(back, to.getX(), to.getY() + 2, to.getZ(), 8);
		if (stand == null) stand = to;
		Compat.teleport(player, back, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, player.getYRot(), 0F);
		WorldUtil.playTo(player, ModSounds.VANISH, 0.8F, 0.8F);
	}

	/** Aki a Régi Világban jelentkezik be, de nincs hová visszatérnie (pl. törölt adat), annak is van kiút: az oltár. */
	public static BlockPos arrival(ServerLevel level) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
		return new BlockPos(0, Math.max(y, 64), 0);
	}

	/** Másodpercenként: Herobrine meg-megjelenik a ködben. */
	public static void tick(MinecraftServer server) {
		ServerLevel level = server.getLevel(LEVEL);
		if (level == null || level.players().isEmpty()) return;
		long now = server.getTickCount();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			long last = LAST_SIGHT.getOrDefault(player.getUUID(), 0L);
			if (now - last > 20L * 35 && HauntDirector.getActive(server) == null && player.getRandom().nextInt(4) == 0) {
				if (HauntDirector.appear(level, player, Phase.WATCHING, player.getRandom())) LAST_SIGHT.put(player.getUUID(), now);
			}
			if (player.blockPosition().closerThan(house(level), 7)) {
				if (Achievements.has(player, "first_house")) continue;
				Achievements.award(player, "first_house");
				Chronicle.note(player, "first_house", null, true);
				Compat.actionBar(player, Component.translatable("oldworld.herobrine.house").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			}
		}
	}

	private static BlockPos house(ServerLevel level) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HOUSE.getX(), HOUSE.getZ());
		return new BlockPos(HOUSE.getX(), y, HOUSE.getZ());
	}

	private static void ensureBuilt(ServerLevel level) {
		HauntData data = HauntData.get(level.getServer());
		if (data.oldWorldBuilt) return;
		level.getChunk(0, 0);
		BlockPos a = arrival(level);
		// Mohás kő emelvény, rajta a klasszikus oltár, örök tűzzel.
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				level.setBlock(a.offset(dx, -1, dz), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 3);
				for (int dy = 0; dy < 4; dy++) level.setBlock(a.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
			}
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				level.setBlock(a.offset(dx, 0, dz), dx == 0 && dz == 0 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState(), 3);
			}
		}
		level.setBlock(a.above(), Blocks.FIRE.defaultBlockState(), 3);
		for (Direction d : Direction.Plane.HORIZONTAL) level.setBlock(a.relative(d, 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 3);
		buildHouse(level);
		data.oldWorldBuilt = true;
		data.setDirty();
	}

	/** Herobrine első háza: kis kő- és deszkaház, egy ágy, egy láda, egy tábla. */
	private static void buildHouse(ServerLevel level) {
		level.getChunk(HOUSE.getX() >> 4, HOUSE.getZ() >> 4);
		BlockPos o = house(level);
		BlockState wall = Blocks.COBBLESTONE.defaultBlockState(), plank = Blocks.OAK_PLANKS.defaultBlockState();
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				level.setBlock(o.offset(dx, -1, dz), plank, 3);
				for (int dy = 0; dy <= 3; dy++) {
					BlockState s = dy == 3 ? plank : edge ? (dy == 1 && (dx == 0 || dz == 0) ? Blocks.GLASS.defaultBlockState() : wall) : Blocks.AIR.defaultBlockState();
					level.setBlock(o.offset(dx, dy, dz), s, 3);
				}
			}
		}
		// Ajtónyílás délen.
		level.setBlock(o.offset(0, 0, 3), Blocks.AIR.defaultBlockState(), 3);
		level.setBlock(o.offset(0, 1, 3), Blocks.AIR.defaultBlockState(), 3);
		level.setBlock(o.offset(-2, 0, -2), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
		level.setBlock(o.offset(-2, 0, 0), Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST), 3);
		level.setBlock(o.offset(2, 2, 0), Blocks.WALL_TORCH.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST), 3);
		BlockPos chestPos = o.offset(2, 0, -2);
		level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
		if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
			chest.setItem(4, Books.book("Az első világ", "?", "oldworld.herobrine.book", 4));
			chest.setItem(10, new ItemStack(ModItems.LOST_PAGE));
			chest.setItem(13, new ItemStack(Items.APPLE, 3));
			chest.setItem(16, new ItemStack(Items.STONE_PICKAXE));
		}
		BlockPos signPos = o.offset(0, 2, -2);
		level.setBlock(signPos, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), 3);
		Compat.writeSign(level, signPos, new Component[]{Component.literal(""), Component.translatable("oldworld.herobrine.sign.1"),
				Component.translatable("oldworld.herobrine.sign.2"), Component.literal("")});
	}

	/** Bejelentkezéskor: ha valaki itt ragadt (pl. a mod frissült), marad, az oltár kivezeti. */
	public static void onJoin(ServerPlayer player) {
		if (isIn(player.level())) LAST_SIGHT.put(player.getUUID(), (long) player.level().getServer().getTickCount());
	}
}
