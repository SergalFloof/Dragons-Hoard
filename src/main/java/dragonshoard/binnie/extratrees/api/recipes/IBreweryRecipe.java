package dragonshoard.binnie.extratrees.api.recipes;

import dragonshoard.binnie.core.api.IBinnieRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.List;

public interface IBreweryRecipe extends IBinnieRecipe {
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
