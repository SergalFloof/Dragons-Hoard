package dragonshoard.binnie.extratrees.api.recipes;

import dragonshoard.binnie.core.api.ICraftingManager;
import net.minecraft.world.item.ItemStack;

public interface ILumbermillManager extends ICraftingManager<ILumbermillRecipe> {

	void addRecipe(ItemStack input, ItemStack output);
}
