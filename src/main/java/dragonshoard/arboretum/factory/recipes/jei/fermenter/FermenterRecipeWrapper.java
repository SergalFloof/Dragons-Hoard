package dragonshoard.arboretum.factory.recipes.jei.fermenter;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.fuels.FermenterFuel;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.api.recipes.IFermenterRecipe;
import dragonshoard.arboretum.api.recipes.IVariableFermentable;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeWrapper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class FermenterRecipeWrapper extends ForestryRecipeWrapper<IFermenterRecipe> {
    private final ItemStack fermentable;

    public FermenterRecipeWrapper(IFermenterRecipe recipe, ItemStack fermentable) {
        super(recipe);
        this.fermentable = fermentable.copy();
    }

    public ItemStack getFermentable() {
        return fermentable;
    }

    public List<ItemStack> getFuelInputs() {
        List<ItemStack> fuels = new ArrayList<>();
        if (FuelManager.fermenterFuel != null) {
            for (FermenterFuel fuel : FuelManager.fermenterFuel.values()) {
                fuels.add(fuel.getItem().copy());
            }
        }
        return fuels;
    }

    public FluidStack getFluidInput() {
        FluidStack input = getRecipe().getFluidResource().copy();
        input.setAmount(getRecipe().getFermentationValue());
        return input;
    }

    public FluidStack getFluidOutput() {
        int amount = Math.round(getRecipe().getFermentationValue() * getRecipe().getModifier());
        if (fermentable.getItem() instanceof IVariableFermentable variable) {
            amount *= variable.getFermentationModifier(fermentable);
        }
        return new FluidStack(getRecipe().getOutput(), amount);
    }
}
