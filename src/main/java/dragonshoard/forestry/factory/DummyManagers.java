
package dragonshoard.forestry.factory;

import com.google.common.collect.ImmutableSet;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.recipes.ICarpenterManager;
import dragonshoard.forestry.api.recipes.ICarpenterRecipe;
import dragonshoard.forestry.api.recipes.ICentrifugeManager;
import dragonshoard.forestry.api.recipes.ICentrifugeRecipe;
import dragonshoard.forestry.api.recipes.ICraftingProvider;
import dragonshoard.forestry.api.recipes.IFabricatorManager;
import dragonshoard.forestry.api.recipes.IFabricatorRecipe;
import dragonshoard.forestry.api.recipes.IFabricatorSmeltingManager;
import dragonshoard.forestry.api.recipes.IFabricatorSmeltingRecipe;
import dragonshoard.forestry.api.recipes.IFermenterManager;
import dragonshoard.forestry.api.recipes.IFermenterRecipe;
import dragonshoard.forestry.api.recipes.IForestryRecipe;
import dragonshoard.forestry.api.recipes.IMachineRecipe;
import dragonshoard.forestry.api.recipes.IMoistenerManager;
import dragonshoard.forestry.api.recipes.IMoistenerRecipe;
import dragonshoard.forestry.api.recipes.ISqueezerManager;
import dragonshoard.forestry.api.recipes.ISqueezerRecipe;
import dragonshoard.forestry.api.recipes.IStillManager;
import dragonshoard.forestry.api.recipes.IStillRecipe;
import dragonshoard.forestry.api.recipes.IMachineRecipeManager;
import java.util.Collection;
import java.util.Collections;


import dragonshoard.forestry.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressManager;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressRecipe;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillManager;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillRecipe;

public class DummyManagers {

	public static abstract class DummyCraftingProvider<T extends IForestryRecipe>
	implements ICraftingProvider<T> {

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

	public static abstract class DummyMachineRecipeManager<T extends IMachineRecipe>
    implements IMachineRecipeManager<T> {

		@Override
		public boolean addRecipe(T recipe) {
			return false;
		}

		@Override
		public boolean removeRecipe(T recipe) {
			return false;
		}

		@Override
		public Collection<T> recipes() {
			return Collections.emptyList();
		}
	}

	public static class DummyBreweryManager
	extends DummyMachineRecipeManager<IBreweryRecipe>
	implements IBreweryManager {

		@Override
		public void addRecipe(FluidStack input, FluidStack output) {
		}

		@Override
		public void addRecipe(
				FluidStack input,
				FluidStack output,
				ItemStack yeast
				) {
		}

		@Override
		public void addGrainRecipe(String grainOreName, FluidStack output) {
		}

		@Override
		public void addGrainRecipe(
				String grainOreName,
				FluidStack output,
				String ingredientOreName
				) {
		}

		@Override
		public void addGrainRecipe(
				String grainOreName,
				FluidStack output,
				String ingredientOreName,
				ItemStack yeast
				) {
		}
	}

	public static class DummyDistilleryManager
	extends DummyMachineRecipeManager<IDistilleryRecipe>
	implements IDistilleryManager {

		@Override
		public void addRecipe(
				FluidStack input,
				FluidStack output,
				int level
				) {
		}

		@Override
		public Collection<IDistilleryRecipe> recipes(int level) {
			return Collections.emptyList();
		}
	}

	public static class DummyFruitPressManager
	extends DummyMachineRecipeManager<IFruitPressRecipe>
	implements IFruitPressManager {

		@Override
		public void addRecipe(ItemStack input, FluidStack output) {
		}
	}

	public static class DummyLumbermillManager
	extends DummyMachineRecipeManager<ILumbermillRecipe>
	implements ILumbermillManager {

		@Override
		public void addRecipe(ItemStack input, ItemStack output) {
		}
	}

	public static class DummyCarpenterManager
	extends DummyCraftingProvider<ICarpenterRecipe>
	implements ICarpenterManager {

		@Override
		public void addRecipe(ItemStack box, ItemStack product, Object... materials) {
		}

		@Override
		public void addRecipe(
				int packagingTime,
				ItemStack box,
				ItemStack product,
				Object... materials
				) {
		}

		@Override
		public void addRecipe(
				int packagingTime,
				@Nullable FluidStack liquid,
				ItemStack box,
				ItemStack product,
				Object... materials
				) {
		}
	}

	public static class DummyCentrifugeManager
	extends DummyCraftingProvider<ICentrifugeRecipe>
	implements ICentrifugeManager {

		@Override
		public void addRecipe(
				int timePerItem,
				ItemStack resource,
				Map<ItemStack, Float> products
				) {
		}
	}

	public static class DummyFabricatorManager
	extends DummyCraftingProvider<IFabricatorRecipe>
	implements IFabricatorManager {

		@Override
		public void addRecipe(
				ItemStack plan,
				FluidStack molten,
				ItemStack result,
				Object[] pattern
				) {
		}
	}

	public static class DummyFabricatorSmeltingManager
	extends DummyCraftingProvider<IFabricatorSmeltingRecipe>
	implements IFabricatorSmeltingManager {

		@Override
		public void addSmelting(
				ItemStack resource,
				FluidStack molten,
				int meltingPoint
				) {
		}
	}

	public static class DummyFermenterManager
	extends DummyCraftingProvider<IFermenterRecipe>
	implements IFermenterManager {

		@Override
		public void addRecipe(
				ItemStack resource,
				int fermentationValue,
				float modifier,
				FluidStack output,
				FluidStack liquid
				) {
		}

		@Override
		public void addRecipe(
				ItemStack resource,
				int fermentationValue,
				float modifier,
				FluidStack output
				) {
		}

		@Override
		public void addRecipe(
				String resource,
				int fermentationValue,
				float modifier,
				FluidStack output,
				FluidStack liquid
				) {
		}

		@Override
		public void addRecipe(
				String resource,
				int fermentationValue,
				float modifier,
				FluidStack output
				) {
		}
	}

	public static class DummyMoistenerManager
	extends DummyCraftingProvider<IMoistenerRecipe>
	implements IMoistenerManager {

		@Override
		public void addRecipe(
				ItemStack resource,
				ItemStack product,
				int timePerItem
				) {
		}
	}

	public static class DummySqueezerManager
	extends DummyCraftingProvider<ISqueezerRecipe>
	implements ISqueezerManager {

		@Override
		public void addRecipe(
				int timePerItem,
				NonNullList<ItemStack> resources,
				FluidStack liquid,
				ItemStack remnants,
				int chance
				) {
		}

		@Override
		public void addRecipe(
				int timePerItem,
				ItemStack resources,
				FluidStack liquid,
				ItemStack remnants,
				int chance
				) {
		}

		@Override
		public void addRecipe(
				int timePerItem,
				NonNullList<ItemStack> resources,
				FluidStack liquid
				) {
		}

		@Override
		public void addRecipe(
				int timePerItem,
				ItemStack resources,
				FluidStack liquid
				) {
		}

		@Override
		public void addContainerRecipe(
				int timePerItem,
				ItemStack emptyContainer,
				@Nullable ItemStack remnants,
				float chance
				) {
		}
	}

	public static class DummyStillManager
	extends DummyCraftingProvider<IStillRecipe>
	implements IStillManager {

		@Override
		public void addRecipe(
				int cyclesPerUnit,
				FluidStack input,
				FluidStack output
				) {
		}
	}
}
