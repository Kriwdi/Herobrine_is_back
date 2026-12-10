package hu.kriwdi.herobrine.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Őrző fáklya: egy körzetben Herobrine nem jelenhet meg, és nem okoz furcsaságokat.
 * Idővel (kb. 3 játéknap alatt) kiég.
 */
public class WardTorchBlock extends TorchBlock {
	public static final int MAX_AGE = 7;
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);
	/** Ennyi blokkos körzetet véd. */
	public static final int RADIUS = 24;

	/** Lélek-őrfáklya: nagyobb kör, fele olyan gyorsan ég. */
	public static final int SOUL_RADIUS = 40;
	/** Éjkő-őrfáklya: sosem ég ki. */
	public static final int NIGHTSTONE_RADIUS = 32;

	/** Kiégés esélye egy véletlen ticknél (0 = soha). */
	private final float burnChance;

	public WardTorchBlock(Properties properties) {
		this(properties, net.minecraft.core.particles.ParticleTypes.END_ROD, 0.15F);
	}

	public WardTorchBlock(Properties properties, net.minecraft.core.particles.SimpleParticleType flame, float burnChance) {
		super(flame, properties);
		this.burnChance = burnChance;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	public static WardTorchBlock soul(Properties properties) {
		return new WardTorchBlock(properties, ParticleTypes.SOUL_FIRE_FLAME, 0.075F);
	}

	public static WardTorchBlock nightstone(Properties properties) {
		return new WardTorchBlock(properties, ParticleTypes.REVERSE_PORTAL, 0F);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return burnChance > 0F;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextFloat() >= burnChance) {
			return;
		}
		int age = state.getValue(AGE);
		if (age < MAX_AGE) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_ALL);
		} else {
			// Kiégett
			level.removeBlock(pos, false);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 8, 0.1, 0.1, 0.1, 0.01);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.0F);
		}
	}
}
