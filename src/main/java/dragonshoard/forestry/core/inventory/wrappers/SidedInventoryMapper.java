
package dragonshoard.forestry.core.inventory.wrappers;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

/**
 * Wrapper class used to bake the side variable into the object itself instead
 * of passing it around to all the inventory tools.
 */
public class SidedInventoryMapper extends InvWrapperBase implements WorldlyContainer {

    private final WorldlyContainer inv;
    private final Direction side;

    public SidedInventoryMapper(WorldlyContainer inv, Direction side) {
        this(inv, side, true);
    }

    public SidedInventoryMapper(WorldlyContainer inv, Direction side, boolean checkItems) {
        super(inv, checkItems);
        this.inv = inv;
        this.side = side;
    }

    @Override
    public boolean isEmpty() {
        int[] slotsForFace = inv.getSlotsForFace(side);

        for (int slot : slotsForFace) {
            if (!inv.getItem(slot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return inv.getSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return !checkItems() || inv.canPlaceItemThroughFace(slot, stack, side);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return !checkItems() || inv.canTakeItemThroughFace(slot, stack, side);
    }
}
