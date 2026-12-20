package dragonshoard.arboretum.api.genetics;


import dragonshoard.arboretum.api.climate.IClimateProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IMutationCondition {

	/**
	 * Returns a float from 0 to 1 representing the chance for mutation to occur.
	 * Most will return 1 if the condition is met and 0 otherwise,
	 * but the float offers flexibility for more advanced conditions.
	 */
	float getChance(Level world, BlockPos pos, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1, IClimateProvider climate);

	/**
	 * A localized description of the mutation condition. (i.e. "A temperature of HOT is required.")
	 */
	String getDescription();
}
