package hu.kriwdi.herobrine.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Biom-változatok a struktúrákhoz: ugyanaz a felépítés, de a helyi anyagokból.
 * Generálás előtt pillanatképet készítünk a területről, utána csak a struktúra által lerakott blokkokat cseréljük
 * (a táj érintetlen marad). Változatok: száraz (homokkő / vörös homokkő), hideg (lucfenyő + hó),
 * nedves (mohás kő, mangrove vagy dzsungelfa), sötét (sötét tölgy) és mély (mélypala, 0 alatt).
 */
public final class Palettes {
	public enum Palette { DEFAULT, DESERT, BADLANDS, COLD, SWAMP, JUNGLE, DARK, DEEP }

	/** Ezekre a struktúrákra érvényes (a Null-, End-, Nether- és boss-építmények saját, kötött anyagúak). */
	public static final Set<String> VARIANT = Set.of("shrine", "cross", "watchtower", "village", "graveyard", "obelisk",
			"temple", "camp", "well", "twisted_village", "chamber", "haunted_mine", "sunken_shrine");

	public static Palette pick(WorldGenLevel level, BlockPos origin) {
		if (origin.getY() < 0) return Palette.DEEP;
		Holder<Biome> biome = level.getBiome(origin);
		if (biome.is(BiomeTags.IS_BADLANDS)) return Palette.BADLANDS;
		if (biome.is(Biomes.DESERT)) return Palette.DESERT;
		if (biome.is(BiomeTags.IS_JUNGLE)) return Palette.JUNGLE;
		if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return Palette.SWAMP;
		if (biome.is(Biomes.DARK_FOREST) || biome.is(Biomes.PALE_GARDEN)) return Palette.DARK;
		if (biome.value().coldEnoughToSnow(origin, level.getSeaLevel())) return Palette.COLD;
		return Palette.DEFAULT;
	}

	/** A terület állapota generálás előtt. */
	public static BlockState[] snapshot(WorldGenLevel level, BoundingBox box) {
		BlockState[] states = new BlockState[box.getXSpan() * box.getYSpan() * box.getZSpan()];
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int i = 0;
		for (int y = box.minY(); y <= box.maxY(); y++)
			for (int z = box.minZ(); z <= box.maxZ(); z++)
				for (int x = box.minX(); x <= box.maxX(); x++)
					states[i++] = level.getBlockState(pos.set(x, y, z));
		return states;
	}

	/** A változott blokkokat a paletta szerint cseréli; hidegben havat szór a tetejükre. */
	public static void apply(WorldGenLevel level, BoundingBox box, BlockState[] before, Palette palette, RandomSource random) {
		if (palette == Palette.DEFAULT) return;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int i = 0;
		for (int y = box.minY(); y <= box.maxY(); y++)
			for (int z = box.minZ(); z <= box.maxZ(); z++)
				for (int x = box.minX(); x <= box.maxX(); x++) {
					BlockState was = before[i++];
					pos.set(x, y, z);
					BlockState now = level.getBlockState(pos);
					if (now == was || now.isAir()) continue;
					BlockState swapped = swap(now, palette, random);
					if (swapped != now) level.setBlock(pos, swapped, Block.UPDATE_CLIENTS);
					if (palette == Palette.COLD && random.nextInt(3) > 0) {
						BlockPos up = pos.above();
						if (up.getY() <= box.maxY() && level.getBlockState(up).isAir() && swapped.isFaceSturdy(level, pos, net.minecraft.core.Direction.UP)
								&& level.canSeeSkyFromBelowWater(up)) {
							level.setBlock(up, Blocks.SNOW.defaultBlockState(), Block.UPDATE_CLIENTS);
						}
					}
				}
	}

	private static final Map<Palette, Map<String, String>> STONE = new HashMap<>();

