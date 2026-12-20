package dragonshoard.arboretum.api.arboriculture.recipes;


import dragonshoard.arboretum.api.recipes.IMachineRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressManager extends IMachineRecipeManager<IFruitPressRecipe> {

	void addRecipe(ItemStack input, FluidStack output);
}
