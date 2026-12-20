package dragonshoard.arboretum.api.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzer;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzerProvider;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.gui.style.ITextStyle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A helper interface to create gui elements.
 */
@OnlyIn(Dist.CLIENT)
public interface IGuiElementFactory {

	IGeneticAnalyzer createAnalyzer(IWindowElement window, int xPos, int yPos, boolean rightBoarder, IGeneticAnalyzerProvider provider);

	/* GENETIC*/

	/**
	 * @param dominant True if you want the dominant color and false if you want the recessive color.
	 * @return The color code that forestry uses to show if a allele is dominant (true) or recessive (false).
	 */
	int getColorCoding(boolean dominant);

	ITextStyle getStateStyle(boolean dominant);

	ITextStyle getGuiStyle();

	/**
	 * @return Null if the mutation is secret and undiscovered. {@link IMutation#isSecret()}
	 */
	@Nullable
	IGuiElement createMutation(int x, int y, int width, int height, IMutation mutation, IAllele species, IBreedingTracker breedingTracker);

	/**
	 * @return Null if the mutation is secret and undiscovered. {@link IMutation#isSecret()}
	 */
	@Nullable
	IGuiElement createMutationResultant(int x, int y, int width, int height, IMutation mutation, IBreedingTracker breedingTracker);

	IGuiElement createFertilityInfo(IAlleleInteger fertilityAllele, int texOffset);

	IGuiElement createToleranceInfo(IAlleleTolerance toleranceAllele, IAlleleSpecies species, String text);

	IGuiElement createToleranceInfo(IAlleleTolerance toleranceAllele);

	/* LAYOUTS */
	IElementLayout createHorizontal(int xPos, int yPos, int height);

	IElementLayout createVertical(int xPos, int yPos, int width);

	IElementGroup createPane(int xPos, int yPos, int width, int height);
}
