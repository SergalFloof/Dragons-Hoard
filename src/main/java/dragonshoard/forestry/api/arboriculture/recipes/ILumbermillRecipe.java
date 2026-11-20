package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.core.IBinnieRecipe;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillRecipe extends IBinnieRecipe {

	ItemStack getOutput();

	ItemStack getInput();
}
