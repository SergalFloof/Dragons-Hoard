package dragonshoard.binnie.extratrees.api.recipes;

import dragonshoard.binnie.core.api.IBinnieRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressRecipe extends IBinnieRecipe {

	ItemStack getInput();

	FluidStack getOutput();
}