	static {
		Map<String, String> sand = new HashMap<>();
		sand.put("stone_bricks", "cut_sandstone");
		sand.put("mossy_stone_bricks", "chiseled_sandstone");
		sand.put("cracked_stone_bricks", "sandstone");
		sand.put("chiseled_stone_bricks", "chiseled_sandstone");
		sand.put("stone_brick_stairs", "sandstone_stairs");
		sand.put("stone_brick_slab", "sandstone_slab");
		sand.put("stone_brick_wall", "sandstone_wall");
		sand.put("mossy_stone_brick_stairs", "sandstone_stairs");
		sand.put("mossy_stone_brick_slab", "sandstone_slab");
		sand.put("mossy_stone_brick_wall", "sandstone_wall");
		sand.put("cobblestone", "sandstone");
		sand.put("mossy_cobblestone", "smooth_sandstone");
		sand.put("cobblestone_stairs", "sandstone_stairs");
		sand.put("cobblestone_slab", "sandstone_slab");
		sand.put("cobblestone_wall", "sandstone_wall");
		sand.put("mossy_cobblestone_stairs", "sandstone_stairs");
		sand.put("mossy_cobblestone_slab", "sandstone_slab");
		sand.put("mossy_cobblestone_wall", "sandstone_wall");
		sand.put("stone", "smooth_sandstone");
		sand.put("dirt_path", "sand");
		sand.put("gravel", "sand");
		STONE.put(Palette.DESERT, sand);
		Map<String, String> red = new HashMap<>();
		sand.forEach((k, v) -> red.put(k, v.contains("sandstone") ? v.replace("sandstone", "red_sandstone") : v.equals("sand") ? "red_sand" : v));
		STONE.put(Palette.BADLANDS, red);

		Map<String, String> moss = new HashMap<>();
		moss.put("stone_bricks", "mossy_stone_bricks");
		moss.put("stone_brick_stairs", "mossy_stone_brick_stairs");
		moss.put("stone_brick_slab", "mossy_stone_brick_slab");
		moss.put("stone_brick_wall", "mossy_stone_brick_wall");
		moss.put("cobblestone", "mossy_cobblestone");
		moss.put("cobblestone_stairs", "mossy_cobblestone_stairs");
		moss.put("cobblestone_slab", "mossy_cobblestone_slab");
		moss.put("cobblestone_wall", "mossy_cobblestone_wall");
		moss.put("dirt_path", "mud");
		STONE.put(Palette.SWAMP, moss);
		STONE.put(Palette.JUNGLE, moss);

		Map<String, String> deep = new HashMap<>();
		deep.put("stone_bricks", "deepslate_bricks");
		deep.put("mossy_stone_bricks", "deepslate_tiles");
		deep.put("cracked_stone_bricks", "cracked_deepslate_bricks");
		deep.put("chiseled_stone_bricks", "chiseled_deepslate");
		deep.put("stone_brick_stairs", "deepslate_brick_stairs");
		deep.put("stone_brick_slab", "deepslate_brick_slab");
		deep.put("stone_brick_wall", "deepslate_brick_wall");
		deep.put("mossy_stone_brick_stairs", "deepslate_tile_stairs");
		deep.put("mossy_stone_brick_slab", "deepslate_tile_slab");
		deep.put("mossy_stone_brick_wall", "deepslate_tile_wall");
		deep.put("cobblestone", "cobbled_deepslate");
		deep.put("mossy_cobblestone", "cobbled_deepslate");
		deep.put("cobblestone_stairs", "cobbled_deepslate_stairs");
		deep.put("cobblestone_slab", "cobbled_deepslate_slab");
		deep.put("cobblestone_wall", "cobbled_deepslate_wall");
		deep.put("stone", "deepslate");
		STONE.put(Palette.DEEP, deep);
		Map<String, String> dark = new HashMap<>();
		dark.put("stone_bricks", "stone_bricks");
		dark.put("cobblestone", "mossy_cobblestone");
		STONE.put(Palette.DARK, dark);
	}

	private static String wood(Palette palette) {
		return switch (palette) {
			case DESERT -> "birch";
			case BADLANDS -> "acacia";
			case COLD -> "spruce";
			case SWAMP -> "mangrove";
			case JUNGLE -> "jungle";
			case DARK -> "dark_oak";
			case DEEP -> "spruce";
			default -> null;
		};
	}

	private static BlockState swap(BlockState state, Palette palette, RandomSource random) {
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		if (!"minecraft".equals(id.getNamespace())) return state;
		String path = id.getPath();
		String target = null;
		Map<String, String> stones = STONE.get(palette);
		if (stones != null && stones.containsKey(path)) {
			// Nedves biomban nem minden kő mohásodik be: a régi foltos hatás megmarad.
			if ((palette == Palette.SWAMP || palette == Palette.JUNGLE) && random.nextInt(3) == 0) return state;
			target = stones.get(path);
		} else {
			String wood = wood(palette);
			if (wood != null) {
				if (path.startsWith("oak_") || path.startsWith("stripped_oak_")) target = path.replaceFirst("oak_", wood + "_");
				else if (palette != Palette.COLD && palette != Palette.DEEP && (path.startsWith("spruce_") || path.startsWith("stripped_spruce_")))
					target = path.replaceFirst("spruce_", wood + "_");
			}
		}
		if (target == null || target.equals(path)) return state;
		Block block = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(target));
		if (block == Blocks.AIR) return state;
		BlockState result = block.withPropertiesOf(state);
		if (result.hasProperty(BlockStateProperties.WATERLOGGED) && state.hasProperty(BlockStateProperties.WATERLOGGED)) {
			result = result.setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED));
		}
		return result;
	}

	private Palettes() {
	}
}
