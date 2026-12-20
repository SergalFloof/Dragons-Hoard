
package dragonshoard.arboretum.core.utils;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.core.gui.slots.SlotCrafter;
import dragonshoard.arboretum.core.gui.slots.SlotForestry;
import dragonshoard.core.util.CoreItemStackUtil;

public abstract class SlotUtil {

    private static final int PLAYER_INVENTORY_SIZE = 9 * 4;
    private static final int PLAYER_HOTBAR_SIZE = 9;

    private SlotUtil() {
    }

    public static boolean isSlotInRange(int slotIndex, int start, int count) {
        return slotIndex >= start && slotIndex < start + count;
    }

    public static ItemStack slotClickPhantom(
            SlotForestry slot,
            int mouseButton,
            ClickType clickType,
            Player player) {

        ItemStack slotStack = slot.getItem();
        ItemStack result = slotStack.isEmpty() ? ItemStack.EMPTY : slotStack.copy();

        if (mouseButton == 2) {
            fillPhantomSlot(slot, ItemStack.EMPTY, mouseButton);
        } else if (mouseButton == 0 || mouseButton == 1) {
            Inventory playerInventory = player.getInventory();
            ItemStack heldStack = player.containerMenu.getCarried();

            if (slotStack.isEmpty()) {
                if (!heldStack.isEmpty() && slot.mayPlace(heldStack)) {
                    fillPhantomSlot(slot, heldStack, mouseButton);
                }
            } else if (heldStack.isEmpty()) {
                adjustPhantomSlot(slot, mouseButton, clickType);
            } else if (slot.mayPlace(heldStack)) {
                if (CoreItemStackUtil.isIdenticalItem(slotStack, heldStack)) {
                    adjustPhantomSlot(slot, mouseButton, clickType);
                } else {
                    fillPhantomSlot(slot, heldStack, mouseButton);
                }
            }
        } else if (mouseButton == 5 && slot.getItem().isEmpty()) {
        	fillPhantomSlot(slot, player.containerMenu.getCarried(), mouseButton);
        }

        return result;
    }

    public static ItemStack transferStackInSlot(
            List<Slot> inventorySlots,
            Player player,
            int slotIndex) {

        if (slotIndex < 0 || slotIndex >= inventorySlots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = inventorySlots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        boolean fromCraftingSlot = slot instanceof ResultSlot || slot instanceof SlotCrafter;
        ItemStack stackInSlot = slot.getItem();
        ItemStack originalStack = stackInSlot.copy();

        if (!shiftItemStack(
                inventorySlots,
                stackInSlot,
                slotIndex,
                inventorySlots.size(),
                fromCraftingSlot)) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stackInSlot);

        if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stackInSlot.getCount() == originalStack.getCount()) {
            return ItemStack.EMPTY;
        }

