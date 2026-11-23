
package dragonshoard.binnie.extratrees.machines.brewery.recipes;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryCrafting;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryRecipe;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.utils.FluidStackUtil;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class BrewedGrainRecipe implements IBreweryRecipe {

    public static final FluidStack WATER = Binnie.LIQUID.getFluidStack(
            ManagerLiquid.WATER,
            FluidType.BUCKET_VOLUME
    );

    private final FluidStack output;
    private final String grainOreName;

    @Nullable
    private final String ingredientOreName;

    private final ItemStack yeast;

    public BrewedGrainRecipe(
            final FluidStack output,
            final String grainOreName,
            @Nullable final String ingredientOreName,
            final ItemStack specificYeast
    ) {
        this.output = output;
        this.grainOreName = grainOreName;
        this.ingredientOreName = ingredientOreName;
        this.yeast = specificYeast;
    }

    @Override
    @Nullable
    public FluidStack getOutput(final IBreweryCrafting crafting) {
        final FluidStack inputFluid = crafting.getInputFluid();

        if (inputFluid == null
                || WATER == null
                || !WATER.isFluidEqual(inputFluid)
                || !this.isIngredient(crafting.getIngredient())
                || !ItemStack.isSameItemSameTags(
                        this.yeast,
                        crafting.getYeast()
                )) {
            return null;
        }

        int grainCount = 0;

        for (final ItemStack stack : crafting.getInputGrains()) {
            if (stack == null || stack.isEmpty()) {
                return null;
            }

            if (this.isGrain(stack)) {
                grainCount++;
            }
        }

        if (grainCount >= 2) {
            return this.output.copy();
        }

        return null;
    }

    @Override
    public FluidStack getInput() {
        return WATER;
    }

    @Override
    public FluidStack getOutput() {
        return this.output;
    }

    @Override
    public Collection<Object> getInputs() {
        if (this.ingredientOreName == null) {
            return ImmutableList.of(this.grainOreName, this.yeast);
        }

        return ImmutableList.of(
                this.grainOreName,
                this.yeast,
                this.ingredientOreName
        );
    }

    @Override
    public Collection<Object> getOutputs() {
        return Collections.singleton(this.output);
    }

    @Override
    public boolean isIngredient(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return this.ingredientOreName == null;
        }

        return this.ingredientOreName != null
                && OreDictUtil.hasOreName(
                        itemStack,
                        this.ingredientOreName
                );
    }

    @Override
    public List<ItemStack> getIngredients() {
        if (this.ingredientOreName == null) {
            return Collections.emptyList();
        }

        return OreDictUtil.getOres(this.ingredientOreName);
    }

    @Override
    public boolean isGrain(final ItemStack itemStack) {
        return !itemStack.isEmpty()
                && OreDictUtil.hasOreName(
                        itemStack,
                        this.grainOreName
                );
    }

    @Override
    public List<ItemStack> getGrains() {
        return OreDictUtil.getOres(this.grainOreName);
    }

    @Override
    public ItemStack getYeast() {
        return this.yeast;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("grainOreName", this.grainOreName)
                .add("output", FluidStackUtil.toString(this.output))
                .add("ingredientOreName", this.ingredientOreName)
                .add("yeast", this.yeast)
                .toString();
    }
}
