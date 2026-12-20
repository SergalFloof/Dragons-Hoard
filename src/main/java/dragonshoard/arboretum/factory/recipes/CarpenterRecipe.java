package dragonshoard.arboretum.factory.recipes;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.recipes.ICarpenterRecipe;
import dragonshoard.arboretum.api.recipes.IDescriptiveRecipe;
import dragonshoard.arboretum.core.recipes.ShapedRecipeCustom;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public class CarpenterRecipe implements ICarpenterRecipe {

	private final int packagingTime;
	@Nullable
	private final FluidStack liquid;
	private final ItemStack box;
	private final ShapedRecipeCustom internal;

	public CarpenterRecipe(int packagingTime, @Nullable FluidStack liquid, ItemStack box, ShapedRecipeCustom internal) {
		Preconditions.checkNotNull(box);
		Preconditions.checkNotNull(internal);
		this.packagingTime = packagingTime;
		this.liquid = liquid;
		this.box = box;
		this.internal = internal;
	}

	@Override
	public int getPackagingTime() {
		return packagingTime;
	}

	@Override
	public ItemStack getBox() {
		return box;
	}

	@Override
	@Nullable
	public FluidStack getFluidResource() {
		return liquid;
	}

	@Override
	public IDescriptiveRecipe getCraftingGridRecipe() {
		return internal;
	}
}
