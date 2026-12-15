package dragonshoard.core.util;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CoreInventoryUtil {

    private CoreInventoryUtil() {
    }

    public static boolean containsPercent(Container inventory, float percent) {
        return containsPercent(
                inventory, percent, 0, inventory.getContainerSize());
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

    public static void deepCopyInventoryContents(
            Container source, Container destination) {

        if (source.getContainerSize() != destination.getContainerSize()) {
            throw new IllegalArgumentException(
                    "Inventory sizes do not match. Source: "
                            + source + ", Destination: " + destination);
        }

        for (int slot = 0; slot < source.getContainerSize(); slot++) {
            ItemStack stack = source.getItem(slot);
            destination.setItem(
                    slot,
                    stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }

        destination.setChanged();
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
            ItemStack stack, Container inventory, int slot,
            @Nullable Player player) {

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
}