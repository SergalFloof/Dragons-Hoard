
package dragonshoard.arboretum.core.fluids;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.Container;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import dragonshoard.core.util.CoreFluidUtil;
import dragonshoard.core.util.CoreItemStackUtil;

public final class FluidHelper {

    private FluidHelper() {
    }

    

    public enum FillStatus {
        SUCCESS, INVALID_INPUT, NO_FLUID, NO_SPACE, NO_SPACE_FLUID
    }

    public static FillStatus fillContainers(
            IFluidHandler fluidHandler,
            Container inventory,
            int inputSlot,
            int outputSlot,
            Fluid fluidToFill,
            boolean doFill
    ) {
        return fillContainers(
                fluidHandler,
                inventory,
                inputSlot,
                outputSlot,
                fluidToFill,
                CoreFluidUtil.getEmptyContainer(inventory.getItem(inputSlot)),
                doFill
        );
    }

    public static FillStatus fillContainers(
            IFluidHandler fluidHandler,
            Container inventory,
            int inputSlot,
            int outputSlot,
            Fluid fluidToFill,
            ItemStack emptyStack,
            boolean doFill
    ) {
        ItemStack input = inventory.getItem(inputSlot);
        if (input.isEmpty()) {
            return FillStatus.INVALID_INPUT;
        }

        ItemStack output = inventory.getItem(outputSlot);

        ItemStack filled = input.copy();
        filled.setCount(1);

        if (emptyStack.isEmpty()) {
            emptyStack = filled.copy();
        }

        IFluidHandlerItem filledHandler =
                FluidUtil.getFluidHandler(filled).orElse(null);
        IFluidHandlerItem emptyHandler =
                FluidUtil.getFluidHandler(emptyStack).orElse(null);

        if (filledHandler == null || emptyHandler == null) {
            return FillStatus.INVALID_INPUT;
        }

        int emptyCapacity = emptyHandler.fill(
                new FluidStack(fluidToFill, Integer.MAX_VALUE),
                IFluidHandler.FluidAction.SIMULATE
        );

        int filledCapacity = filledHandler.fill(
                new FluidStack(fluidToFill, Integer.MAX_VALUE),
                IFluidHandler.FluidAction.SIMULATE
        );

        if (filledCapacity <= 0 && emptyCapacity <= 0) {
            return FillStatus.INVALID_INPUT;
        }

        int containerCapacity = Math.max(filledCapacity, emptyCapacity);
        FluidStack canDrain = fluidHandler.drain(
                new FluidStack(fluidToFill, containerCapacity),
                IFluidHandler.FluidAction.SIMULATE
        );

        if (canDrain.isEmpty()) {
            return FillStatus.NO_FLUID;
        }

        if (filledHandler.fill(
                canDrain,
                IFluidHandler.FluidAction.EXECUTE
        ) <= 0) {
            return FillStatus.NO_FLUID;
        }

        FluidStack fluidInContainer = filledHandler.drain(
                Integer.MAX_VALUE,
                IFluidHandler.FluidAction.SIMULATE
        );

        filled = filledHandler.getContainer();

        boolean moveToOutput = fluidInContainer.getAmount() >= containerCapacity;

        if (moveToOutput) {
            if (!output.isEmpty()
                    && (output.getCount() >= output.getMaxStackSize()
                    || !CoreItemStackUtil.areItemStacksEqualIgnoreCount(filled, output))) {
                return FillStatus.NO_SPACE;
            }
        } else if (input.getCount() > 1) {
            return FillStatus.NO_SPACE;
        }

        if (doFill) {
            fluidHandler.drain(canDrain, IFluidHandler.FluidAction.EXECUTE);

            if (moveToOutput) {
                if (output.isEmpty()) {
                    inventory.setItem(outputSlot, filled);
                } else {
                    output.grow(1);
                }
                inventory.removeItem(inputSlot, 1);
            } else {
                inventory.setItem(inputSlot, filled);
            }

            inventory.setChanged();
        }

        return FillStatus.SUCCESS;
    }

