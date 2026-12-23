package dragonshoard.api.core;

import net.minecraftforge.fluids.FluidStack;

public interface IFluidFilter {
  boolean matches(FluidStack paramFluidStack);
}
