package dragonshoard.arboretum.core.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.core.util.CoreInventoryUtil;

public class InventoryPlain implements Container, INbtWritable, INbtReadable {

    private final NonNullList<ItemStack> contents;
    private final String name;
    private final int stackLimit;

    public InventoryPlain(int size, String name, int stackLimit) {
        this.contents = NonNullList.withSize(size, ItemStack.EMPTY);
        this.name = name;
        this.stackLimit = stackLimit;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : contents) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public NonNullList<ItemStack> getContents() {
        return contents;
    }

    public int getSizeInventory() {
        return getContainerSize();
    }

    public ItemStack getStackInSlot(int slotId) {
        return getItem(slotId);
    }

    public ItemStack decrStackSize(int slotId, int count) {
        return removeItem(slotId, count);
    }

    public void setInventorySlotContents(int slotId, ItemStack itemStack) {
        setItem(slotId, itemStack);
    }

    public String getName() {
        return name;
    }

    public int getInventoryStackLimit() {
        return stackLimit;
    }

    public void markDirty() {
        setChanged();
    }

    public boolean isUsableByPlayer(Player player) {
        return false;
    }

    public ItemStack removeStackFromSlot(int slotIndex) {
        return removeItemNoUpdate(slotIndex);
    }

    public boolean hasCustomName() {
        return true;
    }


    public Component getDisplayName() {
        return Component.literal(getName());
    }

    @Override
    public int getContainerSize() {
        return contents.size();
    }

    @Override
    public ItemStack getItem(int slotId) {
        return contents.get(slotId);
    }

    @Override
    public ItemStack removeItem(int slotId, int count) {
        ItemStack itemStack = contents.get(slotId);

        if (itemStack.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack removed = itemStack.split(count);

        if (itemStack.isEmpty()) {
            contents.set(slotId, ItemStack.EMPTY);
        }

        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slotIndex) {
        ItemStack stack = contents.get(slotIndex);
        contents.set(slotIndex, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slotId, ItemStack itemStack) {
        contents.set(slotId, itemStack);

        if (!itemStack.isEmpty() && itemStack.getCount() > stackLimit) {
            itemStack.setCount(stackLimit);
        }

        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return stackLimit;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public void startOpen(Player player) {
    }

    @Override
    public void stopOpen(Player player) {
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < contents.size(); slot++) {
            contents.set(slot, ItemStack.EMPTY);
        }
        setChanged();
    }

    /* NBT */

    @Override
    public void readFromNBT(CompoundTag tag) {
        CoreInventoryUtil.readFromNBT(this, tag);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        CoreInventoryUtil.writeToNBT(this, tag);
        return tag;
    }

    /* Fields */

    public int getField(int id) {
        return 0;
    }

    public void setField(int id, int value) {
    }

    public int getFieldCount() {
        return 0;
    }
}
