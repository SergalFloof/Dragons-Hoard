
package dragonshoard.binnie.extratrees.machines.brewery.recipes;

import dragonshoard.forestry.api.arboriculture.recipes.IBreweryCrafting;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;
import dragonshoard.forestry.core.utils.FluidStackUtil;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class BreweryRecipe implements IBreweryRecipe {

    private final FluidStack input;
    private final FluidStack output;
    private final ItemStack yeast;

    public BreweryRecipe(
            final FluidStack input,
            final FluidStack output,
            final ItemStack specificYeast
    ) {
        this.input = input;
        this.output = output;
        this.yeast = specificYeast;
    }

    @Override
    @Nullable
    public FluidStack getOutput(final IBreweryCrafting crafting) {
        if (!ItemStack.isSameItemSameTags(
                this.yeast,
                crafting.getYeast()
        )) {
            return null;
        }

        if (!crafting.hasInputGrainsEmpty()) {
            return null;
        }

        if (!crafting.getIngredient().isEmpty()) {
            return null;
        }

        final FluidStack inputFluid = crafting.getInputFluid();

        if (inputFluid != null && this.input.isFluidEqual(inputFluid)) {
            return this.output.copy();
        }

        return null;
    }

    @Override
    public Collection<Object> getInputs() {
        return ImmutableList.of(this.input, this.yeast);
    }

    @Override
    public Collection<Object> getOutputs() {
        return Collections.singleton(this.output);
    }

    @Override
    public FluidStack getInput() {
        return this.input;
    }

    @Override
    public FluidStack getOutput() {
        return this.output;
    }

    @Override
    public boolean isGrain(final ItemStack itemStack) {
        return false;
    }

    @Override
    public List<ItemStack> getGrains() {
        return Collections.emptyList();
    }

    @Override
    public boolean isIngredient(final ItemStack itemStack) {
        return false;
    }

    @Override
    public List<ItemStack> getIngredients() {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getYeast() {
        return this.yeast;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("input", FluidStackUtil.toString(this.input))
                .add("output", FluidStackUtil.toString(this.output))
                .add("yeast", this.yeast)
                .toString();
    }
}
