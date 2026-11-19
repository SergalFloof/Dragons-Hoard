package dragonshoard.binnie.extratrees.api.recipes;

import dragonshoard.binnie.core.api.ICraftingManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressManager extends ICraftingManager<IFruitPressRecipe> {

	void addRecipe(ItemStack input, FluidStack output);
}
