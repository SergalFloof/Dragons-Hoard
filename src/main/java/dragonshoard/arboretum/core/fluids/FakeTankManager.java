
package dragonshoard.arboretum.core.fluids;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class FakeTankManager implements ITankManager {

    public static final FakeTankManager instance = new FakeTankManager();

    private static final IFluidTank EMPTY_TANK = new FluidTank(0);

    private FakeTankManager() {
    }

    @Override
    public void containerAdded(AbstractContainerMenu container) {
    }

    @Override
    public void sendTankUpdate(
            AbstractContainerMenu container,
            List<DataSlot> tankData) {
    }

    @Override
    public void containerRemoved(AbstractContainerMenu container) {
    }

    @Override
    public IFluidTank getTank(int tankIndex) {
        return EMPTY_TANK;
    }

    @Override
    public boolean canFillFluidType(FluidStack fluidStack) {
        return false;
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluidStack) {
        return false;
    }

    @Override
    public void processTankUpdate(int tankIndex, @Nullable FluidStack contents) {
    }

    @Override
    public int getTanks() {
        return 0;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return 0;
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
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
