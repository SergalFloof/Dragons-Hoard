package dragonshoard.api.core;

import javax.annotation.Nullable;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public interface IFluidHandlerAdv extends IFluidHandler {
  @Nullable
  FluidStack drain(IFluidFilter paramIFluidFilter, int paramInt, boolean paramBoolean);
}
