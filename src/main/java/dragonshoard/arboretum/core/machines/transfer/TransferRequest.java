package dragonshoard.arboretum.core.machines.transfer;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.inventory.IInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.power.ITankMachine;

import java.util.ArrayList;
import java.util.List;

public class TransferRequest {

    private ItemStack returnItem;
    @Nullable
    private Container origin;
    @Nullable
    private Container destination;
    private int[] targetSlots;
    private int[] targetTanks;
    private boolean transferLiquids;
    private boolean ignoreReadOnly;
    private final List<TransferSlot> insertedSlots;

    public TransferRequest(final ItemStack toTransfer, final Container destination) {
        this.returnItem = ItemStack.EMPTY;
        this.targetSlots = new int[0];
        this.targetTanks = new int[0];
        this.transferLiquids = true;
        this.ignoreReadOnly = false;
        this.insertedSlots = new ArrayList<>();

        final int[] target = new int[destination.getContainerSize()];

        for (int i = 0; i < target.length; ++i) {
            target[i] = i;
        }

        int[] targetTanks = new int[0];

        if (destination instanceof ITankMachine tankMachine) {
            targetTanks = new int[tankMachine.getTanks().length];

            for (int j = 0; j < targetTanks.length; ++j) {
                targetTanks[j] = j;
            }
        }

        if (!toTransfer.isEmpty()) {
            this.setReturnItem(toTransfer.copy());
        }

        this.setOrigin(null);
        this.setDestination(destination);
        this.setTargetSlots(target);
        this.setTargetTanks(targetTanks);
    }

    private static boolean areItemsEqual(
            final ItemStack first,
            final ItemStack second
    ) {
        return ItemStack.isSameItemSameTags(first, second);
    }

    public static NonNullList<ItemStack> mergeStacks(
            ItemStack itemStack,
            final ItemStack merged
    ) {
        if (areItemsEqual(itemStack, merged)) {
            final int space = merged.getMaxStackSize() - merged.getCount();

            if (space > 0) {
                if (itemStack.getCount() > space) {
                    itemStack.shrink(space);
                    merged.grow(space);
                } else {
                    merged.grow(itemStack.getCount());
                    itemStack = ItemStack.EMPTY;
                }
            }
        }

        final NonNullList<ItemStack> result = NonNullList.create();
        result.add(itemStack);
        result.add(merged);

        return result;
    }

    public TransferRequest ignoreValidation() {
        this.ignoreReadOnly = true;
        return this;
    }

    private void setReturnItem(final ItemStack returnItem) {
        this.returnItem = returnItem;
    }

