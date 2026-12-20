package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.recipes.IMoistenerManager;
import dragonshoard.arboretum.api.recipes.IMoistenerRecipe;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.core.util.CoreItemStackUtil;

public class MoistenerRecipeManager implements IMoistenerManager {

	private static final Set<IMoistenerRecipe> recipes = new HashSet<>();

	@Override
	public void addRecipe(ItemStack resource, ItemStack product, int timePerItem) {
		IMoistenerRecipe recipe = new MoistenerRecipe(resource, product, timePerItem);
		addRecipe(recipe);
	}

	public static boolean isResource(ItemStack resource) {
		if (resource.isEmpty()) {
			return false;
		}

		for (IMoistenerRecipe rec : recipes) {
			if (CoreItemStackUtil.isIdenticalItem(resource, rec.getResource())) {
				return true;
			}
		}

		return false;
	}

	@Nullable
	public static IMoistenerRecipe findMatchingRecipe(ItemStack item) {
		for (IMoistenerRecipe recipe : recipes) {
			if (ItemStackUtil.isCraftingEquivalent(recipe.getResource(), item)) {
				return recipe;
			}
		}
		return null;
	}

	@Override
	public boolean addRecipe(IMoistenerRecipe recipe) {
		return recipes.add(recipe);
	}

	@Override
	public boolean removeRecipe(IMoistenerRecipe recipe) {
		return recipes.remove(recipe);
	}

	@Override
	public Set<IMoistenerRecipe> recipes() {
		return Collections.unmodifiableSet(recipes);
	}
}
