package dragonshoard.forestry.api.arboriculture.recipes;


import net.minecraftforge.fluids.FluidStack;

import java.util.Collection;

import dragonshoard.forestry.api.recipes.IMachineRecipeManager;

public interface IDistilleryManager extends IMachineRecipeManager<IDistilleryRecipe> {

	void addRecipe(FluidStack input, FluidStack output, int level);

	Collection<IDistilleryRecipe> recipes(int level);
}
