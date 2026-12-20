package dragonshoard.arboretum.core.gui.minecraft;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.inventory.SlotValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WindowInventory implements Container {

    private final Window window;
    private final Map<Integer, ItemStack> inventory;
    private final Map<Integer, SlotValidator> validators;
    private final List<Integer> disabledAutoDispenses;

    public WindowInventory(final Window window) {
        this.inventory = new HashMap<>();
        this.validators = new HashMap<>();
        this.disabledAutoDispenses = new ArrayList<>();
        this.window = window;
    }

    @Override
    public int getContainerSize() {
        if (this.inventory.isEmpty()) {
            return 0;
        }

        int max = 0;

        for (final int index : this.inventory.keySet()) {
            if (index > max) {
                max = index;
            }
        }

        return max + 1;
    }

    @Override
    public boolean isEmpty() {
        for (final ItemStack stack : this.inventory.values()) {
            if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(final int index) {
        return this.inventory.getOrDefault(index, ItemStack.EMPTY);
    }

    @Override
    public ItemStack removeItem(final int index, int amount) {
        final ItemStack item = this.inventory.get(index);

        if (item == null || item.isEmpty()) {
            return ItemStack.EMPTY;
        }

        amount = Math.min(amount, item.getCount());

        final ItemStack output = item.copy();
        output.setCount(amount);

        item.shrink(amount);

        if (item.isEmpty()) {
            this.setItem(index, ItemStack.EMPTY);
        } else {
            this.setChanged();
        }

        return output;
    }

    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return this.inventory.remove(index);
    }

    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.inventory.put(index, stack);
        this.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void setChanged() {
        this.window.onWindowInventoryChanged();
    }

    @Override
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override
    public void startOpen(final Player player) {
    }

    @Override
    public void stopOpen(final Player player) {
    }

    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        final SlotValidator validator = this.validators.get(index);

        return validator == null || validator.isValid(stack);
    }

    @Override
    public int countItem(final Item item) {
        int count = 0;

        for (final ItemStack stack : this.inventory.values()) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }

        return count;
    }

    @Override
    public boolean hasAnyOf(final Set<Item> items) {
        for (final ItemStack stack : this.inventory.values()) {
            if (items.contains(stack.getItem()) && !stack.isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public void createSlot(final int slot) {
        this.inventory.put(slot, ItemStack.EMPTY);
    }

    public void setValidator(final int slot, final SlotValidator validator) {
        this.validators.put(slot, validator);
    }

    public void disableAutoDispense(final int index) {
        this.disabledAutoDispenses.add(index);
    }

    public boolean dispenseOnClose(final int index) {
        return !this.disabledAutoDispenses.contains(index);
    }

    @Nullable
    public SlotValidator getValidator(final int slotIndex) {
        return this.validators.get(slotIndex);
    }

    @Override
    public void clearContent() {
        this.inventory.clear();
        this.setChanged();
    }

    public Component getDisplayName() {
        return Component.translatable("window.inventory");
    }
}