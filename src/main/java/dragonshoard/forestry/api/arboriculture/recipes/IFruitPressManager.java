package dragonshoard.forestry.api.arboriculture.recipes;


import dragonshoard.forestry.api.core.ICraftingManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public interface IFruitPressManager extends ICraftingManager<IFruitPressRecipe> {

	void addRecipe(ItemStack input, FluidStack output);
}
