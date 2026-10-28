package hu.kriwdi.herobrine.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Herobrine-szobor: kőből faragott alak fehér szemekkel. A feje néha feléd fordul (Statues). */
public class HerobrineStatueBlock extends HorizontalDirectionalBlock {
	public static final EnumProperty<Direction> HEAD = EnumProperty.create("head", Direction.class, Direction.Plane.HORIZONTAL);
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	public static final MapCodec<HerobrineStatueBlock> CODEC = simpleCodec(HerobrineStatueBlock::new);

	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	public HerobrineStatueBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HEAD, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HEAD);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction facing = context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, facing).setValue(HEAD, facing);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
