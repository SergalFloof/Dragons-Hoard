package dragonshoard.arboretum.api.arboriculture.recipes;


import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.IMachineRecipe;

import java.util.List;

public interface IBreweryRecipe extends IMachineRecipe {
	@Nullable
	FluidStack getOutput(IBreweryCrafting crafting);

	FluidStack getInput();

	FluidStack getOutput();

	boolean isIngredient(ItemStack itemStack);

	List<ItemStack> getIngredients();

	boolean isGrain(ItemStack itemStack);

	List<ItemStack> getGrains();

	ItemStack getYeast();
}
