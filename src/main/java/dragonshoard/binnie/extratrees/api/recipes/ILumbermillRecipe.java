package dragonshoard.binnie.extratrees.api.recipes;

import dragonshoard.binnie.core.api.IBinnieRecipe;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillRecipe extends IBinnieRecipe {

	ItemStack getOutput();

	ItemStack getInput();
}
