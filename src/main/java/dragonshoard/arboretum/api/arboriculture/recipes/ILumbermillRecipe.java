package dragonshoard.arboretum.api.arboriculture.recipes;

import dragonshoard.arboretum.api.recipes.IMachineRecipe;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillRecipe extends IMachineRecipe {

	ItemStack getOutput();

	ItemStack getInput();
}
