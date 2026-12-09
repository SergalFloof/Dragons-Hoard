package dragonshoard.forestry.api.arboriculture.recipes;


import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.recipes.IMachineRecipeManager;

public interface IBreweryManager extends IMachineRecipeManager<IBreweryRecipe> {

	void addRecipe(FluidStack input, FluidStack output);

	void addRecipe(FluidStack input, FluidStack output, ItemStack yeast);

	void addGrainRecipe(String grainOreName, FluidStack output);

	void addGrainRecipe(String grainOreName, FluidStack output, String ingredientOreName);

	void addGrainRecipe(String grainOreName, FluidStack output, @Nullable String ingredientOreName, ItemStack yeast);
}
