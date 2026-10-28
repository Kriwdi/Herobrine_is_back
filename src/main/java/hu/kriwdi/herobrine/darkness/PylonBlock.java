package hu.kriwdi.herobrine.darkness;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Kristályoszlop a trónteremben. Kialudva alig dereng; fénykristállyal újra lehet gyújtani.
 * Mind a négy égő oszlop kényszeríti a Sötétséget, hogy testet öltsön.
 */
public class PylonBlock extends Block {
	public static final BooleanProperty LIT = BooleanProperty.create("lit");

	public PylonBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}
}
