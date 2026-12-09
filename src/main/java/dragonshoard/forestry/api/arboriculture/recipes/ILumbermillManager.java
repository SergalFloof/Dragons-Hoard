package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.recipes.IMachineRecipeManager;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillManager extends IMachineRecipeManager<ILumbermillRecipe> {

	void addRecipe(ItemStack input, ItemStack output);
}
