package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.ISqueezerRecipe;
import net.minecraft.world.item.ItemStack;

public interface ISqueezerContainerRecipe {
	ItemStack getEmptyContainer();

	int getProcessingTime();

	ItemStack getRemnants();

	float getRemnantsChance();

	@Nullable
	ISqueezerRecipe getSqueezerRecipe(ItemStack filledContainer);
}
