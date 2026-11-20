package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.core.IBinnieRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressRecipe extends IBinnieRecipe {

	ItemStack getInput();

	FluidStack getOutput();
}
