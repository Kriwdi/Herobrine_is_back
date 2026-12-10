package hu.kriwdi.herobrine.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Map;
import java.util.Optional;

/**
 * A Herobrine-struktúrák valódi struktúraként (így a /locate structure is megtalálja őket, és a térkép-modok is látják).
 * Egyetlen darabból állnak, amely a középső chunk feldolgozásakor a meglévő kódból épített featuret rakja le.
 */
public final class HeroStructures {
	public enum Mode { SURFACE, OCEAN, UNDERGROUND, NETHER }

	/** Struktúra -> elhelyezési mód. A gyakoriságot a data/.../worldgen/structure_set fájlok adják. */
	public static final Map<String, Mode> MODES = Map.ofEntries(
			Map.entry("shrine", Mode.SURFACE), Map.entry("cross", Mode.SURFACE), Map.entry("watchtower", Mode.SURFACE),
			Map.entry("village", Mode.SURFACE), Map.entry("chamber", Mode.UNDERGROUND), Map.entry("graveyard", Mode.SURFACE),
			Map.entry("obelisk", Mode.SURFACE), Map.entry("haunted_mine", Mode.UNDERGROUND), Map.entry("temple", Mode.SURFACE),
			Map.entry("camp", Mode.SURFACE), Map.entry("well", Mode.SURFACE), Map.entry("sunken_shrine", Mode.OCEAN),
			Map.entry("soul_prison", Mode.NETHER), Map.entry("nether_tower", Mode.NETHER), Map.entry("nether_altar", Mode.NETHER),
			Map.entry("sacrifice_circle", Mode.NETHER), Map.entry("skull", Mode.NETHER),
			Map.entry("null_monolith", Mode.SURFACE), Map.entry("broken_chunk", Mode.SURFACE), Map.entry("void_temple", Mode.SURFACE),
			Map.entry("ancient_gate", Mode.SURFACE), Map.entry("exit_gate", Mode.SURFACE), Map.entry("twisted_village", Mode.SURFACE), Map.entry("labyrinth", Mode.UNDERGROUND),
			Map.entry("shrine_ash_shepherd", Mode.SURFACE), Map.entry("shrine_thousand_eyed", Mode.SURFACE), Map.entry("shrine_glass_colossus", Mode.SURFACE), Map.entry("shrine_beating_heart", Mode.SURFACE), Map.entry("shrine_last_king", Mode.SURFACE), Map.entry("shrine_bone_worm", Mode.SURFACE), Map.entry("shrine_abyssal", Mode.SURFACE), Map.entry("shrine_silent_one", Mode.SURFACE));

