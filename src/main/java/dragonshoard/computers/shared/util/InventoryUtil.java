package dragonshoard.computers.shared.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nonnull;

public class InventoryUtil
{
    // Methods for comparing things:

    public static boolean areItemsEqual(@Nonnull ItemStack a, @Nonnull ItemStack b)
    {
        return a == b || ItemStack.matches(a, b);
    }

    public static boolean areItemsStackable(@Nonnull ItemStack a, @Nonnull ItemStack b)
    {
        return a == b || ItemHandlerHelper.canItemStacksStack(a, b);
    }

    @Nonnull
    public static ItemStack copyItem(@Nonnull ItemStack a)
    {
        return a.copy();
    }

    // Methods for finding inventories:

    public static IItemHandler getInventory(Level world, BlockPos pos, Direction side)
    {
        // Look for block entity with inventory
        int y = pos.getY();

        if (y >= world.getMinBuildHeight() && y < world.getMaxBuildHeight())
        {
            BlockEntity blockEntity = world.getBlockEntity(pos);

            if (blockEntity != null)
            {
                IItemHandler itemHandler = blockEntity
                    .getCapability(ForgeCapabilities.ITEM_HANDLER, side)
                    .orElse(null);

                if (itemHandler != null)
                {
                    return itemHandler;
                }
                else if (side != null && blockEntity instanceof WorldlyContainer)
                {
                    return new SidedInvWrapper((WorldlyContainer) blockEntity, side);
                }
                else if (blockEntity instanceof Container)
                {
                    return new InvWrapper((Container) blockEntity);
                }
            }
        }

        // Look for entity with inventory
        if (side != null)
        {
            Vec3 vecStart = new Vec3(
                pos.getX() + 0.5 + 0.6 * side.getStepX(),
                pos.getY() + 0.5 + 0.6 * side.getStepY(),
                pos.getZ() + 0.5 + 0.6 * side.getStepZ()
            );

            Direction dir = side.getOpposite();

            Vec3 vecDir = new Vec3(
                dir.getStepX(),
                dir.getStepY(),
                dir.getStepZ()
            );

            Pair<Entity, Vec3> hit = WorldUtil.rayTraceEntities(
                world,
                vecStart,
                vecDir,
                1.1
            );

            if (hit != null)
            {
                Entity entity = hit.getKey();

                if (entity instanceof Container)
                {
                    return new InvWrapper((Container) entity);
                }
            }
        }

        return null;
    }

    // Methods for placing into inventories:

    @Nonnull
    public static ItemStack storeItems(
        @Nonnull ItemStack itemstack,
        IItemHandler inventory,
        int start,
        int range,
        int begin
    )
    {
        int[] slots = makeSlotList(start, range, begin);
        return storeItems(itemstack, inventory, slots);
    }

    @Nonnull
    public static ItemStack storeItems(
        @Nonnull ItemStack itemstack,
        IItemHandler inventory,
        int begin
    )
    {
        int[] slots = makeSlotList(0, inventory.getSlots(), begin);
        return storeItems(itemstack, inventory, slots);
    }

    @Nonnull
    public static ItemStack storeItems(
        @Nonnull ItemStack itemstack,
        IItemHandler inventory
    )
    {
        int[] slots = makeSlotList(0, inventory.getSlots(), 0);
        return storeItems(itemstack, inventory, slots);
    }

    // Methods for taking out of inventories:

    @Nonnull
    public static ItemStack takeItems(
        int count,
        IItemHandler inventory,
        int start,
        int range,
        int begin
    )
    {
        int[] slots = makeSlotList(start, range, begin);
        return takeItems(count, inventory, slots);
    }

    @Nonnull
    public static ItemStack takeItems(
        int count,
        IItemHandler inventory,
        int begin
    )
    {
        int[] slots = makeSlotList(0, inventory.getSlots(), begin);
        return takeItems(count, inventory, slots);
    }

    @Nonnull
    public static ItemStack takeItems(int count, IItemHandler inventory)
    {
        int[] slots = makeSlotList(0, inventory.getSlots(), 0);
        return takeItems(count, inventory, slots);
    }

    // Private methods:

    private static int[] makeSlotList(int start, int range, int begin)
    {
        if (start < 0 || range == 0)
        {
            return null;
        }

        int[] slots = new int[range];

        for (int n = 0; n < slots.length; ++n)
        {
            slots[n] = start + ((n + (begin - start)) % range);
        }

        return slots;
    }

    @Nonnull
    private static ItemStack storeItems(
        @Nonnull ItemStack stack,
        IItemHandler inventory,
        int[] slots
    )
    {
        if (slots == null || slots.length == 0)
        {
            return stack;
        }

        if (stack.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        // Inspect the slots in order and try to find empty or stackable slots
        ItemStack remainder = stack.copy();

        for (int slot : slots)
        {
            if (remainder.isEmpty())
            {
                break;
            }

            remainder = inventory.insertItem(slot, remainder, false);
        }

        return areItemsEqual(stack, remainder) ? stack : remainder;
    }

    @Nonnull
    private static ItemStack takeItems(
        int count,
        IItemHandler inventory,
        int[] slots
    )
    {
        if (slots == null)
        {
            return ItemStack.EMPTY;
        }

        // Combine multiple stacks from inventory into one if necessary
        ItemStack partialStack = ItemStack.EMPTY;
        int countRemaining = count;

        for (int slot : slots)
        {
            if (countRemaining <= 0)
            {
                break;
            }

            ItemStack stack = inventory.getStackInSlot(slot);

            if (!stack.isEmpty())
            {
                if (partialStack.isEmpty() || areItemsStackable(stack, partialStack))
                {
                    ItemStack extracted = inventory.extractItem(
                        slot,
                        countRemaining,
                        false
                    );

                    if (!extracted.isEmpty())
                    {
                        countRemaining -= extracted.getCount();

                        if (partialStack.isEmpty())
                        {
                            partialStack = extracted;
                        }
                        else
                        {
                            partialStack.grow(extracted.getCount());
                        }
                    }
                }
            }
        }

        return partialStack;
    }
}