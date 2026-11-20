package dragonshoard.forestry.api.arboriculture.recipes;

import dragonshoard.forestry.api.core.ICraftingManager;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillManager extends ICraftingManager<ILumbermillRecipe> {

	void addRecipe(ItemStack input, ItemStack output);
}
