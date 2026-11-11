
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import net.minecraftforge.items.IItemHandler;

import dragonshoard.forestry.core.circuits.ISocketable;
import dragonshoard.forestry.core.inventory.ItemHandlerInventoryManipulator;
import dragonshoard.forestry.core.inventory.StandardStackFilters;

public abstract class InventoryUtil {

    private InventoryUtil() {
    }

    public static boolean moveItemStack(IItemHandler source, IItemHandler destination) {
        ItemHandlerInventoryManipulator manipulator =
                new ItemHandlerInventoryManipulator(source);
        return manipulator.transferOneStack(destination, StandardStackFilters.ALL);
    }

    public static boolean moveItemStack(
            IItemHandler source, Iterable<IItemHandler> destinations) {
        for (IItemHandler destination : destinations) {
            if (moveItemStack(source, destination)) {
                return true;
            }
        }
        return false;
    }

    public static boolean removeSets(
            Container inventory,
            int count,
            NonNullList<ItemStack> set,
            @Nullable Player player,
            boolean stowContainer,
            boolean oreDictionary,
            boolean craftingTools,
            boolean doRemove) {

        NonNullList<ItemStack> stock = getStacks(inventory);

        if (!doRemove) {
            return ItemStackUtil.containsSets(set, stock, oreDictionary, craftingTools) >= count;
        }

        NonNullList<ItemStack> removed =
                removeSets(inventory, count, set, player, stowContainer,
                        oreDictionary, craftingTools);
        return removed != null && removed.size() >= count;
    }

    public static boolean deleteExactSet(
            Container inventory, NonNullList<ItemStack> required) {

        NonNullList<ItemStack> condensedRequired =
                ItemStackUtil.condenseStacks(required);
        NonNullList<ItemStack> condensedOffered =
                ItemStackUtil.condenseStacks(getStacks(inventory));

        for (ItemStack requiredStack : condensedRequired) {
            if (!containsExactStack(requiredStack, condensedOffered)) {
                return false;
            }
        }

        for (ItemStack requiredStack : condensedRequired) {
            deleteExactStack(inventory, requiredStack);
        }

        return true;
    }

    private static boolean containsExactStack(
            ItemStack required, NonNullList<ItemStack> offered) {
        for (ItemStack offer : offered) {
            if (offer.getCount() >= required.getCount()
                    && ItemStack.isSameItemSameTags(required, offer)) {
                return true;
            }
        }
        return false;
    }

