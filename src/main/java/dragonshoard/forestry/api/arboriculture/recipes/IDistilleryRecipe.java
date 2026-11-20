package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.core.IBinnieRecipe;
import net.minecraftforge.fluids.FluidStack;

public interface IDistilleryRecipe extends IBinnieRecipe {

	FluidStack getInput();

	FluidStack getOutput();

	int getLevel();
}
