package dragonshoard.arboretum.api.arboriculture.recipes;

import dragonshoard.arboretum.api.recipes.IMachineRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressRecipe extends IMachineRecipe {

	ItemStack getInput();

	FluidStack getOutput();
}
