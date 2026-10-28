package hu.kriwdi.herobrine.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Monumentális, több chunkon átívelő építmények (citadella, óriásszobrok, hidak, lépcsős templomok).
 * Az építmény egy "tervrajz": minden blokkjára egy függvény mondja meg, mi legyen ott. Minden chunk a saját részét építi.
 */
public final class MegaStructures {
	/** A tervrajz: a középponthoz képesti koordinátákra ad blokkot (null = hagyd úgy). */
	public interface Blueprint {
		int radius();

		int down();

		int up();

		BlockState at(int dx, int dy, int dz, long seed);

		/** Alap a tervrajz alatt: ebből tölt le a talajig (null = nincs alap). */
		default BlockState foundation(int dx, int dz, long seed) {
			return null;
		}

		/** Ládák, lények, különleges blokkok: csak a chunkon belül. */
		default void decorate(WorldGenLevel level, BlockPos origin, BoundingBox chunk, RandomSource random) {
		}

		/** A középpont magassága (alapból a felszín). */
		default int baseY(int surface) {
			return surface;
		}
	}

	public static final Map<String, Blueprint> BLUEPRINTS = new LinkedHashMap<>();
	public static StructureType<MegaStructure> TYPE;
	public static StructurePieceType PIECE;

	public static void register(String name, Blueprint blueprint) {
		BLUEPRINTS.put(name, blueprint);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, HerobrineMod.id("mega"), () -> MegaStructure.CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, HerobrineMod.id("mega_piece"), (StructurePieceType.ContextlessType) MegaPiece::new);
	}

	public static class MegaStructure extends Structure {
		public static final MapCodec<MegaStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
				Codec.STRING.fieldOf("blueprint").forGetter(s -> s.blueprint)).apply(i, MegaStructure::new));
		private final String blueprint;

		public MegaStructure(Structure.StructureSettings settings, String blueprint) {
			super(settings);
			this.blueprint = blueprint;
		}

		@Override
		protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
			Blueprint bp = BLUEPRINTS.get(blueprint);
			if (bp == null) return Optional.empty();
			ChunkPos chunk = context.chunkPos();
			int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
			ChunkGenerator generator = context.chunkGenerator();
			int surface = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
			if (surface < -40) return Optional.empty();
			BlockPos origin = new BlockPos(x, bp.baseY(surface), z);
			long seed = context.seed() ^ origin.asLong();
			return Optional.of(new Structure.GenerationStub(origin, builder -> {
				int r = bp.radius();
				for (int cx = (x - r) >> 4; cx <= (x + r) >> 4; cx++) {
					for (int cz = (z - r) >> 4; cz <= (z + r) >> 4; cz++) {
						builder.addPiece(new MegaPiece(blueprint, origin, seed, cx, cz, bp));
					}
				}
			}));
		}

		@Override
		public StructureType<?> type() {
			return TYPE;
		}
	}

	public static class MegaPiece extends StructurePiece {
		private final String blueprint;
		private final BlockPos origin;
		private final long seed;

		public MegaPiece(String blueprint, BlockPos origin, long seed, int cx, int cz, Blueprint bp) {
			super(PIECE, 0, new BoundingBox(cx << 4, origin.getY() - bp.down() - 40, cz << 4, (cx << 4) + 15, origin.getY() + bp.up(), (cz << 4) + 15));
			this.blueprint = blueprint;
			this.origin = origin;
			this.seed = seed;
		}

		public MegaPiece(CompoundTag tag) {
			super(PIECE, tag);
			this.blueprint = Compat.tagString(tag, "Blueprint");
			this.origin = new BlockPos(Compat.tagInt(tag, "OX"), Compat.tagInt(tag, "OY"), Compat.tagInt(tag, "OZ"));
			this.seed = ((long) Compat.tagInt(tag, "SeedHi") << 32) | (Compat.tagInt(tag, "SeedLo") & 0xFFFFFFFFL);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putString("Blueprint", blueprint);
			tag.putInt("OX", origin.getX());
			tag.putInt("OY", origin.getY());
			tag.putInt("OZ", origin.getZ());
			tag.putInt("SeedHi", (int) (seed >>> 32));
			tag.putInt("SeedLo", (int) seed);
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
				BoundingBox chunkBox, ChunkPos chunkPos, BlockPos reference) {
			Blueprint bp = BLUEPRINTS.get(blueprint);
			if (bp == null) return;
			BoundingBox box = this.getBoundingBox();
			place(level, bp, origin, seed, Math.max(box.minX(), chunkBox.minX()), Math.min(box.maxX(), chunkBox.maxX()),
					Math.max(box.minZ(), chunkBox.minZ()), Math.min(box.maxZ(), chunkBox.maxZ()), chunkBox);
		}
	}

	private static void place(WorldGenLevel level, Blueprint bp, BlockPos origin, long seed, int x0, int x1, int z0, int z1, BoundingBox chunkBox) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int rr = (bp.radius() + 1) * (bp.radius() + 1);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int dx = x - origin.getX(), dz = z - origin.getZ();
				if (dx * dx + dz * dz > rr) continue;
				for (int dy = -bp.down(); dy <= bp.up(); dy++) {
					BlockState state = bp.at(dx, dy, dz, seed);
					if (state == null) continue;
					pos.set(x, origin.getY() + dy, z);
					level.setBlock(pos, state, Block.UPDATE_CLIENTS);
				}
				BlockState found = bp.foundation(dx, dz, seed);
				if (found != null) {
					for (int y = origin.getY() - bp.down() - 1; y > origin.getY() - bp.down() - 40; y--) {
						pos.set(x, y, z);
						BlockState current = level.getBlockState(pos);
						if (!current.isAir() && current.getFluidState().isEmpty()) break;
						level.setBlock(pos, found, Block.UPDATE_CLIENTS);
					}
				}
			}
		}
		bp.decorate(level, origin, chunkBox, RandomSource.create(seed ^ (((long) chunkBox.minX()) << 32 | (chunkBox.minZ() & 0xFFFFFFFFL))));
	}

	/** Parancsból: az egész építményt egyszerre felhúzza (a chunkoknak már betöltve kell lenniük). */
	public static boolean build(WorldGenLevel level, BlockPos at, String name) {
		Blueprint bp = BLUEPRINTS.get(name);
		if (bp == null) return false;
		int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, at.getX(), at.getZ());
		BlockPos origin = new BlockPos(at.getX(), bp.baseY(surface), at.getZ());
		long seed = level.getSeed() ^ origin.asLong();
		int r = bp.radius();
		for (int cx = (origin.getX() - r) >> 4; cx <= (origin.getX() + r) >> 4; cx++) {
			for (int cz = (origin.getZ() - r) >> 4; cz <= (origin.getZ() + r) >> 4; cz++) {
				BoundingBox chunkBox = new BoundingBox(cx << 4, -128, cz << 4, (cx << 4) + 15, 512, (cz << 4) + 15);
				place(level, bp, origin, seed, chunkBox.minX(), chunkBox.maxX(), chunkBox.minZ(), chunkBox.maxZ(), chunkBox);
			}
		}
		return true;
	}

	private MegaStructures() {
	}
}
