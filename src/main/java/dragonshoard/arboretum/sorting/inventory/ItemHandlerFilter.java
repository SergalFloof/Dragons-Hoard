
package dragonshoard.arboretum.sorting.inventory;

import dragonshoard.arboretum.sorting.tiles.TileGeneticFilter;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

public class ItemHandlerFilter implements IItemHandler {

    private final TileGeneticFilter filter;
    private final IItemHandler itemHandler;
    private final Direction facing;

    public ItemHandlerFilter(TileGeneticFilter filter, Direction facing) {
        this.filter = filter;
        this.facing = facing;
        this.itemHandler = new InvWrapper(filter);
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack;

        for (Direction direction : filter.getValidDirections(stack, this.facing)) {
            remaining = itemHandler.insertItem(
                    direction.get3DDataValue(),
                    remaining,
                    simulate
            );

            if (remaining.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }

        return remaining;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }
    
    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty()
                && !filter.getValidDirections(stack, this.facing).isEmpty();
    }
}
