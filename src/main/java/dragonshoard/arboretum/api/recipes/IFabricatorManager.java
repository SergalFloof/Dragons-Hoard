package dragonshoard.arboretum.api.recipes;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public interface IFabricatorManager extends ICraftingProvider<IFabricatorRecipe> {

	void addRecipe(ItemStack plan, FluidStack molten, ItemStack result, Object[] pattern);

}
