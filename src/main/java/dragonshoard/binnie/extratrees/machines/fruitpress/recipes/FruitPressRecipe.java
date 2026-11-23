
package dragonshoard.binnie.extratrees.machines.fruitpress.recipes;


import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressRecipe;
import dragonshoard.forestry.core.utils.FluidStackUtil;

import com.google.common.base.MoreObjects;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import java.util.Collection;
import java.util.Collections;

public class FruitPressRecipe implements IFruitPressRecipe {

    private final ItemStack input;
    private final FluidStack output;

    public FruitPressRecipe(
            final ItemStack input,
            final FluidStack output
    ) {
        this.input = input;
        this.output = output;
    }

    @Override
    public FluidStack getOutput() {
        return this.output;
    }

    @Override
    public ItemStack getInput() {
        return this.input;
    }

    @Override
    public Collection<Object> getInputs() {
        return Collections.singleton(this.input);
    }

    @Override
    public Collection<Object> getOutputs() {
        return Collections.singleton(this.output);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("input", this.input)
                .add("output", FluidStackUtil.toString(this.output))
                .toString();
    }
}
