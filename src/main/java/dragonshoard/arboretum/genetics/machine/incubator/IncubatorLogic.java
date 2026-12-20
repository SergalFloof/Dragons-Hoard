
package dragonshoard.arboretum.genetics.machine.incubator;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.MachineErrorCode;
import dragonshoard.arboretum.core.machines.power.ComponentProcessIndefinate;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;

import java.util.Random;

public class IncubatorLogic extends ComponentProcessIndefinate implements IProcess {

    @Nullable
    private IIncubatorRecipe recipe;

    private final Random rand;

    private boolean roomForOutput;

    public IncubatorLogic(final Machine machine) {
        super(machine, ConfigurationMain.incubatorEnergy.get());

        this.recipe = null;
        this.rand = new Random();
        this.roomForOutput = true;
    }

    private static boolean isStackValid(
            final ItemStack stack,
            final IIncubatorRecipe recipe
    ) {
        ItemStack input = recipe.getInputStack();

        return !stack.isEmpty()
                && !input.isEmpty()
                && ItemStack.isSameItemSameTags(input, stack);
    }

    @Override
    public ErrorState canWork() {
        if (this.recipe == null) {
            return new ErrorState(MachineErrorCode.NO_RECIPE);
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (this.recipe != null) {
            if (!this.recipe.isInputLiquidSufficient(
                    this.getUtil().getFluid(Incubator.TANK_INPUT)
            )) {
                return new ErrorState(
                        GeneticsErrorCode.INCUBATOR_INSUFFICIENT_LIQUID,
                        Incubator.TANK_INPUT
                );
            }

            if (!this.roomForOutput) {
                return new ErrorState(
                        MachineErrorCode.NO_SPACE_TANK,
                        Incubator.TANK_OUTPUT
                );
            }
        }

        return super.canProgress();
    }

    @Override
    protected void onTickTask() {
        if (this.recipe != null
                && this.rand.nextInt(20) == 0
                && this.rand.nextFloat() < this.recipe.getChance()) {
            this.recipe.doTask(this.getUtil());
        }
    }

    @Override
    public boolean inProgress() {
        return this.recipe != null;
    }

    @Nullable
    private IIncubatorRecipe getRecipe(
            final ItemStack stack,
            final FluidStack liquid
    ) {
        for (IIncubatorRecipe recipe : Incubator.getRecipes()) {
            boolean rightLiquid = recipe.isInputLiquid(liquid);
            boolean rightItem = isStackValid(stack, recipe);

            if (rightLiquid && rightItem) {
                return recipe;
            }
        }

        return null;
    }

    @Override
    public void onInventoryUpdate() {
        super.onInventoryUpdate();

        if (!this.getUtil().isServer()) {
            return;
        }

        MachineUtil util = this.getUtil();

        FluidStack liquid = util.getFluid(Incubator.TANK_INPUT);
        ItemStack incubator = util.getStack(Incubator.SLOT_INCUBATOR);

        this.checkAvailability(liquid, incubator);
        this.addSameFromInputToIncubator(incubator);

        if (this.recipe == null && liquid != null) {
            if (!incubator.isEmpty()) {
                IIncubatorRecipe currentRecipe =
                        this.getRecipe(incubator, liquid);

                if (currentRecipe != null) {
                    this.recipe = currentRecipe;
                }
            }

            if (this.recipe == null) {
                IIncubatorRecipe potential = null;
                int potentialSlot = -1;

                for (int slot : Incubator.SLOT_QUEUE) {
                    ItemStack stack = util.getStack(slot);

                    if (stack.isEmpty()) {
                        continue;
                    }

                    for (IIncubatorRecipe candidate : Incubator.getRecipes()) {
                        boolean rightLiquid = candidate.isInputLiquid(liquid);
                        boolean rightItem = isStackValid(stack, candidate);

                        if (rightLiquid && rightItem) {
                            potential = candidate;
                            potentialSlot = slot;
                            break;
                        }
                    }

                    if (potential != null) {
                        break;
                    }
                }

                if (potential != null && this.tryEmptyIncubator(incubator)) {
                    ItemStack queuedStack = util.getStack(potentialSlot);

                    this.recipe = potential;
                    util.setStack(potentialSlot, ItemStack.EMPTY);
                    util.setStack(Incubator.SLOT_INCUBATOR, queuedStack);
                }
            }
        }

        if (this.recipe != null) {
            this.roomForOutput = this.recipe.roomForOutput(util);
        }
    }

    private void addSameFromInputToIncubator(ItemStack incubator) {
        if (incubator.isEmpty()
                || incubator.getCount() >= incubator.getMaxStackSize()) {
            return;
        }

        MachineUtil util = this.getUtil();

        for (int slot : Incubator.SLOT_QUEUE) {
            ItemStack queuedStack = util.getStack(slot);

            if (queuedStack.isEmpty()
                    || !ItemStack.isSameItemSameTags(queuedStack, incubator)) {
                continue;
            }

            int space = incubator.getMaxStackSize() - incubator.getCount();

            if (space <= 0) {
                break;
            }

            int amount = Math.min(space, queuedStack.getCount());

            incubator.grow(amount);
            queuedStack.shrink(amount);

            util.setStack(slot, queuedStack);
            util.setStack(Incubator.SLOT_INCUBATOR, incubator);

            if (incubator.getCount() >= incubator.getMaxStackSize()) {
                break;
            }
        }
    }

    private void checkAvailability(
            @Nullable final FluidStack liquid,
            final ItemStack incubator
    ) {
        if (this.recipe != null
                && (incubator.isEmpty()
                || liquid == null
                || !this.recipe.isInputLiquid(liquid)
                || !isStackValid(incubator, this.recipe))) {
            this.recipe = null;
        }
    }

    private boolean tryEmptyIncubator(final ItemStack incubator) {
        if (incubator.isEmpty()) {
            return true;
        }

        Container inventory = this.getUtil().getInventory();

        ItemStack remaining = insertIntoOutputSlots(
                inventory,
                incubator.copy()
        );

        this.getUtil().setStack(
                Incubator.SLOT_INCUBATOR,
                remaining
        );

        return remaining.isEmpty();
    }

    /**
     * Moves as much of the supplied stack as possible into the
     * incubator output slots and returns anything left over.
     */
    private static ItemStack insertIntoOutputSlots(
            final Container inventory,
            final ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack remaining = stack.copy();

        // First merge with matching stacks.
        for (int slot : Incubator.SLOT_OUTPUT) {
            if (remaining.isEmpty()) {
                break;
            }

            ItemStack existing = inventory.getItem(slot);

            if (existing.isEmpty()
                    || !ItemStack.isSameItemSameTags(existing, remaining)) {
                continue;
            }

            int capacity = Math.min(
                    existing.getMaxStackSize(),
                    inventory.getMaxStackSize()
            ) - existing.getCount();

            if (capacity <= 0) {
                continue;
            }

            int amount = Math.min(capacity, remaining.getCount());

            existing.grow(amount);
            remaining.shrink(amount);

            inventory.setItem(slot, existing);
        }

        // Then use empty output slots.
        for (int slot : Incubator.SLOT_OUTPUT) {
            if (remaining.isEmpty()) {
                break;
            }

            if (!inventory.getItem(slot).isEmpty()) {
                continue;
            }

            int amount = Math.min(
                    remaining.getCount(),
                    Math.min(
                            remaining.getMaxStackSize(),
                            inventory.getMaxStackSize()
                    )
            );

            ItemStack inserted = remaining.copy();
            inserted.setCount(amount);

            inventory.setItem(slot, inserted);
            remaining.shrink(amount);
        }

        inventory.setChanged();

        return remaining;
    }
}
