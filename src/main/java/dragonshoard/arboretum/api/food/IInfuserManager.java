package dragonshoard.arboretum.api.food;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;


public interface IInfuserManager {

	void addMixture(int meta, ItemStack ingredient, IBeverageEffect effect);

	void addMixture(int meta, NonNullList<ItemStack> ingredients, IBeverageEffect effect);

	ItemStack getSeasoned(ItemStack base, NonNullList<ItemStack> ingredients);

	boolean hasMixtures(NonNullList<ItemStack> ingredients);

	boolean isIngredient(ItemStack itemstack);

	NonNullList<ItemStack> getRequired(NonNullList<ItemStack> ingredients);

}