    private static void deleteExactStack(Container inventory, ItemStack stack) {
        int remaining = stack.getCount();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack offered = inventory.getItem(slot);

            if (!offered.isEmpty() && ItemStack.isSameItemSameTags(stack, offered)) {
                ItemStack removed = inventory.removeItem(slot, remaining);
                remaining -= removed.getCount();

                if (remaining <= 0) {
                    return;
                }
            }
        }
    }

    @Nullable
    public static NonNullList<ItemStack> removeSets(
            Container inventory,
            int count,
            NonNullList<ItemStack> set,
            @Nullable Player player,
            boolean stowContainer,
            boolean oreDictionary,
            boolean craftingTools) {

        NonNullList<ItemStack> stock = getStacks(inventory);
        if (ItemStackUtil.containsSets(set, stock, oreDictionary, craftingTools) < count) {
            return null;
        }

        NonNullList<ItemStack> removed =
                NonNullList.withSize(set.size(), ItemStack.EMPTY);

        for (int index = 0; index < set.size(); index++) {
            ItemStack required = set.get(index);
            if (required.isEmpty()) {
                continue;
            }

            ItemStack toRemove = required.copy();
            toRemove.setCount(required.getCount() * count);

            ItemStack result = removeStack(
                    inventory, toRemove, player, stowContainer, false, false);

            if (result.isEmpty()) {
                toRemove = required.copy();
                toRemove.setCount(required.getCount() * count);
                result = removeStack(
                        inventory, toRemove, player, stowContainer,
                        oreDictionary, craftingTools);
            }

            removed.set(index, result);
        }

        return removed;
    }

    private static ItemStack removeStack(
            Container inventory,
            ItemStack stackToRemove,
            @Nullable Player player,
            boolean stowContainer,
            boolean oreDictionary,
            boolean craftingTools) {

        ItemStack removedTotal = ItemStack.EMPTY;

        for (int slot = 0;
                slot < inventory.getContainerSize() && !stackToRemove.isEmpty();
                slot++) {

            ItemStack offered = inventory.getItem(slot);
            if (offered.isEmpty()
                    || !ItemStackUtil.isCraftingEquivalent(
                            stackToRemove, offered, oreDictionary, craftingTools)) {
                continue;
            }

            ItemStack removed = inventory.removeItem(slot, stackToRemove.getCount());
            if (removed.isEmpty()) {
                continue;
            }

            if (removedTotal.isEmpty()) {
                removedTotal = removed;
            } else {
                removedTotal.grow(removed.getCount());
            }

            stackToRemove.shrink(removed.getCount());

            if (stowContainer && removed.hasCraftingRemainingItem()) {
                stowContainerItem(removed, inventory, slot, player);
            }
        }

        return stackToRemove.isEmpty() ? removedTotal : ItemStack.EMPTY;
    }

    public static boolean contains(Container inventory, NonNullList<ItemStack> query) {
        return contains(inventory, query, 0, inventory.getContainerSize());
    }

    public static boolean contains(
            Container inventory, NonNullList<ItemStack> query,
            int startSlot, int slots) {
        return ItemStackUtil.containsSets(
                query, getStacks(inventory, startSlot, slots)) > 0;
    }

    public static boolean containsPercent(Container inventory, float percent) {
        return containsPercent(inventory, percent, 0, inventory.getContainerSize());
    }

    public static boolean containsPercent(
            Container inventory, float percent, int startSlot, int length) {

        int amount = 0;
        int capacity = 0;

        for (ItemStack stack : getStacks(inventory, startSlot, length)) {
            amount += stack.getCount();
            capacity += stack.getMaxStackSize();
        }

        return capacity > 0 && (float) amount / capacity >= percent;
    }

    public static boolean isEmpty(
            Container inventory, int startSlot, int slotCount) {
        for (int slot = startSlot; slot < startSlot + slotCount; slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static NonNullList<ItemStack> getStacks(Container inventory) {
        return getStacks(inventory, 0, inventory.getContainerSize());
    }

    public static NonNullList<ItemStack> getStacks(
            Container inventory, int startSlot, int length) {

        NonNullList<ItemStack> result =
                NonNullList.withSize(length, ItemStack.EMPTY);

        for (int index = 0; index < length; index++) {
            result.set(index, inventory.getItem(startSlot + index));
        }

        return result;
    }

    public static boolean tryAddStack(
            Container inventory, ItemStack stack, boolean all) {
        return tryAddStack(
                inventory, stack, 0, inventory.getContainerSize(), all, true);
    }

    public static boolean tryAddStack(
            Container inventory, ItemStack stack,
            boolean all, boolean doAdd) {
        return tryAddStack(
                inventory, stack, 0, inventory.getContainerSize(), all, doAdd);
    }

    public static boolean tryAddStack(
            Container inventory, ItemStack stack,
            int startSlot, int slots, boolean all) {
        return tryAddStack(inventory, stack, startSlot, slots, all, true);
    }

    public static boolean tryAddStack(
            Container inventory, ItemStack stack,
            int startSlot, int slots, boolean all, boolean doAdd) {

        int added = addStack(inventory, stack, startSlot, slots, false);
        boolean success = all ? added == stack.getCount() : added > 0;

        if (success && doAdd) {
            addStack(inventory, stack, startSlot, slots, true);
        }

        return success;
    }

    public static int addStack(
            Container inventory, ItemStack stack, boolean doAdd) {
        return addStack(inventory, stack, 0, inventory.getContainerSize(), doAdd);
    }

    public static int addStack(
            Container inventory, ItemStack stack,
            int startSlot, int slots, boolean doAdd) {

        if (stack.isEmpty()) {
            return 0;
        }

        int added = 0;

        // Fill compatible stacks first.
        for (int slot = startSlot; slot < startSlot + slots; slot++) {
            ItemStack existing = inventory.getItem(slot);

            if (existing.isEmpty()
                    || !ItemStack.isSameItemSameTags(existing, stack)
                    || !existing.isStackable()) {
                continue;
            }

            int remaining = stack.getCount() - added;
            int space = Math.min(
                    existing.getMaxStackSize(), stack.getMaxStackSize())
                    - existing.getCount();

            if (space <= 0) {
                continue;
            }

            int moved = Math.min(space, remaining);
            if (doAdd) {
                existing.grow(moved);
                inventory.setChanged();
            }

            added += moved;
            if (added >= stack.getCount()) {
                return added;
            }
        }

        // Then use empty slots.
        for (int slot = startSlot; slot < startSlot + slots; slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                continue;
            }

            int remaining = stack.getCount() - added;
            int moved = Math.min(remaining, stack.getMaxStackSize());

            if (doAdd) {
                ItemStack copy = stack.copy();
                copy.setCount(moved);
                inventory.setItem(slot, copy);
                inventory.setChanged();
            }

            added += moved;
            if (added >= stack.getCount()) {
                break;
            }
        }

        return added;
    }

    public static boolean stowInInventory(
            ItemStack stack, Container inventory, boolean doAdd) {
        return stowInInventory(stack, inventory, doAdd,
                0, inventory.getContainerSize());
    }

    public static boolean stowInInventory(
            ItemStack stack, Container inventory,
            boolean doAdd, int startSlot, int slotCount) {

        boolean added = false;

        for (int slot = startSlot; slot < startSlot + slotCount; slot++) {
            ItemStack existing = inventory.getItem(slot);

            if (existing.isEmpty()) {
                if (doAdd) {
                    inventory.setItem(slot, stack.copy());
                    stack.setCount(0);
                    inventory.setChanged();
                }
                return true;
            }

            if (!ItemStack.isSameItemSameTags(existing, stack)) {
                continue;
            }

            int space = Math.min(
                    existing.getMaxStackSize(), stack.getMaxStackSize())
                    - existing.getCount();

            if (space <= 0) {
                continue;
            }

            int moved = Math.min(space, stack.getCount());
            if (doAdd) {
                existing.grow(moved);
                stack.shrink(moved);
                inventory.setChanged();
            }

            added = true;
            if (stack.isEmpty()) {
                return true;
            }
        }

        return added;
    }

    public static void stowContainerItem(
            ItemStack stack, Container inventory, int slot, @Nullable Player player) {

        if (!stack.hasCraftingRemainingItem()) {
            return;
        }

        ItemStack remainder = stack.getCraftingRemainingItem();
        if (remainder.isEmpty()) {
            return;
        }

        if (!tryAddStack(inventory, remainder, slot, 1, true)
                && !tryAddStack(inventory, remainder, true)
                && player != null) {
            player.drop(remainder, true);
        }
    }

    public static void deepCopyInventoryContents(
            Container source, Container destination) {

        if (source.getContainerSize() != destination.getContainerSize()) {
            throw new IllegalArgumentException(
                    "Inventory sizes do not match. Source: "
                            + source + ", Destination: " + destination);
        }

        for (int slot = 0; slot < source.getContainerSize(); slot++) {
            ItemStack stack = source.getItem(slot);
            destination.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }

        destination.setChanged();
    }

    public static void dropInventory(
            Container inventory, Level level,
            double x, double y, double z) {

        if (level.isClientSide) {
            return;
        }

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            dropItemStackFromInventory(stack, level, x, y, z);
            inventory.setItem(slot, ItemStack.EMPTY);
        }

        inventory.setChanged();
    }

    public static void dropInventory(
            Container inventory, Level level, BlockPos pos) {
        dropInventory(inventory, level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void dropSockets(
            ISocketable socketable, Level level,
            double x, double y, double z) {

        if (level.isClientSide) {
            return;
        }

        for (int slot = 0; slot < socketable.getSocketCount(); slot++) {
            ItemStack stack = socketable.getSocket(slot);
            dropItemStackFromInventory(stack, level, x, y, z);
            socketable.setSocket(slot, ItemStack.EMPTY);
        }
    }

    public static void dropSockets(
            ISocketable socketable, Level level, BlockPos pos) {
        dropSockets(socketable, level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void dropItemStackFromInventory(
            ItemStack stack, Level level, double x, double y, double z) {

        if (stack.isEmpty() || level.isClientSide) {
            return;
        }

        while (!stack.isEmpty()) {
            double dx = level.random.nextDouble() * 0.8 + 0.1;
            double dy = level.random.nextDouble() * 0.8 + 0.1;
            double dz = level.random.nextDouble() * 0.8 + 0.1;

            int count = Math.min(stack.getCount(), level.random.nextInt(21) + 10);
            ItemStack dropStack = stack.split(count);

            ItemEntity entity = new ItemEntity(
                    level, x + dx, y + dy, z + dz, dropStack);

            double speed = 0.05;
            entity.setDeltaMovement(
                    level.random.nextGaussian() * speed,
                    level.random.nextGaussian() * speed + 0.2,
                    level.random.nextGaussian() * speed);

            level.addFreshEntity(entity);
        }
    }

    public static void readFromNBT(Container inventory, CompoundTag tag) {
        inventory.clearContent();

        ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);

        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 0xFF;

            if (slot < inventory.getContainerSize()) {
                inventory.setItem(slot, ItemStack.of(itemTag));
            }
        }

        inventory.setChanged();
    }

    public static void writeToNBT(Container inventory, CompoundTag tag) {
        ListTag items = new ListTag();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);

            if (stack.isEmpty()) {
                continue;
            }

            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte) slot);
            stack.save(itemTag);
            items.add(itemTag);
        }

        tag.put("Items", items);
    }
    

    /**
     * Flattens a two-dimensional OreDictionary match array into a list.
     * Null entries are represented by empty strings.
     */
    public static NonNullList<String> getOreDictAsList(
            @Nullable String[][] oreDictEntries) {

        if (oreDictEntries == null || oreDictEntries.length == 0) {
            return NonNullList.create();
        }

        int width = oreDictEntries.length;
        int height = 0;

        for (String[] column : oreDictEntries) {
            if (column != null) {
                height = Math.max(height, column.length);
            }
        }

        NonNullList<String> result =
                NonNullList.withSize(width * height, "");

        for (int x = 0; x < width; x++) {
            String[] column = oreDictEntries[x];

            if (column == null) {
                continue;
            }

            for (int y = 0; y < column.length; y++) {
                String entry = column[y];

                if (entry != null) {
                    result.set(x + y * width, entry);
                }
            }
        }

        return result;
    }


}
