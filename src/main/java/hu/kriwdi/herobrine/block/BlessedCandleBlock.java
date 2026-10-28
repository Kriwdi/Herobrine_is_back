package hu.kriwdi.herobrine.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Áldott gyertya: 16 blokkos körben távol tartja Herobrine-t (mint az őrző fáklya, csak kisebb körben, de örökké ég). */
public class BlessedCandleBlock extends Block {
	public static final int RADIUS = 16;
	private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 10, 11);

	public static final MapCodec<BlessedCandleBlock> CODEC = simpleCodec(BlessedCandleBlock::new);

	@Override
	public MapCodec<? extends Block> codec() {
		return CODEC;
	}

	public BlessedCandleBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5, y = pos.getY() + 0.72, z = pos.getZ() + 0.5;
		level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.0, 0.0);
		if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.END_ROD, x + random.nextGaussian() * 0.3, y + 0.2, z + random.nextGaussian() * 0.3, 0.0, 0.02, 0.0);
	}
}
