package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Építőkészlet a struktúrákhoz: lépcsők, félblokkok, gyertyák, lámpások, koponyák, zászlók, kopott anyagok.
 * Csak olyan blokkokat és API-t használ, ami mindkét támogatott Minecraft verzióban ugyanígy létezik;
 * a színes blokkokat (gyapjú, gyertya, zászló…) azonosító alapján kéri le.
 */
public final class Build {

	public static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, Block.UPDATE_CLIENTS);
	}

	/** Víz elhelyezése generáláskor: ha mellette üres hely van, folyni is kezd (különben "lebegő" víz maradna). */
	public static void water(WorldGenLevel level, BlockPos pos) {
		level.setBlock(pos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
		for (net.minecraft.core.Direction d : new net.minecraft.core.Direction[]{net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.NORTH,
				net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST}) {
			BlockState n = level.getBlockState(pos.relative(d));
			if (n.isAir() || n.canBeReplaced() && n.getFluidState().isEmpty()) {
				level.scheduleTick(pos, net.minecraft.world.level.material.Fluids.WATER, 1);
				return;
			}
		}
	}

	public static BlockState s(Block block) {
		return block.defaultBlockState();
	}

	/** Vanilla blokk azonosító alapján (pl. "black_candle", "red_wool"). */
	public static BlockState id(String id) {
		return Compat.vanillaBlock(id).defaultBlockState();
	}

	public static boolean solid(WorldGenLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return Compat.solidRender(level, pos, state) && state.getFluidState().isEmpty();
	}

	// ---------------- Kopott anyagok ----------------

	/** Súlyozott véletlen: (állapot, súly) párok. */
	public static BlockState mix(RandomSource random, Object... stateWeightPairs) {
		float total = 0F;
		for (int i = 1; i < stateWeightPairs.length; i += 2) total += ((Number) stateWeightPairs[i]).floatValue();
		float roll = random.nextFloat() * total;
		for (int i = 0; i < stateWeightPairs.length; i += 2) {
			roll -= ((Number) stateWeightPairs[i + 1]).floatValue();
			if (roll <= 0F) return (BlockState) stateWeightPairs[i];
		}
		return (BlockState) stateWeightPairs[0];
	}

	public static BlockState stoneBricks(RandomSource random) {
		return mix(random, s(Blocks.STONE_BRICKS), 6, s(Blocks.MOSSY_STONE_BRICKS), 3, s(Blocks.CRACKED_STONE_BRICKS), 2);
	}

	public static BlockState deepslateBricks(RandomSource random) {
		return mix(random, s(Blocks.DEEPSLATE_BRICKS), 6, s(Blocks.CRACKED_DEEPSLATE_BRICKS), 3, s(Blocks.DEEPSLATE_TILES), 2,
				s(Blocks.CRACKED_DEEPSLATE_TILES), 1);
	}

	public static BlockState blackstoneBricks(RandomSource random) {
		return mix(random, s(Blocks.POLISHED_BLACKSTONE_BRICKS), 6, s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS), 3,
				s(Blocks.BLACKSTONE), 1, s(Blocks.GILDED_BLACKSTONE), 0.3F);
	}

	public static BlockState cobble(RandomSource random) {
		return mix(random, s(Blocks.COBBLESTONE), 5, s(Blocks.MOSSY_COBBLESTONE), 3, s(Blocks.ANDESITE), 1);
	}

	public static BlockState deadGround(RandomSource random) {
		return mix(random, s(Blocks.COARSE_DIRT), 4, s(Blocks.PODZOL), 3, s(Blocks.GRAVEL), 1, s(Blocks.ROOTED_DIRT), 1);
	}

	// ---------------- Formák ----------------

	public static BlockState stair(Block block, Direction facing, boolean top) {
		return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
	}

	public static BlockState slab(Block block, boolean top) {
		return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
	}

	public static BlockState facing(Block block, Direction facing) {
		BlockState state = block.defaultBlockState();
		if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			return state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
		}
		if (state.hasProperty(BlockStateProperties.FACING)) {
			return state.setValue(BlockStateProperties.FACING, facing);
		}
		return state;
	}

	public static BlockState axis(Block block, Direction.Axis axis) {
		return block.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
	}

	public static void fill(WorldGenLevel level, BlockPos from, BlockPos to, BlockState state) {
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) set(level, pos, state);
	}

	public static void clear(WorldGenLevel level, BlockPos from, BlockPos to) {
		fill(level, from, to, Blocks.AIR.defaultBlockState());
	}

	/** Lefelé tölt, amíg szilárd talajt nem ér (max 24). */
	public static void foundation(WorldGenLevel level, BlockPos top, BlockState state) {
		BlockPos.MutableBlockPos pos = top.mutable();
		for (int i = 0; i < 24; i++) {
			if (i > 0 && solid(level, pos)) break;
			set(level, pos, state);
			pos.move(Direction.DOWN);
		}
	}

	// ---------------- Díszek ----------------

	public static BlockState candles(String color, int count, boolean lit) {
		return id(color.isEmpty() ? "candle" : color + "_candle").setValue(CandleBlock.CANDLES, Math.max(1, Math.min(4, count)))
				.setValue(CandleBlock.LIT, lit);
	}

	public static BlockState lantern(boolean soul, boolean hanging) {
		return (soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, hanging);
	}

	/** Lánc és rajta lógó lámpás (a lámpás a megadott pozíción, a lánc felette). */
	public static void hangingLantern(WorldGenLevel level, BlockPos lanternPos, int chain, boolean soul) {
		set(level, lanternPos, lantern(soul, true));
		for (int i = 1; i <= chain; i++) set(level, lanternPos.above(i), Compat.CHAIN);
	}

	public static BlockState campfire(boolean soul, boolean lit) {
		return (soul ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState().setValue(CampfireBlock.LIT, lit);
	}

	public static BlockState skull(boolean wither, int rotation) {
		return (wither ? Blocks.WITHER_SKELETON_SKULL : Blocks.SKELETON_SKULL).defaultBlockState()
				.setValue(SkullBlock.ROTATION, rotation & 15);
	}

	public static BlockState wallSkull(boolean wither, Direction facing) {
		return (wither ? Blocks.WITHER_SKELETON_WALL_SKULL : Blocks.SKELETON_WALL_SKULL).defaultBlockState()
				.setValue(WallSkullBlock.FACING, facing);
	}

	/** Fali zászló (pl. "black", "red", "white"). */
	public static BlockState wallBanner(String color, Direction facing) {
		return facing(Compat.vanillaBlock(color + "_wall_banner"), facing);
	}

	/** Pókháló, néhol. */
	public static void webs(WorldGenLevel level, BlockPos from, BlockPos to, RandomSource random, float chance) {
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
			if (level.isEmptyBlock(pos) && random.nextFloat() < chance) set(level, pos, s(Blocks.COBWEB));
		}
	}

	/** Ágy (két blokk), a fej a megadott irányban. */
	public static void bed(WorldGenLevel level, BlockPos foot, Direction headDir, String color) {
		Block bed = Compat.vanillaBlock(color + "_bed");
		BlockState state = bed.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, headDir);
		set(level, foot, state.setValue(BlockStateProperties.BED_PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
		set(level, foot.relative(headDir), state.setValue(BlockStateProperties.BED_PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
	}

	/** Páncélállvány felszereléssel (pl. egy halott kalandor maradványa). */
	public static void armorStand(WorldGenLevel level, BlockPos pos, float yaw, ItemStack head, ItemStack chest, ItemStack legs,
								  ItemStack feet, ItemStack hand) {
		@SuppressWarnings("unchecked")
		EntityType<ArmorStand> type = (EntityType<ArmorStand>) Compat.vanillaEntity("armor_stand");
		ArmorStand stand = Compat.createForStructure(type, level.getLevel());
		if (stand == null) return;
		Compat.snap(stand, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0F);
		if (head != null) stand.setItemSlot(EquipmentSlot.HEAD, head);
		if (chest != null) stand.setItemSlot(EquipmentSlot.CHEST, chest);
		if (legs != null) stand.setItemSlot(EquipmentSlot.LEGS, legs);
		if (feet != null) stand.setItemSlot(EquipmentSlot.FEET, feet);
		if (hand != null) stand.setItemSlot(EquipmentSlot.MAINHAND, hand);
		level.addFreshEntity(stand);
	}

	/** Kör alakú terület (a középponttól mért távolság alapján). */
	public static boolean inCircle(int dx, int dz, double radius) {
		return dx * dx + dz * dz <= radius * radius + radius * 0.6;
	}

	private Build() {
	}
}
