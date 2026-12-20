
package dragonshoard.arboretum.genetics.machine.incubator;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.MachineUtil;

import java.util.Random;

public class IncubatorRecipe implements IIncubatorRecipe {

    private final FluidStack input;

    @Nullable
    private final FluidStack output;

    private final ItemStack itemStack;

    private final float lossChance;

    private final float tickChance;

    private ItemStack outputStack;

    public IncubatorRecipe(
            ItemStack itemStack,
            final FluidStack input,
            @Nullable final FluidStack output,
            final float lossChance
    ) {
        this(itemStack, input, output, lossChance, 1.0F);
    }

    public IncubatorRecipe(
            ItemStack itemStack,
            final FluidStack input,
            @Nullable final FluidStack output,
            final float lossChance,
            final float chance
    ) {
        this.itemStack = itemStack;
        this.outputStack = ItemStack.EMPTY;
        this.input = input;
        this.output = output;
        this.lossChance = lossChance;
        this.tickChance = chance;
    }

    @Override
    public float getChance() {
        return this.tickChance;
    }

    @Override
    public float getLossChance() {
        return this.lossChance;
    }

    @Override
    public boolean isInputLiquid(@Nullable final FluidStack fluid) {
        return fluid != null && this.input.isFluidEqual(fluid);
    }

    @Override
    public boolean isInputLiquidSufficient(@Nullable final FluidStack fluid) {
        return fluid != null && fluid.getAmount() >= this.input.getAmount();
    }

    @Override
    public FluidStack getInput() {
        return this.input;
    }

    @Override
    @Nullable
    public FluidStack getOutput() {
        return this.output;
    }

    @Override
    public ItemStack getInputStack() {
        return this.itemStack;
    }

    @Override
    public ItemStack getExpectedOutput() {
        return this.outputStack;
    }

    @Override
    public void doTask(final MachineUtil machine) {
        machine.drainTank(
                Incubator.TANK_INPUT,
                this.input.getAmount()
        );

        if (this.output != null) {
            machine.fillTank(
                    Incubator.TANK_OUTPUT,
                    this.output
            );
        }

        this.outputStack = this.getOutputStack(machine);

        if (!this.outputStack.isEmpty()) {
            insertOutput(
                    machine.getInventory(),
                    this.outputStack.copy(),
                    false
            );
        }

        final Random rand = machine.getRandom();

        if (rand.nextFloat() < this.lossChance) {
            machine.decreaseStack(Incubator.SLOT_INCUBATOR, 1);
        }
    }

    public IncubatorRecipe setOutputStack(final ItemStack stack) {
        this.outputStack = stack;
        return this;
    }

    protected ItemStack getOutputStack(final MachineUtil util) {
        return this.getExpectedOutput();
    }

    @Override
    public boolean roomForOutput(final MachineUtil machine) {
        if (this.output != null && !machine.isTankEmpty(Incubator.TANK_OUTPUT)) {
            FluidStack currentFluid = machine.getFluid(Incubator.TANK_OUTPUT);

            if (currentFluid == null || !this.output.isFluidEqual(currentFluid)) {
                return false;
            }

            if (!machine.spaceInTank(
                    Incubator.TANK_OUTPUT,
                    this.output.getAmount()
            )) {
                return false;
            }
        }

        ItemStack result = this.getOutputStack(machine);

        if (result.isEmpty()) {
            return true;
        }

        ItemStack remaining = insertOutput(
                machine.getInventory(),
                result.copy(),
                true
        );

        return remaining.isEmpty();
    }

    /**
     * Inserts an output stack into the incubator's output slots.
     *
     * When simulate is true, the inventory is not modified.
     * Returns any stack that could not be inserted.
     */
    @Nullable
    private static ItemStack insertOutput(
            final Container inventory,
            final ItemStack stack,
            final boolean simulate
    ) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack remaining = stack.copy();

        for (int slot : Incubator.SLOT_OUTPUT) {
            if (remaining.isEmpty()) {
                break;
            }

            ItemStack existing = inventory.getItem(slot);

            if (existing.isEmpty()) {
                int amount = Math.min(
                        remaining.getCount(),
                        Math.min(
                                remaining.getMaxStackSize(),
                                inventory.getMaxStackSize()
                        )
                );

                if (!simulate) {
                    ItemStack inserted = remaining.copy();
                    inserted.setCount(amount);
                    inventory.setItem(slot, inserted);
                }

                remaining.shrink(amount);
            } else if (ItemStack.isSameItemSameTags(existing, remaining)) {
                int capacity = Math.min(
                        existing.getMaxStackSize(),
                        inventory.getMaxStackSize()
                ) - existing.getCount();

                if (capacity <= 0) {
                    continue;
                }

                int amount = Math.min(remaining.getCount(), capacity);

                if (!simulate) {
                    existing.grow(amount);
                    inventory.setItem(slot, existing);
                }

                remaining.shrink(amount);
            }
        }

        if (!simulate) {
            inventory.setChanged();
        }

        return remaining;
    }
}
