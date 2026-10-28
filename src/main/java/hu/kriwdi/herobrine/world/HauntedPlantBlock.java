package hu.kriwdi.herobrine.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Az új biomok növényei: földön, iszapon, homokon, lélektalajon és End-kövön is megélnek. */
public class HauntedPlantBlock extends FlowerBlock {
	public HauntedPlantBlock(Properties properties) {
		super(MobEffects.WEAKNESS, 5.0F, properties);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(Blocks.MUD) || state.is(Blocks.SOUL_SOIL) || state.is(Blocks.SOUL_SAND)
				|| state.is(BlockTags.NYLIUM) || state.is(Blocks.END_STONE) || state.is(Blocks.FARMLAND) || state.is(Blocks.NETHERRACK)
				|| state.is(BiomeBlocks.BLOOD_SOIL) || state.is(BiomeBlocks.END_ASH) || state.is(BiomeBlocks.SILENT_MUD) || state.is(BiomeBlocks.EMBER_END_STONE);
	}
}
