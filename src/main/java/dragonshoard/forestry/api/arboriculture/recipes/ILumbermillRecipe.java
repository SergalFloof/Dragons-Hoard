package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.recipes.IMachineRecipe;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillRecipe extends IMachineRecipe {

	ItemStack getOutput();

	ItemStack getInput();
}
