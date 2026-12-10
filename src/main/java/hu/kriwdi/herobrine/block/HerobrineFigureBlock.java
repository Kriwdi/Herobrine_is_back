package hu.kriwdi.herobrine.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Herobrine-figura: kis dekoráció. Ha senki nem nézi, néha elfordul: a legközelebbi játékos felé.
 */
public class HerobrineFigureBlock extends HorizontalDirectionalBlock {
	private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 15, 12);

	public HerobrineFigureBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) != 0) return;
		Vec3 center = Vec3.atCenterOf(pos);
		ServerPlayer nearest = null;
		double best = 24 * 24;
		for (ServerPlayer player : level.players()) {
			double d = player.distanceToSqr(center);
			if (d > 24 * 24) continue;
			// Ha bárki ránéz, nem mozdul.
			Vec3 to = center.subtract(player.getEyePosition()).normalize();
			if (player.getViewVector(1.0F).dot(to) > 0.5 && player.hasLineOfSight(player)) return;
			if (d < best) {
				best = d;
				nearest = player;
			}
		}
		Direction face;
		if (nearest != null) {
			face = Direction.getApproximateNearest(nearest.getX() - center.x, 0, nearest.getZ() - center.z);
			if (face.getAxis().isVertical()) return;
		} else {
			face = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		}
		if (face != state.getValue(FACING)) level.setBlock(pos, state.setValue(FACING, face), Block.UPDATE_CLIENTS);
	}
}
