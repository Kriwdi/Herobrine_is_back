package hu.kriwdi.herobrine.block;

import hu.kriwdi.herobrine.entity.HeroMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sóvonal: vékony sóréteg a talajon. Játékosnak és állatnak semmi, Herobrine szolgáinak láthatatlan fal.
 */
public class SaltLineBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);
	private static final VoxelShape WALL = Block.box(0, 0, 0, 16, 24, 16);

	public SaltLineBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (context instanceof EntityCollisionContext ctx) {
			Entity entity = ctx.getEntity();
			if (entity instanceof HeroMob || (entity != null && hu.kriwdi.herobrine.corruption.Corruption.hasWhiteEyes(entity))) return WALL;
		}
		return Shapes.empty();
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
			BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
		return direction == Direction.DOWN && !canSurvive(state, level, pos) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
				: super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}
}
