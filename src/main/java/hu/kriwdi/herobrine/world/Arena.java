package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.haunt.HauntData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Herobrine szentélye: a boss aréna a Netherben. Az Elfeledett térkép jelöli ki a helyét,
 * és akkor épül fel, amikor egy játékos a közelébe ér.
 */
public final class Arena {
	public static final int FLOOR_RADIUS = 18;
	private static final int CLEAR_RADIUS = 20;
	private static final int SEAL_RADIUS = 22;
	private static final int HEIGHT = 18;

	/** Hely kijelölése a játékostól 500-900 blokkra. */
	public static void chooseLocation(ServerPlayer player, HauntData data) {
		RandomSource random = player.getRandom();
		double angle = random.nextDouble() * Math.PI * 2;
		double dist = 500 + random.nextDouble() * 400;
		data.arenaX = (int) (player.getX() + Math.cos(angle) * dist);
		data.arenaZ = (int) (player.getZ() + Math.sin(angle) * dist);
		data.arenaY = 64;
		data.hasArena = true;
		data.arenaBuilt = false;
		data.setDirty();
	}

	public static BlockPos center(HauntData data) {
		return new BlockPos(data.arenaX, data.arenaY, data.arenaZ);
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) return;
		HauntData data = HauntData.get(server);
		if (!data.hasArena || data.arenaBuilt) return;
		ServerLevel nether = server.getLevel(Level.NETHER);
		if (nether == null) return;
		for (ServerPlayer player : nether.players()) {
			double dx = player.getX() - data.arenaX;
			double dz = player.getZ() - data.arenaZ;
			if (dx * dx + dz * dz > 72 * 72) continue;
			if (!areaLoaded(nether, data.arenaX, data.arenaZ)) return;
			int y = findFloor(nether, data.arenaX, data.arenaZ);
			build(nether, new BlockPos(data.arenaX, y, data.arenaZ), nether.getRandom());
			data.arenaY = y;
			data.arenaBuilt = true;
			data.setDirty();
			hu.kriwdi.herobrine.haunt.Achievements.award(player, "sanctum");
			return;
		}
	}

	private static boolean areaLoaded(ServerLevel level, int x, int z) {
		for (int dx = -SEAL_RADIUS; dx <= SEAL_RADIUS; dx += 16) {
			for (int dz = -SEAL_RADIUS; dz <= SEAL_RADIUS; dz += 16) {
				if (!level.hasChunk((x + dx) >> 4, (z + dz) >> 4)) return false;
			}
		}
		return level.hasChunk((x + SEAL_RADIUS) >> 4, (z + SEAL_RADIUS) >> 4);
	}

	/** Alkalmas padlómagasság (szilárd talaj, fölötte levegő), különben 70. */
	private static int findFloor(ServerLevel level, int x, int z) {
		for (int y = 96; y >= 36; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			if (level.getBlockState(pos.below()).isSolidRender() && level.isEmptyBlock(pos)
					&& level.isEmptyBlock(pos.above(3))) {
				return y;
			}
		}
		return 70;
	}

	public static void build(ServerLevel level, BlockPos center, RandomSource random) {
		int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState seal = Blocks.BLACKSTONE.defaultBlockState();
		BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
		BlockState netherBricks = Blocks.NETHER_BRICKS.defaultBlockState();

		// 1) Tér kitisztítása, padló, és a láva elzárása a szélein
		for (int dx = -SEAL_RADIUS; dx <= SEAL_RADIUS; dx++) {
			for (int dz = -SEAL_RADIUS; dz <= SEAL_RADIUS; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > SEAL_RADIUS + 0.5) continue;
				for (int dy = -3; dy <= HEIGHT + 3; dy++) {
					BlockPos pos = center.offset(dx, dy, dz);
					if (dist <= FLOOR_RADIUS && dy == -1) {
						float roll = random.nextFloat();
						level.setBlock(pos, roll < 0.2F ? cracked : roll < 0.23F ? gilded : bricks, flags);
					} else if (dist <= FLOOR_RADIUS && dy < -1) {
						level.setBlock(pos, seal, flags);
					} else if (dist <= CLEAR_RADIUS && dy >= 0 && dy <= HEIGHT) {
						level.setBlock(pos, air, flags);
					} else if (!level.getFluidState(pos).isEmpty()) {
						level.setBlock(pos, seal, flags);
					}
				}
			}
		}
		// 2) Tartóoszlopok a padló alatt
		for (int i = 0; i < 9; i++) {
			BlockPos top = i == 8 ? center.below(4)
					: center.offset((int) Math.round(Math.cos(i * Math.PI / 4) * 12), -4, (int) Math.round(Math.sin(i * Math.PI / 4) * 12));
			for (int d = 0; d < 48; d++) {
				BlockPos pos = top.below(d);
				if (pos.getY() <= level.getMinY() + 1) break;
				BlockState state = level.getBlockState(pos);
				if (d > 0 && state.isSolidRender()) break;
				level.setBlock(pos, netherBricks, flags);
			}
		}
		// 3) Fal és oromzat
		for (int dx = -CLEAR_RADIUS; dx <= CLEAR_RADIUS; dx++) {
			for (int dz = -CLEAR_RADIUS; dz <= CLEAR_RADIUS; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist < FLOOR_RADIUS - 0.5 || dist > FLOOR_RADIUS + 0.5) continue;
				for (int dy = 0; dy <= 2; dy++) {
					level.setBlock(center.offset(dx, dy, dz), random.nextFloat() < 0.15F ? cracked : bricks, flags);
				}
				if ((dx + dz) % 2 == 0) {
					level.setBlock(center.offset(dx, 3, dz), bricks, flags);
				}
			}
		}
		// 4) Oszlopok fénnyel
		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4 + Math.PI / 8;
			BlockPos base = center.offset((int) Math.round(Math.cos(angle) * 15), 0, (int) Math.round(Math.sin(angle) * 15));
			for (int dy = 0; dy < 7; dy++) {
				level.setBlock(base.above(dy), dy == 5 ? Blocks.GOLD_BLOCK.defaultBlockState() : netherBricks, flags);
			}
			level.setBlock(base.above(7), Blocks.SOUL_LANTERN.defaultBlockState(), flags);
		}
		// 5) Lélektűz foltok
		for (int i = 0; i < 6; i++) {
			double angle = i * Math.PI / 3;
			BlockPos spot = center.offset((int) Math.round(Math.cos(angle) * 11), -1, (int) Math.round(Math.sin(angle) * 11));
			level.setBlock(spot, Blocks.SOUL_SOIL.defaultBlockState(), flags);
			level.setBlock(spot.above(), Blocks.SOUL_FIRE.defaultBlockState(), flags);
		}
		// 6) Emelvény és az idéző oltár középen (még nem ég)
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				level.setBlock(center.offset(dx, -1, dz), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), flags);
			}
		}
		level.setBlock(center, Blocks.NETHERRACK.defaultBlockState(), flags);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				level.setBlock(center.offset(dx, 0, dz), Blocks.GOLD_BLOCK.defaultBlockState(), flags);
			}
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			level.setBlock(center.relative(dir, 2), Blocks.REDSTONE_TORCH.defaultBlockState(), flags);
		}
		BlockPos signPos = center.south(4);
		level.setBlock(signPos, Blocks.CRIMSON_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 8), Block.UPDATE_ALL);
		if (level.getBlockEntity(signPos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
			var style = net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.network.chat.TextColor.fromRgb(0x8B0000));
			var text = net.minecraft.world.level.block.entity.SignText.EMPTY.asMutable()
					.setLine(1, net.minecraft.network.chat.Component.translatable("sign.herobrine_visszateres.arena.1").withStyle(style))
					.setLine(2, net.minecraft.network.chat.Component.translatable("sign.herobrine_visszateres.arena.2").withStyle(style)).asImmutable();
			sign.setText(text, net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
			sign.setWaxed(true);
		}
	}

	private Arena() {
	}
}
