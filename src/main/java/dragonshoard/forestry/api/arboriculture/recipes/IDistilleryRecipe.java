package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.recipes.IMachineRecipe;
import net.minecraftforge.fluids.FluidStack;

public interface IDistilleryRecipe extends IMachineRecipe {

	FluidStack getInput();

	FluidStack getOutput();

	int getLevel();
}
