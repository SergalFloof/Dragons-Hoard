package dragonshoard.core.util;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class CoreFluidUtil {
	
	public static boolean areFluidStacksEqual(
            @Nullable FluidStack fluidStack1,
            @Nullable FluidStack fluidStack2
    ) {
        boolean firstEmpty = fluidStack1 == null || fluidStack1.isEmpty();
        boolean secondEmpty = fluidStack2 == null || fluidStack2.isEmpty();

        if (firstEmpty || secondEmpty) {
            return firstEmpty == secondEmpty;
        }

        return fluidStack1.isFluidEqual(fluidStack2)
                && fluidStack1.getAmount() == fluidStack2.getAmount()
                && FluidStack.areFluidStackTagsEqual(fluidStack1, fluidStack2);
    }

    public static boolean canAcceptFluid(
            Level level,
            BlockPos pos,
            Direction direction,
            FluidStack fluid
    ) {
        LazyOptional<IFluidHandler> optional =
                FluidUtil.getFluidHandler(level, pos, direction);

        IFluidHandler handler = optional.orElse(null);
        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (handler.isFluidValid(tank, fluid)) {
                return true;
            }
        }

        return false;
    }
    
    public static boolean isFillableContainer(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (handler.getTankCapacity(tank) > 0) {
                return true;
            }
        }

        return false;
    }

    public static boolean isFillableContainerAndEmpty(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (handler.getTankCapacity(tank) > 0
                    && handler.getFluidInTank(tank).isEmpty()) {
                return true;
            }
        }

        return false;
    }
    
    public static ItemStack getEmptyContainer(ItemStack container) {
        ItemStack copy = container.copy();
        copy.setCount(1);

        IFluidHandler handler =
                FluidUtil.getFluidHandler(copy).orElse(null);

        if (handler == null) {
            return ItemStack.EMPTY;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (!handler.getFluidInTank(tank).isEmpty()
                    && !handler.drain(
                            Integer.MAX_VALUE,
                            IFluidHandler.FluidAction.EXECUTE
                    ).isEmpty()) {
                return copy;
            }
        }

        return ItemStack.EMPTY;
    }
    
    public static boolean isFillableContainerWithRoom(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (handler.getTankCapacity(tank) > 0
                    && handler.getFluidInTank(tank).getAmount()
                    < handler.getTankCapacity(tank)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isFillableEmptyContainer(ItemStack empty) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(empty).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (!handler.getFluidInTank(tank).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public static boolean isDrainableFilledContainer(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null || handler.getTanks() == 0) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack contents = handler.getFluidInTank(tank);

            if (contents.isEmpty()
                    || contents.getAmount() < handler.getTankCapacity(tank)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isDrainableContainer(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (!handler.getFluidInTank(tank).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public static boolean isEmpty(ItemStack container) {
        IFluidHandler handler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (handler == null) {
            return false;
        }

        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (!handler.getFluidInTank(tank).isEmpty()) {
                return false;
            }
        }

        return true;
    }

}
