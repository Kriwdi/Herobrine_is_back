package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Az új biomok blokkjai:
 * - Fehér fa (a Fehér erdő saját fája, a sápadt tölgynél is fehérebb) teljes fa-készlettel.
 * - Elhagyott mezők: elszáradt búza, rothadt széna. Csend-mocsár: néma iszap, csend-moha, halott nád.
 * - Nether: vértalaj, csiszolt/tégla/vésett obszidián, lélekfa és lélekhajtás.
 * - End: void-üveg, End-hamu, szenes korusz, parázsló End-kő.
 */
public final class BiomeBlocks {
	public static final List<Item> ITEMS = new ArrayList<>();

	// ---- Fehér fa ----
	public static final Block WHITE_LOG = block("white_log", RotatedPillarBlock::new, copy(Blocks.BIRCH_LOG).mapColor(net.minecraft.world.level.material.MapColor.QUARTZ));
	public static final Block STRIPPED_WHITE_LOG = block("stripped_white_log", RotatedPillarBlock::new, copy(Blocks.STRIPPED_BIRCH_LOG));
	public static final Block WHITE_WOOD = block("white_wood", RotatedPillarBlock::new, copy(Blocks.BIRCH_WOOD));
	public static final Block STRIPPED_WHITE_WOOD = block("stripped_white_wood", RotatedPillarBlock::new, copy(Blocks.STRIPPED_BIRCH_WOOD));
	public static final Block WHITE_PLANKS = block("white_planks", Block::new, copy(Blocks.BIRCH_PLANKS));
	public static final Block WHITE_STAIRS = block("white_stairs", p -> new StairBlock(WHITE_PLANKS.defaultBlockState(), p), copy(Blocks.BIRCH_STAIRS));
	public static final Block WHITE_SLAB = block("white_slab", SlabBlock::new, copy(Blocks.BIRCH_SLAB));
	public static final Block WHITE_FENCE = block("white_fence", FenceBlock::new, copy(Blocks.BIRCH_FENCE));
	public static final Block WHITE_FENCE_GATE = block("white_fence_gate", p -> new FenceGateBlock(WoodType.BIRCH, p), copy(Blocks.BIRCH_FENCE_GATE));
	public static final Block WHITE_DOOR = blockOnly("white_door", p -> new DoorBlock(BlockSetType.BIRCH, p), copy(Blocks.BIRCH_DOOR));
	public static final Item WHITE_DOOR_ITEM = item("white_door", p -> new DoubleHighBlockItem(WHITE_DOOR, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Block WHITE_TRAPDOOR = block("white_trapdoor", p -> new TrapDoorBlock(BlockSetType.BIRCH, p), copy(Blocks.BIRCH_TRAPDOOR));
	public static final Block WHITE_BUTTON = block("white_button", p -> new ButtonBlock(BlockSetType.BIRCH, 30, p), copy(Blocks.BIRCH_BUTTON));
	public static final Block WHITE_PRESSURE_PLATE = block("white_pressure_plate", p -> new PressurePlateBlock(BlockSetType.BIRCH, p), copy(Blocks.BIRCH_PRESSURE_PLATE));
	public static final Block WHITE_LEAVES = block("white_leaves", BiomeBlocks::leaves, copy(Blocks.BIRCH_LEAVES).mapColor(net.minecraft.world.level.material.MapColor.SNOW));

	// ---- Elhagyott mezők, Csend-mocsár ----
	public static final Block WITHERED_WHEAT = block("withered_wheat", HauntedPlantBlock::new, copy(Blocks.SHORT_GRASS));
	public static final Block ROTTEN_HAY = block("rotten_hay", HayBlock::new, copy(Blocks.HAY_BLOCK));
	public static final Block SILENT_MUD = block("silent_mud", Block::new, copy(Blocks.PACKED_MUD));
	public static final Block HUSH_MOSS = block("hush_moss", CarpetBlock::new, copy(Blocks.MOSS_CARPET));
	public static final Block DEAD_REEDS = block("dead_reeds", HauntedPlantBlock::new, copy(Blocks.SHORT_GRASS));

	// ---- Nether ----
	public static final Block BLOOD_SOIL = block("blood_soil", Block::new, copy(Blocks.SOUL_SOIL));
	public static final Block POLISHED_OBSIDIAN = block("polished_obsidian", Block::new, copy(Blocks.OBSIDIAN));
	public static final Block OBSIDIAN_BRICKS = block("obsidian_bricks", Block::new, copy(Blocks.OBSIDIAN));
	public static final Block CHISELED_OBSIDIAN = block("chiseled_obsidian", Block::new, copy(Blocks.OBSIDIAN).lightLevel(s -> 4));
	public static final Block SOUL_LOG = block("soul_log", RotatedPillarBlock::new, copy(Blocks.WARPED_STEM));
	public static final Block SOUL_LEAVES = block("soul_leaves", Block::new, copy(Blocks.WARPED_WART_BLOCK).lightLevel(s -> 7));
	public static final Block SOUL_SPROUTS = block("soul_sprouts", HauntedPlantBlock::new, copy(Blocks.SHORT_GRASS).lightLevel(s -> 5));

	// ---- End ----
	public static final Block VOID_GLASS = block("void_glass", TransparentBlock::new, copy(Blocks.GLASS).strength(1.5F, 6.0F));
	public static final Block END_ASH = block("end_ash", Block::new, copy(Blocks.COARSE_DIRT).sound(net.minecraft.world.level.block.SoundType.SAND));
	public static final Block CHARRED_CHORUS = block("charred_chorus", RotatedPillarBlock::new, copy(Blocks.BASALT));
	public static final Block EMBER_END_STONE = block("ember_end_stone", Block::new, copy(Blocks.END_STONE).lightLevel(s -> 6));

	private static Block leaves(BlockBehaviour.Properties p) {
		return new net.minecraft.world.level.block.UntintedParticleLeavesBlock(0.01F, net.minecraft.core.particles.ParticleTypes.WHITE_ASH,
				net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer.noAmbientSound(), p);
	}

	private static BlockBehaviour.Properties copy(Block block) {
		return BlockBehaviour.Properties.ofFullCopy(block);
	}

	private static Block blockOnly(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, HerobrineMod.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		Block block = blockOnly(name, factory, properties);
		item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
		return block;
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HerobrineMod.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		ITEMS.add(item);
		return item;
	}

	/** Fejszével lehántolható a fehér rönk és fa. */
	private static net.minecraft.world.InteractionResult strip(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level,
			net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
		net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(net.minecraft.tags.ItemTags.AXES)) return net.minecraft.world.InteractionResult.PASS;
		net.minecraft.core.BlockPos pos = hit.getBlockPos();
		net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
		Block to = state.is(WHITE_LOG) ? STRIPPED_WHITE_LOG : state.is(WHITE_WOOD) ? STRIPPED_WHITE_WOOD : null;
		if (to == null) return net.minecraft.world.InteractionResult.PASS;
		if (!level.isClientSide()) {
			level.setBlock(pos, to.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)), 11);
			level.playSound(null, pos, net.minecraft.sounds.SoundEvents.WOOD_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
			if (!player.getAbilities().instabuild) stack.setDamageValue(stack.getDamageValue() + 1);
		}
		return net.minecraft.world.InteractionResult.SUCCESS;
	}

	public static void init() {
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(BiomeBlocks::strip);
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : new Block[]{WHITE_LOG, STRIPPED_WHITE_LOG, WHITE_WOOD, STRIPPED_WHITE_WOOD}) fire.add(b, 5, 5);
		for (Block b : new Block[]{WHITE_PLANKS, WHITE_STAIRS, WHITE_SLAB, WHITE_FENCE, WHITE_FENCE_GATE}) fire.add(b, 5, 20);
		fire.add(WHITE_LEAVES, 30, 60);
		fire.add(ROTTEN_HAY, 60, 20);
		fire.add(WITHERED_WHEAT, 60, 100);
		fire.add(DEAD_REEDS, 60, 100);
		fire.add(HUSH_MOSS, 30, 60);
	}

	private BiomeBlocks() {
	}
}
