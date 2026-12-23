package dragonshoard.api.pipes.core;

import javax.annotation.Nullable;

import dragonshoard.api.core.IFluidFilter;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResultHolder;
import net.minecraftforge.fluids.FluidStack;

public interface IFlowFluid {

    @Nullable
    @Deprecated
    default FluidStack tryExtractFluid(
            int millibuckets,
            Direction from,
            FluidStack filter
    ) {
        return tryExtractFluid(millibuckets, from, filter, false);
    }

    @Nullable
    FluidStack tryExtractFluid(
            int millibuckets,
            Direction from,
            FluidStack filter,
            boolean simulate
    );

    @Deprecated
    default InteractionResultHolder<FluidStack> tryExtractFluidAdv(
            int millibuckets,
            Direction from,
            IFluidFilter filter
    ) {
        return tryExtractFluidAdv(millibuckets, from, filter, false);
    }

    InteractionResultHolder<FluidStack> tryExtractFluidAdv(
            int millibuckets,
            Direction from,
            IFluidFilter filter,
            boolean simulate
    );

    int insertFluidsForce(
            FluidStack fluidStack,
            @Nullable Direction from,
            boolean simulate
    );

    @Nullable
    FluidStack extractFluidsForce(
            int millibuckets,
            int tank,
            @Nullable Direction from,
            boolean simulate
    );
}