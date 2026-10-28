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

/** Rituális asztal: a rádobott tárgyakból lélekkristállyal szertartást lehet végezni (lásd Rituals). */
public class RitualTableBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

	public static final MapCodec<RitualTableBlock> CODEC = simpleCodec(RitualTableBlock::new);

	@Override
	public MapCodec<? extends Block> codec() {
		return CODEC;
	}

	public RitualTableBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) == 0) {
			double a = random.nextDouble() * Math.PI * 2;
			level.addParticle(ParticleTypes.SOUL, pos.getX() + 0.5 + Math.cos(a) * 0.4, pos.getY() + 0.8, pos.getZ() + 0.5 + Math.sin(a) * 0.4, 0, 0.01, 0);
		}
	}
}
