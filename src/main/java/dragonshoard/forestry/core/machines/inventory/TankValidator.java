package dragonshoard.forestry.core.machines.inventory;


import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

public abstract class TankValidator extends Validator<FluidStack> {

    @Override
    public abstract boolean isValid(FluidStack stack);

    public static class Basic extends TankValidator {

        private final Fluid fluid;

        public Basic(Fluid fluid) {
            this.fluid = fluid;
        }

        @Override
        public boolean isValid(FluidStack stack) {
            return !stack.isEmpty()
                    && new FluidStack(this.fluid, 1).isFluidEqual(stack);
        }

        @Override
        public String getTooltip() {
            return new FluidStack(this.fluid, 1)
                    .getDisplayName()
                    .getString();
        }
    }
}