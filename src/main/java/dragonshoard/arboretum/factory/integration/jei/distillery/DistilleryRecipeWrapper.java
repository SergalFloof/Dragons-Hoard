
package dragonshoard.arboretum.factory.integration.jei.distillery;

import net.minecraftforge.fluids.FluidStack;

public class DistilleryRecipeWrapper {

    private final int level;
    private final FluidStack input;
    private final FluidStack output;

    public DistilleryRecipeWrapper(int level, FluidStack input, FluidStack output) {
        this.level = level;
        this.input = input;
        this.output = output;
    }

    public int getLevel() {
        return level;
    }

    public FluidStack getInput() {
        return input;
    }

    public FluidStack getOutput() {
        return output;
    }
}
