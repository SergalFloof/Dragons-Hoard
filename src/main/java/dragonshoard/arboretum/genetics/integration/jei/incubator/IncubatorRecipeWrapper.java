
package dragonshoard.arboretum.genetics.integration.jei.incubator;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.genetics.machine.incubator.IIncubatorRecipe;

public class IncubatorRecipeWrapper {

    private final FluidStack fluidInput;

    @Nullable
    private final FluidStack fluidOutput;

    private final ItemStack itemInput;
    private final ItemStack itemOutput;
    private final float lossChance;

    public IncubatorRecipeWrapper(IIncubatorRecipe recipe) {
        this.fluidInput = recipe.getInput().copy();

        FluidStack output = recipe.getOutput();
        this.fluidOutput = output == null ? null : output.copy();

        this.itemInput = recipe.getInputStack().copy();
        this.itemOutput = recipe.getExpectedOutput().copy();
        this.lossChance = recipe.getLossChance();
    }

    public FluidStack getFluidInput() {
        return fluidInput.copy();
    }

    @Nullable
    public FluidStack getFluidOutput() {
        return fluidOutput == null ? null : fluidOutput.copy();
    }

    public ItemStack getItemInput() {
        return itemInput.copy();
    }

    public ItemStack getItemOutput() {
        return itemOutput.copy();
    }

    public float getLossChance() {
        return lossChance;
    }
}
