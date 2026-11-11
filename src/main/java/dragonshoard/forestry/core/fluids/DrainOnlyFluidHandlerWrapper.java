
package dragonshoard.forestry.core.fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class DrainOnlyFluidHandlerWrapper implements IFluidHandler {

    private final IFluidHandler internalFluidHandler;

    public DrainOnlyFluidHandlerWrapper(IFluidHandler internalFluidHandler) {
        this.internalFluidHandler = internalFluidHandler;
    }

    @Override
    public int getTanks() {
        return internalFluidHandler.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return internalFluidHandler.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return internalFluidHandler.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return false;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return internalFluidHandler.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return internalFluidHandler.drain(maxDrain, action);
    }
}
