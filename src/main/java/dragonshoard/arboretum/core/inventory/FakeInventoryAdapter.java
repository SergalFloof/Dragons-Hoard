package dragonshoard.arboretum.core.inventory;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FakeInventoryAdapter implements IInventoryAdapter {

    @Nullable
    private static FakeInventoryAdapter instance;

    public static FakeInventoryAdapter instance() {
        if (instance == null) {
            instance = new FakeInventoryAdapter();
        }
        return instance;
    }

    private FakeInventoryAdapter() {
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean isLocked(int slotIndex) {
        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return Constants.SLOTS_NONE;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
    }

    @Override
    public int getMaxStackSize() {
        return 0;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public void startOpen(Player player) {
    }

    @Override
    public void stopOpen(Player player) {
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        return tag;
    }

    @Override
    public void clearContent() {
    }
}