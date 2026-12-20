package dragonshoard.arboretum.core.render;

import javax.annotation.Nullable;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

public class TankRenderInfo {

    public static final TankRenderInfo EMPTY =
            new TankRenderInfo(FluidStack.EMPTY, EnumTankLevel.EMPTY);

    @Nullable
    private final FluidStack fluidStack;

    private final EnumTankLevel level;

    public TankRenderInfo(IFluidTank fluidTank) {
        this(
                fluidTank.getFluid(),
                EnumTankLevel.rateTankLevel(fluidTank)
        );
    }

    public TankRenderInfo(
            @Nullable FluidStack fluidStack,
            EnumTankLevel level) {

        this.fluidStack = fluidStack;
        this.level = level;
    }

    @Nullable
    public FluidStack getFluidStack() {
        return fluidStack;
    }

    public EnumTankLevel getLevel() {
        return level;
    }
}
