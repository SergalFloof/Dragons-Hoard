
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import net.minecraftforge.items.IItemHandler;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.util.CoreItemStackUtil;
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

        NonNullList<ItemStack> stock = CoreInventoryUtil.getStacks(inventory);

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
        		CoreItemStackUtil.condenseStacks(required);
        NonNullList<ItemStack> condensedOffered =
        		CoreItemStackUtil.condenseStacks(CoreInventoryUtil.getStacks(inventory));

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

        NonNullList<ItemStack> stock = CoreInventoryUtil.getStacks(inventory);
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
            	CoreInventoryUtil.stowContainerItem(removed, inventory, slot, player);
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
                query, CoreInventoryUtil.getStacks(inventory, startSlot, slots)) > 0;
    }

    public static void dropSockets(
            ISocketable socketable, Level level,
            double x, double y, double z) {

        if (level.isClientSide) {
            return;
        }

        for (int slot = 0; slot < socketable.getSocketCount(); slot++) {
            ItemStack stack = socketable.getSocket(slot);
            CoreInventoryUtil.dropItemStackFromInventory(stack, level, x, y, z);
            socketable.setSocket(slot, ItemStack.EMPTY);
        }
    }

    public static void dropSockets(
            ISocketable socketable, Level level, BlockPos pos) {
        dropSockets(socketable, level, pos.getX(), pos.getY(), pos.getZ());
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