    public static boolean drainContainers(
            IFluidHandler fluidHandler,
            Container inventory,
            int inputSlot
    ) {
        ItemStack input = inventory.getItem(inputSlot);
        if (input.isEmpty()) {
            return false;
        }

        // Work on one item only. Forestry's cans are consumable, so an
        // emptied can disappears rather than producing an empty container.
        ItemStack singleContainer = input.copy();
        singleContainer.setCount(1);

        IFluidHandlerItem containerHandler =
                FluidUtil.getFluidHandler(singleContainer).orElse(null);

        if (containerHandler == null) {
            return false;
        }

        FluidStack contained = containerHandler.drain(
                Integer.MAX_VALUE,
                IFluidHandler.FluidAction.SIMULATE
        );

        if (contained.isEmpty()) {
            return false;
        }

        // Only transfer when the destination can accept the entire contents.
        // This avoids losing fluid if a consumable container is only partly
        // drained.
        int simulatedAmount = fluidHandler.fill(
                contained,
                IFluidHandler.FluidAction.SIMULATE
        );

        if (simulatedAmount < contained.getAmount()) {
            return false;
        }

        int filledAmount = fluidHandler.fill(
                contained,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (filledAmount != contained.getAmount()) {
            return false;
        }

        FluidStack drained = containerHandler.drain(
                filledAmount,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (drained.getAmount() != filledAmount) {
            return false;
        }

        ItemStack remainingContainer = containerHandler.getContainer();

        if (!remainingContainer.isEmpty()) {
            inventory.setItem(inputSlot, remainingContainer);
        } else {
            inventory.removeItem(inputSlot, 1);
        }

        inventory.setChanged();
        return true;
    }

    public static FillStatus drainContainers(
            IFluidHandler fluidHandler,
            Container inventory,
            int inputSlot,
            int outputSlot,
            boolean doDrain
    ) {
        ItemStack input = inventory.getItem(inputSlot);
        if (input.isEmpty()) {
            return FillStatus.INVALID_INPUT;
        }

        ItemStack output = inventory.getItem(outputSlot);

        FluidActionResult simulated = FluidUtil.tryEmptyContainer(
                input,
                fluidHandler,
                FluidType.BUCKET_VOLUME,
                null,
                false
        );

        if (!simulated.isSuccess()) {
            return FillStatus.INVALID_INPUT;
        }

        ItemStack drainedSimulated = simulated.getResult();

        boolean hasSpace = output.isEmpty()
                || drainedSimulated.isEmpty()
                || (CoreItemStackUtil.isIdenticalItem(output, drainedSimulated)
                && output.getCount() + drainedSimulated.getCount()
                <= output.getMaxStackSize());

        if (!hasSpace) {
            return FillStatus.NO_SPACE;
        }

        if (doDrain) {
            FluidActionResult result = FluidUtil.tryEmptyContainer(
                    input,
                    fluidHandler,
                    FluidType.BUCKET_VOLUME,
                    null,
                    true
            );

            if (!result.isSuccess()) {
                return FillStatus.INVALID_INPUT;
            }

            ItemStack drained = result.getResult();

            if (!drained.isEmpty()) {
                ItemStack newStack = drained.copy();

                if (!output.isEmpty()) {
                    newStack.grow(output.getCount());
                }

                if (!CoreFluidUtil.isFillableContainer(newStack)
                        || CoreFluidUtil.isFillableContainerAndEmpty(newStack)) {
                    inventory.setItem(outputSlot, newStack);
                    inventory.removeItem(inputSlot, 1);
                }

                if (CoreFluidUtil.isDrainableContainer(newStack) && !CoreFluidUtil.isEmpty(newStack)) {
                    inventory.setItem(inputSlot, newStack);
                }
            } else {
                inventory.removeItem(inputSlot, 1);
            }

            inventory.setChanged();
        }

        return FillStatus.SUCCESS;
    }

    

    

    
}