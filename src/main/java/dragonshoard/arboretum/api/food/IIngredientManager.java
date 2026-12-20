package dragonshoard.arboretum.api.food;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

public interface IIngredientManager {

	@Nullable
	String getDescription(ItemStack itemstack);

	void addIngredient(ItemStack ingredient, String description);

}
