package dragonshoard.binnie.extratrees.machines;


import com.google.common.collect.ImmutableSet;

import dragonshoard.forestry.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressManager;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillManager;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillRecipe;
import dragonshoard.forestry.api.core.IBinnieRecipe;
import dragonshoard.forestry.api.core.ICraftingManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.Set;

public class DummyManagers {

	public static abstract class DummyCraftingManager<T extends IBinnieRecipe> implements ICraftingManager<T> {
		@Override
		public boolean addRecipe(T recipe) {
			return false;
		}

		@Override
		public boolean removeRecipe(T recipe) {
			return false;
		}

		@Override
		public Set<T> recipes() {
			return ImmutableSet.of();
		}
	}

	public static class DummyBreweryManager extends DummyCraftingManager<IBreweryRecipe> implements IBreweryManager {
		@Override
		public void addRecipe(FluidStack input, FluidStack output) {
		}

		@Override
		public void addRecipe(FluidStack input, FluidStack output, ItemStack yeast) {
		}

		@Override
		public void addGrainRecipe(String grainOreName, FluidStack output) {
		}

		@Override
		public void addGrainRecipe(String grainOreName, FluidStack output, String ingredientOreName) {
		}

		@Override
		public void addGrainRecipe(String grainOreName, FluidStack output, @Nullable String ingredientOreName, ItemStack yeast) {
		}
	}

	public static class DummyLumbermillManager extends DummyCraftingManager<ILumbermillRecipe> implements ILumbermillManager {
		@Override
		public void addRecipe(ItemStack input, ItemStack output) {

		}
	}

	public static class DummyFruitPressManager extends DummyCraftingManager<IFruitPressRecipe> implements IFruitPressManager {
		@Override
		public void addRecipe(ItemStack input, FluidStack output) {

		}
	}

	public static class DummyDistilleryManager extends DummyCraftingManager<IDistilleryRecipe> implements IDistilleryManager {
		@Override
		public void addRecipe(FluidStack input, FluidStack output, int level) {
		}

		@Override
		public Set<IDistilleryRecipe> recipes(int level) {
			return ImmutableSet.of();
		}
	}
}
