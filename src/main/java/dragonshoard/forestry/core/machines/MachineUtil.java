package dragonshoard.forestry.core.machines;

import dragonshoard.binnie.core.machines.IMachine;
import dragonshoard.binnie.core.machines.inventory.IChargedSlots;
import dragonshoard.binnie.core.machines.power.IPoweredMachine;
import dragonshoard.binnie.core.machines.power.IProcess;
import dragonshoard.binnie.core.machines.power.ITankMachine;
import dragonshoard.binnie.core.machines.power.PowerSystem;
import dragonshoard.forestry.core.utils.datastructures.ItemStackSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MachineUtil {

    private static final RandomSource DAMAGE_RANDOM = RandomSource.create();

    private final IMachine machine;

    public MachineUtil(IMachine machine) {
        this.machine = machine;
    }

    public Container getInventory() {
        return this.machine.getInterface(Container.class);
    }

    public ITankMachine getTankContainer() {
        return this.machine.getInterface(ITankMachine.class);
    }

    public IPoweredMachine getPoweredMachine() {
        return this.machine.getInterface(IPoweredMachine.class);
    }

    public boolean isSlotEmpty(int slot) {
        return this.getInventory().getItem(slot).isEmpty();
    }

    public IFluidTank getTank(int id) {
        return this.getTankContainer().getTanks()[id];
    }

    public boolean spaceInTank(int id, int amount) {
        IFluidTank tank = this.getTank(id);
        int space = tank.getCapacity() - tank.getFluidAmount();
        return amount <= space;
    }

    public ItemStack getStack(int slot) {
        return this.getInventory().getItem(slot);
    }

    public void deleteStack(int slot) {
        this.setStack(slot, ItemStack.EMPTY);
    }

    public ItemStack decreaseStack(int slot, int amount) {
        return this.getInventory().removeItem(slot, amount);
    }

    public void setStack(int slot, ItemStack stack) {
        this.getInventory().setItem(slot, stack);
    }

    public void fillTank(int id, FluidStack liquidStack) {
        this.getTank(id).fill(liquidStack, IFluidHandler.FluidAction.EXECUTE);
    }

    public void addStack(int slot, ItemStack addition) {
        ItemStack merge = this.getStack(slot);

        if (merge.isEmpty()) {
            this.setStack(slot, addition);
        } else if (ItemStack.isSameItemSameTags(merge, addition)
                && merge.getCount() + addition.getCount() <= merge.getMaxStackSize()) {
            merge.grow(addition.getCount());
            this.setStack(slot, merge);
        }
    }

    @Nullable
    public FluidStack drainTank(int tank, int amount) {
        return this.getTank(tank).drain(amount, IFluidHandler.FluidAction.EXECUTE);
    }

    public boolean liquidInTank(int tankIndex, int amount) {
        FluidStack drain = this.getTank(tankIndex).drain(
                amount,
                IFluidHandler.FluidAction.SIMULATE
        );

        return !drain.isEmpty() && drain.getAmount() == amount;
    }

    public void damageItem(ItemStack item, int slot, int damage) {
        if (damage < 0) {
            item.setDamageValue(Math.max(0, item.getDamageValue() + damage));
        } else if (item.hurt(damage, DAMAGE_RANDOM, null)) {
            this.setStack(slot, ItemStack.EMPTY);
            return;
        }

        this.setStack(slot, item);
    }

    public boolean isTankEmpty(int tankInput) {
        return this.getTank(tankInput).getFluidAmount() == 0;
    }

    @Nullable
    public FluidStack getFluid(int tankInput) {
        return this.getTank(tankInput).getFluid();
    }

    public ItemStack[] getStacks(int[] slots) {
        return getStacks(slots, false);
    }

    public ItemStack[] getStacks(int[] slots, boolean copy) {
        ItemStack[] stacks = new ItemStack[slots.length];

        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = this.getStack(slots[i]);

            if (copy) {
                stack = stack.copy();
            }

            stacks[i] = stack;
        }

        return stacks;
    }

    public boolean hasIngredients(int[] recipe, int[] inventory) {
        ItemStackSet requiredStacks = new ItemStackSet();
        Collections.addAll(requiredStacks, this.getStacks(recipe));

        ItemStackSet inventoryStacks = new ItemStackSet();
        Collections.addAll(inventoryStacks, this.getStacks(inventory));

        requiredStacks.removeAll(inventoryStacks);
        return requiredStacks.isEmpty();
    }

    public boolean removeIngredients(int[] recipe, int[] inventorySlots) {
        if (!hasIngredients(recipe, inventorySlots)) {
            return false;
        }

        List<ItemStack> requiredStacks = this.getNonEmptyStacks(recipe, true);

        for (ItemStack requiredStack : requiredStacks) {
            Container inventory = this.getInventory();

            for (int slot : inventorySlots) {
                ItemStack stackInSlot = this.getStack(slot);

                if (!stackInSlot.isEmpty()
                        && ItemStack.isSameItemSameTags(requiredStack, stackInSlot)) {

                    if (requiredStack.getCount() >= stackInSlot.getCount()) {
                        requiredStack.shrink(stackInSlot.getCount());
                        inventory.removeItemNoUpdate(slot);
                    } else {
                        stackInSlot.shrink(requiredStack.getCount());
                        requiredStack.setCount(0);
                        break;
                    }
                }
            }
        }

        return true;
    }

    public void useEnergyMJ(float powerUsage) {
        this.getPoweredMachine().getInterface().useEnergy(
                PowerSystem.MJ, powerUsage, true
        );
    }

    public boolean hasEnergyMJ(float powerUsage) {
        return this.getPoweredMachine().getInterface().useEnergy(
                PowerSystem.MJ, powerUsage, false
        ) >= powerUsage;
    }

    public float getSlotCharge(int slot) {
        return this.machine.getInterface(IChargedSlots.class).getCharge(slot);
    }

    public void useCharge(int slot, float loss) {
        this.machine.getInterface(IChargedSlots.class).alterCharge(slot, -loss);
    }

    public Random getRandom() {
        return new Random();
    }

    public void refreshBlock() {
        BlockPos pos = this.machine.getTileEntity().getBlockPos();
        Level world = this.machine.getWorld();
        BlockState blockState = world.getBlockState(pos);

        world.sendBlockUpdated(pos, blockState, blockState, 0);
    }

    public IProcess getProcess() {
        return this.machine.getInterface(IProcess.class);
    }

    public NonNullList<ItemStack> getNonEmptyStacks(int[] slots) {
        return getNonEmptyStacks(slots, false);
    }

    public NonNullList<ItemStack> getNonEmptyStacks(int[] slots, boolean copy) {
        NonNullList<ItemStack> stacks = NonNullList.create();

        for (ItemStack stack : this.getStacks(slots, copy)) {
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }

        return stacks;
    }

    public boolean isServer() {
        return !this.machine.getWorld().isClientSide;
    }

    public Level getWorld() {
        return this.machine.getWorld();
    }
}