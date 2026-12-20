package dragonshoard.arboretum.factory.recipes.jei.bottler;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class BottlerRecipeWrapper {
    private final ItemStack inputStack;
    private final FluidStack fluid;
    private final ItemStack outputStack;
    private final boolean fillRecipe;

    public BottlerRecipeWrapper(ItemStack inputStack, FluidStack fluid, ItemStack outputStack, boolean fillRecipe) {
        this.inputStack = inputStack.copy();
        this.fluid = fluid.copy();
        this.outputStack = outputStack.copy();
        this.fillRecipe = fillRecipe;
    }

    public ItemStack getInputStack() {
        return inputStack;
    }

    public FluidStack getFluid() {
        return fluid;
    }

    public ItemStack getOutputStack() {
        return outputStack;
    }

    public boolean isFillRecipe() {
        return fillRecipe;
    }
}