        return originalStack;
    }

    private static boolean shiftItemStack(
            List<Slot> inventorySlots,
            ItemStack stack,
            int slotIndex,
            int slotCount,
            boolean fromCraftingSlot) {

        if (isInPlayerInventory(slotIndex)) {
            if (shiftToMachineInventory(inventorySlots, stack, slotCount)) {
                return true;
            }

            return isInPlayerHotbar(slotIndex)
                    ? shiftToPlayerInventoryNoHotbar(inventorySlots, stack)
                    : shiftToHotbar(inventorySlots, stack);
        }

        if (fromCraftingSlot && shiftToMachineInventory(inventorySlots, stack, slotCount)) {
            return true;
        }

        return shiftToPlayerInventory(inventorySlots, stack);
    }

    private static void adjustPhantomSlot(
            SlotForestry slot,
            int mouseButton,
            ClickType clickType) {

        if (!slot.canAdjustPhantom()) {
            return;
        }

        ItemStack stack = slot.getItem();
        int count;

        if (clickType == ClickType.QUICK_MOVE) {
            count = mouseButton == 0
                    ? (stack.getCount() + 1) / 2
                    : stack.getCount() * 2;
        } else {
            count = mouseButton == 0
                    ? stack.getCount() - 1
                    : stack.getCount() + 1;
        }

        count = Math.min(count, slot.getMaxStackSize(stack));

        if (count <= 0) {
            slot.set(ItemStack.EMPTY);
        } else {
            stack.setCount(count);
            slot.set(stack);
        }
    }

    private static void fillPhantomSlot(
            SlotForestry slot,
            ItemStack heldStack,
            int mouseButton) {

        if (!slot.canAdjustPhantom()) {
            return;
        }

        if (heldStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
            return;
        }

        int count = mouseButton == 0 ? heldStack.getCount() : 1;
        count = Math.min(count, slot.getMaxStackSize(heldStack));

        ItemStack phantomStack = heldStack.copy();
        phantomStack.setCount(count);
        slot.set(phantomStack);
    }

    private static boolean shiftItemStackToRange(
            List<Slot> slots,
            ItemStack stack,
            int start,
            int count) {

        boolean changed = shiftItemStackToRangeMerge(slots, stack, start, count);
        changed |= shiftItemStackToRangeOpenSlots(slots, stack, start, count);
        return changed;
    }

    private static boolean shiftItemStackToRangeMerge(
            List<Slot> slots,
            ItemStack stack,
            int start,
            int count) {

        if (stack.isEmpty() || !stack.isStackable()) {
            return false;
        }

        boolean changed = false;
        int end = Math.min(start + count, slots.size());

        for (int index = start; !stack.isEmpty() && index < end; index++) {
            Slot slot = slots.get(index);
            ItemStack existing = slot.getItem();

            if (existing.isEmpty()
                    || !slot.mayPlace(stack)
                    || !ItemStack.isSameItemSameTags(existing, stack)) {
                continue;
            }

            int maximum = Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
            int room = maximum - existing.getCount();

            if (room <= 0) {
                continue;
            }

            int moved = Math.min(room, stack.getCount());
            existing.grow(moved);
            stack.shrink(moved);
            slot.setChanged();
            changed = true;
        }

        return changed;
    }

    private static boolean shiftItemStackToRangeOpenSlots(
            List<Slot> slots,
            ItemStack stack,
            int start,
            int count) {

        if (stack.isEmpty()) {
            return false;
        }

        boolean changed = false;
        int end = Math.min(start + count, slots.size());

        for (int index = start; !stack.isEmpty() && index < end; index++) {
            Slot slot = slots.get(index);

            if (slot.hasItem() || !slot.mayPlace(stack)) {
                continue;
            }

            int maximum = Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
            int moved = Math.min(stack.getCount(), maximum);

            if (moved <= 0) {
                continue;
            }

            ItemStack movedStack = stack.copy();
            movedStack.setCount(moved);
            slot.set(movedStack);
            stack.shrink(moved);
            slot.setChanged();
            changed = true;
        }

        return changed;
    }

    private static boolean isInPlayerInventory(int slotIndex) {
        return slotIndex >= 0 && slotIndex < PLAYER_INVENTORY_SIZE;
    }

    private static boolean isInPlayerHotbar(int slotIndex) {
        return isSlotInRange(
                slotIndex,
                PLAYER_INVENTORY_SIZE - PLAYER_HOTBAR_SIZE,
                PLAYER_HOTBAR_SIZE);
    }

    private static boolean shiftToPlayerInventory(
            List<Slot> slots,
            ItemStack stack) {

        int hotbarStart = PLAYER_INVENTORY_SIZE - PLAYER_HOTBAR_SIZE;

        boolean shifted = shiftItemStackToRangeMerge(
                slots, stack, hotbarStart, PLAYER_HOTBAR_SIZE);
        shifted |= shiftItemStackToRangeMerge(slots, stack, 0, hotbarStart);

        shifted |= shiftItemStackToRangeOpenSlots(
                slots, stack, hotbarStart, PLAYER_HOTBAR_SIZE);
        shifted |= shiftItemStackToRangeOpenSlots(slots, stack, 0, hotbarStart);

        return shifted;
    }

    private static boolean shiftToPlayerInventoryNoHotbar(
            List<Slot> slots,
            ItemStack stack) {

        int hotbarStart = PLAYER_INVENTORY_SIZE - PLAYER_HOTBAR_SIZE;
        return shiftItemStackToRange(slots, stack, 0, hotbarStart);
    }

    private static boolean shiftToHotbar(List<Slot> slots, ItemStack stack) {
        int hotbarStart = PLAYER_INVENTORY_SIZE - PLAYER_HOTBAR_SIZE;
        return shiftItemStackToRange(slots, stack, hotbarStart, PLAYER_HOTBAR_SIZE);
    }

    private static boolean shiftToMachineInventory(
            List<Slot> slots,
            ItemStack stack,
            int slotCount) {

        boolean changed = false;

        if (stack.isStackable()) {
            changed = shiftToMachineInventory(slots, stack, slotCount, true);
        }

        if (!stack.isEmpty()) {
            changed |= shiftToMachineInventory(slots, stack, slotCount, false);
        }

        return changed;
    }

    private static boolean shiftToMachineInventory(
            List<Slot> slots,
            ItemStack stack,
            int slotCount,
            boolean mergeOnly) {

        int end = Math.min(slotCount, slots.size());

        for (int index = PLAYER_INVENTORY_SIZE; index < end; index++) {
            Slot slot = slots.get(index);

            if (mergeOnly && !slot.hasItem()) {
                continue;
            }

            if (slot instanceof SlotForestry forestrySlot
                    && (!forestrySlot.canShift() || forestrySlot.isPhantom())) {
                continue;
            }

            if (!slot.mayPlace(stack)) {
                continue;
            }

            if (shiftItemStackToRange(slots, stack, index, 1)) {
                return true;
            }
        }

        return false;
    }
}
