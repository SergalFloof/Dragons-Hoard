package dragonshoard.forestry.api.arboriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;

public interface ITreeMutation extends IMutation {

	/**
	 * @return {@link ISpeciesRoot} this mutation is associated with.
	 */
	@Override
	ITreeRoot getRoot();

	/**
	 * @return Float representing the percent chance for mutation to occur, from 0.0 to 100.0.
	 * @since Forestry 4.0
	 */
	float getChance(Level level, BlockPos pos, IAlleleTreeSpecies allele0, IAlleleTreeSpecies allele1,
					ITreeGenome genome0, ITreeGenome genome1);
}