	public static StructureType<HeroStructure> TYPE;
	public static StructurePieceType PIECE;

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, HerobrineMod.id("hero"), () -> HeroStructure.CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, HerobrineMod.id("hero_piece"), (StructurePieceType.ContextlessType) HeroPiece::new);
	}

	public static class HeroStructure extends Structure {
		public static final MapCodec<HeroStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
				Codec.STRING.fieldOf("feature").forGetter(s -> s.feature)).apply(i, HeroStructure::new));
		private final String feature;

		public HeroStructure(Structure.StructureSettings settings, String feature) {
			super(settings);
			this.feature = feature;
		}

		@Override
		protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
			HerobrineConfig config = HerobrineConfig.get();
			if (context.random().nextFloat() >= config.structureFrequency) return Optional.empty();
			ChunkPos chunk = context.chunkPos();
			int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
			Mode mode = MODES.getOrDefault(feature, Mode.SURFACE);
			if (mode != Mode.NETHER && (double) x * x + (double) z * z < (double) config.structureSpawnDistance * config.structureSpawnDistance) {
				return Optional.empty();
			}
			ChunkGenerator generator = context.chunkGenerator();
			int y = switch (mode) {
				case SURFACE -> generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()) + 1;
				case OCEAN -> generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState()) + 1;
				case UNDERGROUND -> -30 + context.random().nextInt(50);
				case NETHER -> 64;
			};
			if (mode == Mode.SURFACE || mode == Mode.OCEAN) {
				// Csak valódi talajra (az Endben a semmi fölé ne kerüljön, mert ott a /locate üres helyre mutatna).
				int floor = generator.getMinY() + 4;
				if (y <= floor) return Optional.empty();
				int solid = 0;
				for (int[] d : new int[][]{{-7, -7}, {7, -7}, {-7, 7}, {7, 7}}) {
					int h = generator.getFirstOccupiedHeight(x + d[0], z + d[1], mode == Mode.OCEAN ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG,
							context.heightAccessor(), context.randomState());
					if (h > floor && Math.abs(h + 1 - y) <= 14) solid++;
				}
				if (solid < 3) return Optional.empty();
			}
			BlockPos pos = new BlockPos(x, y, z);
			return Optional.of(new Structure.GenerationStub(pos, builder -> builder.addPiece(new HeroPiece(feature, pos, mode))));
		}

		@Override
		public StructureType<?> type() {
			return TYPE;
		}
	}

	public static class HeroPiece extends StructurePiece {
		private final String feature;
		private final BlockPos origin;

		public HeroPiece(String feature, BlockPos origin, Mode mode) {
			super(PIECE, 0, box(origin, mode));
			this.feature = feature;
			this.origin = origin;
		}

		public HeroPiece(CompoundTag tag) {
			super(PIECE, tag);
			this.feature = Compat.tagString(tag, "Feature");
			this.origin = new BlockPos(Compat.tagInt(tag, "OX"), Compat.tagInt(tag, "OY"), Compat.tagInt(tag, "OZ"));
		}

		private static BoundingBox box(BlockPos o, Mode mode) {
			int lo = mode == Mode.NETHER ? 30 - o.getY() : mode == Mode.UNDERGROUND ? 24 : 6;
			int hi = mode == Mode.NETHER ? 110 - o.getY() : mode == Mode.UNDERGROUND ? 24 : 40;
			return new BoundingBox(o.getX() - 15, o.getY() - lo, o.getZ() - 15, o.getX() + 15, o.getY() + hi, o.getZ() + 15);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putString("Feature", feature);
			tag.putInt("OX", origin.getX());
			tag.putInt("OY", origin.getY());
			tag.putInt("OZ", origin.getZ());
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
				BoundingBox chunkBox, ChunkPos chunkPos, BlockPos reference) {
			if (origin.getX() >> 4 != chunkPos.getMiddleBlockX() >> 4 || origin.getZ() >> 4 != chunkPos.getMiddleBlockZ() >> 4) return;
			HeroFeature hero = ModFeatures.ALL.get(feature);
			if (hero == null) return;
			RandomSource r = RandomSource.create(level.getSeed() ^ origin.asLong() ^ feature.hashCode());
			Mode mode = MODES.getOrDefault(feature, Mode.SURFACE);
			if (mode == Mode.NETHER || mode == Mode.UNDERGROUND) {
				for (int i = 0; i < 10; i++) {
					int y = mode == Mode.NETHER ? 34 + r.nextInt(66) : (i == 0 ? origin.getY() : -40 + r.nextInt(70));
					BlockPos at = new BlockPos(origin.getX(), y, origin.getZ());
					if (generateVaried(level, hero, at, r)) return;
				}
			} else {
				generateVaried(level, hero, origin, r);
			}
		}
	}

	/** Generálás biom-változattal (lásd Palettes): a lerakott blokkokat a helyi anyagokra cseréli. */
	private static boolean generateVaried(WorldGenLevel level, HeroFeature hero, BlockPos at, RandomSource r) {
		String name = ModFeatures.ALL.entrySet().stream().filter(e -> e.getValue() == hero).map(Map.Entry::getKey).findFirst().orElse("");
		if (!Palettes.VARIANT.contains(name)) return hero.generate(level, at, r);
		Palettes.Palette palette = Palettes.pick(level, at);
		int minY = Math.max(level.getMinY(), at.getY() - 20), maxY = Math.min(level.getMaxY(), at.getY() + 36);
		BoundingBox area = new BoundingBox(at.getX() - 20, minY, at.getZ() - 20, at.getX() + 20, maxY, at.getZ() + 20);
		Palettes.Palette p = palette;
		net.minecraft.world.level.block.state.BlockState[] before = Palettes.snapshot(level, area);
		boolean placed = hero.generate(level, at, r);
		if (placed) {
			RandomSource rr = RandomSource.create(r.nextLong());
			Palettes.apply(level, area, before, p, rr);
			Palettes.weather(level, area, before, p, rr);
		}
		return placed;
	}

	private HeroStructures() {
	}
}
