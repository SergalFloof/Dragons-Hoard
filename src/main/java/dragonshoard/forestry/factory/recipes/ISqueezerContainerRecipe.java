package dragonshoard.forestry.factory.recipes;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.recipes.ISqueezerRecipe;

public interface ISqueezerContainerRecipe {
	ItemStack getEmptyContainer();

	int getProcessingTime();

	ItemStack getRemnants();

	float getRemnantsChance();

	@Nullable
	ISqueezerRecipe getSqueezerRecipe(ItemStack filledContainer);
}
