package dragonshoard.forestry.api.arboriculture.recipes;


import dragonshoard.forestry.api.recipes.IMachineRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressManager extends IMachineRecipeManager<IFruitPressRecipe> {

	void addRecipe(ItemStack input, FluidStack output);
}
