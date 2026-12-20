package dragonshoard.arboretum.core.fluids;

import net.minecraftforge.fluids.FluidStack;

public interface IFluidDefinition {

    int BUCKET_VOLUME = 1000;

    FluidStack get(int amount);

    default FluidStack get() {
        return get(BUCKET_VOLUME);
    }

    FluidType getType();
}