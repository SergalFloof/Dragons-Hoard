package dragonshoard.arboretum.core.inventory;

import java.io.IOException;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Inventory adapter.
 *
 * With permission from Krapht.
 */
public class InventoryAdapter implements IInventoryAdapter, IStreamable {

    private final Container inventory;
    private final String name;
    private boolean allowAutomation = true;

    @Nullable
    private int[] slotMap;

    public InventoryAdapter(int size, String name) {
        this(size, name, 64);
    }

    public InventoryAdapter(int size, String name, int stackLimit) {
        this(new InventoryPlain(size, name, stackLimit), name);
    }

    public InventoryAdapter(Container inventory) {
        this(inventory, inventory instanceof InventoryPlain plain
                ? plain.getName()
                : "container");
    }

    private InventoryAdapter(Container inventory, String name) {
        this.inventory = inventory;
        this.name = name;
        configureSided();
    }

    public InventoryAdapter disableAutomation() {
        allowAutomation = false;
        return this;
    }

    /**
     * @return A copy of this inventory. Item stacks are copied as well.
     */
    public InventoryAdapter copy() {
        InventoryAdapter copy = new InventoryAdapter(
                getContainerSize(),
                getName(),
                getInventoryStackLimit()
        );

        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);

            if (!stack.isEmpty()) {
                copy.setItem(slot, stack.copy());
            }
        }

        return copy;
    }

    /* Minecraft Container */

    @Override
    public int getContainerSize() {
        return inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return inventory.removeItem(slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inventory.setItem(slot, stack);
    }

    @Override
    public void setChanged() {
        inventory.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        inventory.clearContent();
    }

    @Override
    public int getMaxStackSize() {
        return inventory.getMaxStackSize();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isItemValidForSlot(slot, stack);
    }

    /* WorldlyContainer */

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (allowAutomation && slotMap != null) {
            return slotMap.clone();
        }

        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int slot, ItemStack stack, @Nullable Direction side) {
        return allowAutomation
                && !stack.isEmpty()
                && isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(
            int slot, ItemStack stack, Direction side) {
        return allowAutomation
                && canExtractItem(slot, stack, side);
    }

    private void configureSided() {
        int count = getContainerSize();
        slotMap = new int[count];

        for (int slot = 0; slot < count; slot++) {
            slotMap[slot] = slot;
        }
    }

    /* Forestry inventory adapter API */

    public int getSizeInventory() {
        return getContainerSize();
    }

    public ItemStack getStackInSlot(int slot) {
        return getItem(slot);
    }

    public ItemStack decrStackSize(int slot, int count) {
        return removeItem(slot, count);
    }

    public void setInventorySlotContents(int slot, ItemStack stack) {
        setItem(slot, stack);
    }

    public String getName() {
        return name;
    }

    public int getInventoryStackLimit() {
        return getMaxStackSize();
    }

    public void markDirty() {
        setChanged();
    }

    public ItemStack removeStackFromSlot(int slot) {
        return removeItemNoUpdate(slot);
    }

    public boolean isUsableByPlayer(Player player) {
        return stillValid(player);
    }

    public boolean hasCustomName() {
        return false;
    }

    public Component getDisplayName() {
        return Component.literal(name);
    }

    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return canSlotAccept(slot, stack);
    }

    public boolean canSlotAccept(int slot, ItemStack stack) {
        return true;
    }

    public boolean isLocked(int slot) {
        return false;
    }

    public void openInventory(Player player) {
        inventory.startOpen(player);
    }

    public void closeInventory(Player player) {
        inventory.stopOpen(player);
    }

    public boolean canInsertItem(int slot, ItemStack stack, Direction side) {
        return allowAutomation
                && !stack.isEmpty()
                && isItemValidForSlot(slot, stack);
    }

    public boolean canExtractItem(int slot, ItemStack stack, Direction side) {
        return false;
    }

    /* Saving and loading */

    public void readFromNBT(CompoundTag tag) {
        clearContent();

        ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);

        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;

            if (slot >= 0 && slot < getContainerSize()) {
                setItem(slot, ItemStack.of(itemTag));
            }
        }
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        ListTag items = new ListTag();

        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);

            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) slot);
                stack.save(itemTag);
                items.add(itemTag);
            }
        }

        tag.put("Items", items);
        return tag;
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeInventory(inventory);
    }

    @Override
    public void readData(PacketBufferForestry data) throws IOException {
        data.readInventory(inventory);
    }

    /* Container fields */

    public int getField(int id) {
        return 0;
    }

    public int getFieldCount() {
        return 0;
    }

    public void setField(int id, int value) {
    }
}
