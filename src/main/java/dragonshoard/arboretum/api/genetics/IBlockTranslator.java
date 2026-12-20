package dragonshoard.arboretum.api.genetics;

import javax.annotation.Nullable;

import net.minecraft.world.level.block.state.BlockState;



/**
 * Translates blockStates into genetic data.
 * Used by bees and butterflies to convert and pollinate foreign leaf blocks.
 */
public interface IBlockTranslator<I extends IIndividual> extends IIndividualTranslator<I, BlockState> {
	@Nullable
	@Override
	I getIndividualFromObject(BlockState blockState);
}
