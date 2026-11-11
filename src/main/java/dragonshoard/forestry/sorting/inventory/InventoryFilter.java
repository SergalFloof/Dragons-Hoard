
package dragonshoard.forestry.sorting.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.sorting.tiles.TileGeneticFilter;

public class InventoryFilter extends InventoryAdapterTile<TileGeneticFilter> {

    public InventoryFilter(TileGeneticFilter tile) {
        super(tile, 6, "Items");
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack stack, Direction side) {
        return false;
    }
}
