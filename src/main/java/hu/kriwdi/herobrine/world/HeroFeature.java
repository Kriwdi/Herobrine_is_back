package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Books;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.chunk.ChunkGenerator;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Közös alap a Herobrine struktúrákhoz. Kódból generálódnak, így bármilyen
 * (modolt) biomban működnek, amit a játék overworld vagy nether biomnak jelöl.
 * Egy struktúra legfeljebb ~15 blokkra nyúlik a középponttól (a generálási határon belül).
 */
public abstract class HeroFeature implements Feature {
	private final MapCodec<HeroFeature> codec = MapCodec.unit(this);

	@Override
	public MapCodec<? extends Feature> codec() {
		return codec;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		hu.kriwdi.herobrine.config.HerobrineConfig config = hu.kriwdi.herobrine.config.HerobrineConfig.get();
		if (!isTerrain() && random.nextFloat() >= config.structureFrequency) {
			return false;
		}
		// A kezdőpont körül nincs Herobrine-struktúra: a kezdés ne legyen ingyen kincs.
		if (!ignoresSpawnDistance() && !isTerrain() && level.getLevel().dimension() == net.minecraft.world.level.Level.OVERWORLD) {
			BlockPos spawn = level.getLevelData().getRespawnData().pos();
			double dx = origin.getX() - spawn.getX();
			double dz = origin.getZ() - spawn.getZ();
			int min = config.structureSpawnDistance;
			if (dx * dx + dz * dz < (double) min * min) {
				return false;
			}
		}
		boolean placed = generate(level, origin, random);
		if (placed && SMOKETEST) {
			HerobrineMod.LOGGER.info("[SMOKETEST] generated {} at {}", getClass().getSimpleName(), origin);
		}
		return placed;
	}

	private static final boolean SMOKETEST = Boolean.getBoolean("herobrine.smoketest");

