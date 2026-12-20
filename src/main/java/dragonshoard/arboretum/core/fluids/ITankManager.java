
package dragonshoard.arboretum.core.fluids;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ITankManager extends IFluidHandler {

    void containerAdded(AbstractContainerMenu container);

    void sendTankUpdate(
            AbstractContainerMenu container,
            List<DataSlot> tankData);

    void containerRemoved(AbstractContainerMenu container);

    IFluidTank getTank(int tankIndex);

    boolean canFillFluidType(FluidStack fluidStack);

    boolean canDrainFluidType(FluidStack fluidStack);

    /**
     * Processes a tank update received by the client.
     */
    @OnlyIn(Dist.CLIENT)
    void processTankUpdate(int tankIndex, @Nullable FluidStack contents);
}
