
package dragonshoard.binnie.extratrees.machines.distillery.recipes;


import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryRecipe;
import dragonshoard.forestry.core.utils.FluidStackUtil;

import com.google.common.base.MoreObjects;

import net.minecraftforge.fluids.FluidStack;

import java.util.Collection;
import java.util.Collections;

public class DistilleryRecipe implements IDistilleryRecipe {

    private final FluidStack input;
    private final FluidStack output;
    private final int level;

    public DistilleryRecipe(
            final FluidStack input,
            final FluidStack output,
            final int level
    ) {
        this.input = input;
        this.output = output;
        this.level = level;
    }

    @Override
    public FluidStack getOutput() {
        return this.output;
    }

    @Override
    public FluidStack getInput() {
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
    public int getLevel() {
        return this.level;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("input", FluidStackUtil.toString(this.input))
                .add("output", FluidStackUtil.toString(this.output))
                .add("level", this.level)
                .toString();
    }
}