    public TransferResult transfer(
            @Nullable final Player player,
            final boolean doAdd
    ) {
        ItemStack item = this.returnItem;

        if (item.isEmpty() || this.destination == null) {
            return TransferResult.FAILURE;
        }

        if (this.transferLiquids
                && this.destination instanceof ITankMachine tankMachine
                && item.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()) {

            final IFluidHandler fluidHandler =
                    tankMachine.getHandler(this.targetTanks);

            if (fluidHandler != null) {
                final ItemStack singleCopy =
                        ItemHandlerHelper.copyStackWithSize(item, 1);

                FluidActionResult fluidActionResult;

                if (this.origin != null && doAdd) {
                    final IItemHandler itemHandler = new InvWrapper(this.origin);

                    fluidActionResult = FluidUtil.tryEmptyContainerAndStow(
                            singleCopy,
                            fluidHandler,
                            itemHandler,
                            FluidType.BUCKET_VOLUME,
                            player,
                            doAdd
                    );

                    if (!fluidActionResult.isSuccess()) {
                        fluidActionResult = FluidUtil.tryFillContainerAndStow(
                                singleCopy,
                                fluidHandler,
                                itemHandler,
                                FluidType.BUCKET_VOLUME,
                                player,
                                doAdd
                        );
                    }
                } else {
                    fluidActionResult = FluidUtil.tryEmptyContainer(
                            singleCopy,
                            fluidHandler,
                            FluidType.BUCKET_VOLUME,
                            player,
                            doAdd
                    );

                    if (!fluidActionResult.isSuccess()) {
                        fluidActionResult = FluidUtil.tryFillContainer(
                                singleCopy,
                                fluidHandler,
                                FluidType.BUCKET_VOLUME,
                                player,
                                doAdd
                        );
                    }
                }

                if (fluidActionResult.isSuccess()) {
                    if (item.getCount() == 1) {
                        return new TransferResult(fluidActionResult.getResult());
                    }

                    final ItemStack itemCopy = item.copy();
                    itemCopy.shrink(1);

                    return new TransferResult(
                            fluidActionResult.getResult(),
                            itemCopy
                    );
                }

                return TransferResult.FAILURE;
            }
        }

        if (!item.isEmpty()) {
            for (final int slot : this.targetSlots) {
                if (this.destination.canPlaceItem(slot, item)
                        || this.ignoreReadOnly) {

                    if (this.destination instanceof IInventorySlots inventorySlots) {
                        final InventorySlot inventorySlot =
                                inventorySlots.getSlot(slot);

                        if (inventorySlot != null && inventorySlot.isRecipe()) {
                            continue;
                        }
                    }

                    final ItemStack stackInSlot = this.destination.getItem(slot);

                    if (!stackInSlot.isEmpty() && item.isStackable()) {
                        final ItemStack merged = stackInSlot.copy();

                        final NonNullList<ItemStack> newStacks =
                                mergeStacks(item.copy(), merged.copy());

                        item = newStacks.get(0);

                        if (!areItemsEqual(merged, newStacks.get(1))) {
                            this.insertedSlots.add(
                                    new TransferSlot(slot, this.destination)
                            );
                        }

                        if (doAdd) {
                            this.destination.setItem(slot, newStacks.get(1));
                        }

                        if (item.isEmpty()) {
                            return new TransferResult(ItemStack.EMPTY);
                        }
                    }
                }
            }
        }

        if (!item.isEmpty()) {
            for (final int slot : this.targetSlots) {
                if (this.destination.canPlaceItem(slot, item)
                        || this.ignoreReadOnly) {

                    if (this.destination instanceof IInventorySlots inventorySlots) {
                        final InventorySlot inventorySlot =
                                inventorySlots.getSlot(slot);

                        if (inventorySlot != null && inventorySlot.isRecipe()) {
                            continue;
                        }
                    }

                    if (this.destination.getItem(slot).isEmpty()) {
                        this.insertedSlots.add(
                                new TransferSlot(slot, this.destination)
                        );

                        if (doAdd) {
                            this.destination.setItem(slot, item.copy());
                        }

                        return new TransferResult(ItemStack.EMPTY);
                    }
                }
            }
        }

        this.setReturnItem(item);
        return new TransferResult(item);
    }

    public List<TransferSlot> getInsertedSlots() {
        return this.insertedSlots;
    }

    @Nullable
    public Container getOrigin() {
        return this.origin;
    }

    public TransferRequest setOrigin(@Nullable final Container origin) {
        this.origin = origin;
        return this;
    }

    @Nullable
    public Container getDestination() {
        return this.destination;
    }

    private void setDestination(final Container destination) {
        this.destination = destination;
    }

    public TransferRequest setTargetSlots(final int[] targetSlots) {
        this.targetSlots = targetSlots;
        return this;
    }

    public TransferRequest setTargetTanks(final int... targetTanks) {
        this.targetTanks = targetTanks;
        return this;
    }

    public static class TransferSlot {

        private final int id;
        private final Container inventory;

        public TransferSlot(final int id, final Container inventory) {
            this.id = id;
            this.inventory = inventory;
        }

        public int getId() {
            return this.id;
        }

        public Container getInventory() {
            return this.inventory;
        }
    }
}