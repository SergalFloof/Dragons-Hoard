package dragonshoard.arboretum.core.machines.inventory;


import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.function.Predicate;

public abstract class TankValidator extends Validator<FluidStack> {

    @Override
    public abstract boolean isValid(FluidStack stack);

    /**
     * Reusable predicate-backed validator for fluid inputs and outputs.
     */
    public static class Custom extends TankValidator {
        private final Predicate<FluidStack> predicate;
        private final String tooltip;

        public Custom(
                final Predicate<FluidStack> predicate,
                final String tooltip
        ) {
            this.predicate = predicate;
            this.tooltip = tooltip;
        }

        @Override
        public boolean isValid(final FluidStack stack) {
            return stack != null
                    && !stack.isEmpty()
                    && this.predicate.test(stack);
        }

        @Override
        public String getTooltip() {
            return this.tooltip;
        }
    }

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