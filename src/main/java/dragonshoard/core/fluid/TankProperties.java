
package dragonshoard.core.fluid;

import javax.annotation.Nonnull;

import net.minecraftforge.fluids.FluidStack;

public class TankProperties {

    private final Tank tank;
    private final boolean canFill;
    private final boolean canDrain;

    public TankProperties(
            @Nonnull Tank tank,
            boolean canFill,
            boolean canDrain
    ) {
        this.tank = tank;
        this.canFill = canFill;
        this.canDrain = canDrain;
    }

    public FluidStack getContents() {
        FluidStack fluid = tank.getFluid();
        return fluid.isEmpty() ? FluidStack.EMPTY : fluid.copy();
    }

    public int getCapacity() {
        return tank.getCapacity();
    }

    public boolean canFill() {
        return canFill;
    }

    public boolean canDrain() {
        return canDrain;
    }

    public boolean canFillFluidType(FluidStack fluid) {
        return canFill && tank.canFillFluidType(fluid);
    }

    public boolean canDrainFluidType(FluidStack fluid) {
        return canDrain && fluid != null && !fluid.isEmpty()
                && !tank.getFluid().isEmpty()
                && tank.getFluid().isFluidEqual(fluid);
    }
}
