
package dragonshoard.forestry.core.fluids;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import dragonshoard.forestry.core.utils.ItemStackUtil;

/**
 * Helper to slowly fill containers from a machine's internal tank.
 * Moves filled containers from the input slot to the output slot.
 */
public class ContainerFiller {

    private final FluidTank fluidTank;
    private final int fillingTime;
    private final Container inventory;
    private final int inputSlot;
    private final int outputSlot;

    private ItemStack usedInput = ItemStack.EMPTY;
    private int fillingProgress;

    public ContainerFiller(
            FluidTank fluidTank,
            int fillingTime,
            Container inventory,
            int inputSlot,
            int outputSlot) {

        this.fluidTank = fluidTank;
        this.fillingTime = Math.max(1, fillingTime);
        this.inventory = inventory;
        this.inputSlot = inputSlot;
        this.outputSlot = outputSlot;
    }

    public void updateServerSide() {
        ItemStack input = inventory.getItem(inputSlot);

        if (!ItemStackUtil.isIdenticalItem(usedInput, input)) {
            fillingProgress = 0;
            usedInput = input.copy();
        }

        if (usedInput.isEmpty()) {
            return;
        }

        FluidStack tankContents = fluidTank.getFluid();

        if (tankContents.isEmpty()) {
            return;
        }

        if (fillingProgress == 0) {
            FluidHelper.FillStatus canFill = FluidHelper.fillContainers(
                    fluidTank,
                    inventory,
                    inputSlot,
                    outputSlot,
                    tankContents.getFluid(),
                    false
            );

            if (canFill == FluidHelper.FillStatus.SUCCESS) {
                fillingProgress = 1;
            }
        } else {
            fillingProgress++;

            if (fillingProgress >= fillingTime) {
                FluidHelper.FillStatus filled = FluidHelper.fillContainers(
                        fluidTank,
                        inventory,
                        inputSlot,
                        outputSlot,
                        tankContents.getFluid(),
                        true
                );

                if (filled == FluidHelper.FillStatus.SUCCESS) {
                    fillingProgress = 0;
                }
            }
        }
    }

    public int getFillingProgress() {
        return fillingProgress;
    }
}
