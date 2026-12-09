package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.recipes.IMachineRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressRecipe extends IMachineRecipe {

	ItemStack getInput();

	FluidStack getOutput();
}
