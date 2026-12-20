package dragonshoard.arboretum.core.machines.component;

import net.minecraft.world.item.ItemStack;

public interface IComponentRecipe {
	boolean isRecipe();

	ItemStack doRecipe(final boolean takeItem);

	ItemStack getProduct();
}