	public abstract boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random);

	/** Biom-talaj/növényzet: mindig lefut (nem struktúra). */
	protected boolean isTerrain() {
		return false;
	}

	/** Igaz, ha a struktúra a kezdőpont közelében is megjelenhet (pl. a loot nélküli templom). */
	protected boolean ignoresSpawnDistance() {
		return false;
	}

	public static ResourceKey<LootTable> loot(String name) {
		return ResourceKey.create(Registries.LOOT_TABLE, HerobrineMod.id("chests/" + name));
	}

	// ---------------- Blokkok ----------------

	protected static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, Block.UPDATE_CLIENTS);
	}

	protected static void fill(WorldGenLevel level, BlockPos from, BlockPos to, BlockState state) {
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
			set(level, pos, state);
		}
	}

	protected static void clear(WorldGenLevel level, BlockPos from, BlockPos to) {
		fill(level, from, to, Blocks.AIR.defaultBlockState());
	}

	/** Véletlenszerűen az egyik vagy a másik (romos hatás). */
	protected static BlockState pick(RandomSource random, BlockState main, BlockState alt, float altChance) {
		return random.nextFloat() < altChance ? alt : main;
	}

	/** Alap a blokk alá: lefelé tölt, amíg szilárd talajt nem ér (max 16). */
	protected static void foundation(WorldGenLevel level, BlockPos top, BlockState state) {
		BlockPos.MutableBlockPos pos = top.mutable();
		for (int i = 0; i < 16; i++) {
			BlockState current = level.getBlockState(pos);
			if (i > 0 && current.isSolidRender() && current.getFluidState().isEmpty()) {
				break;
			}
			set(level, pos, state);
			pos.move(Direction.DOWN);
		}
	}

	protected static void fire(WorldGenLevel level, BlockPos pos) {
		set(level, pos, BaseFireBlock.getState(level, pos));
	}

	protected static void redstoneTorch(WorldGenLevel level, BlockPos pos) {
		set(level, pos, Blocks.REDSTONE_TORCH.defaultBlockState());
	}

	protected static void wallTorch(WorldGenLevel level, BlockPos pos, Direction facing) {
		set(level, pos, Blocks.REDSTONE_WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
	}

	// ---------------- Magasság ----------------

	/** Az első levegő blokk Y-ja a felszín felett. */
	protected static int surface(WorldGenLevel level, int x, int z) {
		Heightmap.Types type = level instanceof WorldGenRegion ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.WORLD_SURFACE;
		return level.getHeight(type, x, z);
	}

	/** Elég sík-e a terület, és nincs-e víz a közepén. */
	protected static boolean flatEnough(WorldGenLevel level, BlockPos center, int radius, int maxDiff) {
		int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
		for (int dx = -radius; dx <= radius; dx += Math.max(1, radius / 2)) {
			for (int dz = -radius; dz <= radius; dz += Math.max(1, radius / 2)) {
				int y = surface(level, center.getX() + dx, center.getZ() + dz);
				min = Math.min(min, y);
				max = Math.max(max, y);
				BlockPos ground = new BlockPos(center.getX() + dx, y - 1, center.getZ() + dz);
				if (!level.getFluidState(ground).isEmpty()) {
					return false;
				}
			}
		}
		return max - min <= maxDiff;
	}

	/**
	 * Nether padló keresése: lefelé haladva az első olyan hely, ahol alatta szilárd
	 * (nem láva), felette pedig legalább {@code space} blokk levegő van.
	 */
	protected static BlockPos netherFloor(WorldGenLevel level, BlockPos origin, int space) {
		BlockPos.MutableBlockPos pos = origin.mutable();
		for (int i = 0; i < 40 && pos.getY() > level.getMinY() + 5; i++) {
			BlockPos below = pos.below();
			BlockState ground = level.getBlockState(below);
			if (ground.isSolidRender() && ground.getFluidState().isEmpty() && level.isEmptyBlock(pos)) {
				boolean free = true;
				for (int h = 1; h < space; h++) {
					if (!level.isEmptyBlock(pos.above(h))) {
						free = false;
						break;
					}
				}
				if (free) {
					return pos.immutable();
				}
			}
			pos.move(Direction.DOWN);
		}
		return null;
	}

	// ---------------- Tartalom ----------------

	protected static void chest(WorldGenLevel level, BlockPos pos, Direction facing, ResourceKey<LootTable> table,
								RandomSource random, float bookChance) {
		set(level, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof Container container && random.nextFloat() < bookChance) {
			container.setItem(random.nextInt(container.getContainerSize()), Books.create(null, random));
		}
		RandomizableContainer.setBlockEntityLootTable(level, random, pos, table);
	}

	protected static void sign(WorldGenLevel level, BlockPos pos, int rotation, String... lines) {
		set(level, pos, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rotation & 15));
		if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
			Style style = Style.EMPTY.withColor(TextColor.fromRgb(0x8B0000));
			SignText.Mutable text = SignText.EMPTY.asMutable();
			int start = lines.length >= 4 ? 0 : (4 - lines.length) / 2;
			for (int i = 0; i < lines.length && start + i < 4; i++) {
				text.setLine(start + i, Component.translatable(lines[i]).withStyle(style));
			}
			applySignText(level, sign, text.asImmutable());
		}
	}

	/**
	 * Tábla szövegének beállítása. Világgenerálás közben a tábla még nincs világhoz kötve,
	 * ezért ott NBT-ből töltjük be (a setText frissítést küldene a világnak, ami ilyenkor hibát okoz).
	 */
	protected static void applySignText(WorldGenLevel level, SignBlockEntity sign, SignText text) {
		if (!(level instanceof WorldGenRegion) && sign.getLevel() != null) {
			sign.setText(text, net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
			sign.setWaxed(true);
			return;
		}
		var ops = level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
		net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
		SignText.CODEC.encodeStart(ops, text).result().ifPresent(encoded -> tag.put("front_text", encoded));
		SignText.CODEC.encodeStart(ops, SignText.EMPTY).result().ifPresent(encoded -> tag.put("back_text", encoded));
		tag.putBoolean("is_waxed", true);
		sign.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
	}

	protected static void cultists(WorldGenLevel level, BlockPos center, int count, int spread, RandomSource random) {
		for (int i = 0; i < count; i++) {
			int x = center.getX() + random.nextInt(spread * 2 + 1) - spread;
			int z = center.getZ() + random.nextInt(spread * 2 + 1) - spread;
			BlockPos pos = null;
			for (int dy = 3; dy >= -4; dy--) {
				BlockPos candidate = new BlockPos(x, center.getY() + dy, z);
				if (level.isEmptyBlock(candidate) && level.isEmptyBlock(candidate.above())
						&& level.getBlockState(candidate.below()).isSolidRender()) {
					pos = candidate;
					break;
				}
			}
			if (pos == null) continue;
			CultistEntity cultist = ModEntities.CULTIST.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (cultist == null) continue;
			cultist.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
			cultist.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			cultist.setPersistenceRequired();
			level.addFreshEntityWithPassengers(cultist);
		}
	}

	/** Tetszőleges szolga a struktúrába (tartósan ott marad). */
	protected static <T extends net.minecraft.world.entity.Mob> void spawn(WorldGenLevel level, EntityType<T> type, BlockPos pos, RandomSource random) {
		T mob = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
		if (mob == null) return;
		mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		mob.setPersistenceRequired();
		level.addFreshEntityWithPassengers(mob);
	}

	/** Mob spawner az adott mobbal. */
	protected static void spawner(WorldGenLevel level, BlockPos pos, EntityType<?> type, RandomSource random) {
		set(level, pos, Blocks.SPAWNER.defaultBlockState());
		if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner) {
			spawner.setEntityId(type, random);
		}
	}

	/** Fali tábla (a megadott irányba néz). */
	protected static void wallSign(WorldGenLevel level, BlockPos pos, Direction facing, String... lines) {
		set(level, pos, Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.WallSignBlock.FACING, facing));
		if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
			Style style = Style.EMPTY.withColor(TextColor.fromRgb(0xDDDDDD));
			SignText.Mutable text = SignText.EMPTY.asMutable();
			int start = (4 - Math.min(4, lines.length)) / 2;
			for (int i = 0; i < lines.length && start + i < 4; i++) {
				text.setLine(start + i, Component.translatable(lines[i]).withStyle(style));
			}
			applySignText(level, sign, text.asImmutable());
		}
	}

	protected static final String[][] SIGNS = {
			{"sign.herobrine_visszateres.see"},
			{"sign.herobrine_visszateres.eyes.1", "sign.herobrine_visszateres.eyes.2"},
			{"sign.herobrine_visszateres.land.1", "sign.herobrine_visszateres.land.2"},
			{"sign.herobrine_visszateres.back.1", "sign.herobrine_visszateres.back.2"},
			{"sign.herobrine_visszateres.grave.1", "sign.herobrine_visszateres.grave.2", "sign.herobrine_visszateres.grave.3"},
			{"sign.herobrine_visszateres.gold.1", "sign.herobrine_visszateres.gold.2"},
			{"sign.herobrine_visszateres.waited"},
			{"sign.herobrine_visszateres.alone.1", "sign.herobrine_visszateres.alone.2"}
	};

	protected static String[] randomSign(RandomSource random) {
		return SIGNS[random.nextInt(SIGNS.length)];
	}
}
