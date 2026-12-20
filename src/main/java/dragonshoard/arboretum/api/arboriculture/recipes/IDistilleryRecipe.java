package dragonshoard.arboretum.api.arboriculture.recipes;

import dragonshoard.arboretum.api.recipes.IMachineRecipe;
import net.minecraftforge.fluids.FluidStack;

public interface IDistilleryRecipe extends IMachineRecipe {

	FluidStack getInput();

	FluidStack getOutput();

	int getLevel();
}
