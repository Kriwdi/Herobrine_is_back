package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

/**
 * Kibelezett falu: néha egy vanilla falu teljesen üres. Nincs egyetlen ágy, nincs egy lakó sem; az ajtók tárva,
 * a harang néma. Minden falut egyszer sorsolunk ki, még mielőtt a játékos odaérne (a falu kezdő chunkja alapján).
 */
public final class DismantledVillages {
	private static final float CHANCE = 0.07F;

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0 || !HerobrineConfig.get().worldChanges) return;
		ServerLevel level = server.overworld();
		HauntData data = HauntData.get(server);
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (ServerPlayer player : level.players()) {
			ChunkPos center = player.chunkPosition();
			for (int dx = -5; dx <= 5; dx++) {
				for (int dz = -5; dz <= 5; dz++) {
					int cx = center.x() + dx, cz = center.z() + dz;
					if (!level.hasChunk(cx, cz)) continue;
					for (var entry : level.getChunk(cx, cz).getAllStarts().entrySet()) {
						StructureStart start = entry.getValue();
						if (!start.isValid()) continue;
						var key = registry.getKey(entry.getKey());
						if (key == null || !key.getNamespace().equals("minecraft") || !key.getPath().startsWith("village_")) continue;
						long id = ChunkPos.pack(cx, cz);
						if (!data.checkedVillages.add(id)) continue;
						data.setDirty();
						if (level.getRandom().nextFloat() < CHANCE) dismantle(level, start.getBoundingBox());
					}
				}
			}
		}
	}

	private static void dismantle(ServerLevel level, BoundingBox box) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = box.minX(); x <= box.maxX(); x++) {
			for (int z = box.minZ(); z <= box.maxZ(); z++) {
				if (!level.hasChunk(x >> 4, z >> 4)) continue;
				for (int y = box.minY(); y <= box.maxY(); y++) {
					pos.set(x, y, z);
					BlockState state = level.getBlockState(pos);
					if (state.getBlock() instanceof BedBlock) {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
					} else if (state.is(Blocks.BELL)) {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
					} else if (state.hasProperty(net.minecraft.world.level.block.DoorBlock.OPEN)
							&& state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
						level.setBlock(pos, state.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true), Block.UPDATE_CLIENTS);
					} else if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(Blocks.LANTERN)) {
						if (level.getRandom().nextBoolean()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
					}
				}
			}
		}
		AABB area = AABB.of(box).inflate(8);
		for (Villager villager : level.getEntitiesOfClass(Villager.class, area)) villager.discard();
		for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class, area)) golem.discard();
	}

	private DismantledVillages() {
	}
}
