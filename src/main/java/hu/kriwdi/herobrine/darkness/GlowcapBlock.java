package hu.kriwdi.herobrine.darkness;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fénygomba: halványan világító gomba a Sötétség talaján. */
public class GlowcapBlock extends BushBlock {
	public static final MapCodec<GlowcapBlock> CODEC = simpleCodec(GlowcapBlock::new);
	private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0);

	public GlowcapBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(DarkBlocks.ASHEN_SOIL) || state.is(DarkBlocks.GLOOM_DIRT) || state.is(DarkBlocks.GLOOMSTONE)
				|| state.is(DarkBlocks.SHADOW_LOG) || state.is(BlockTags.DIRT);
	}
}
