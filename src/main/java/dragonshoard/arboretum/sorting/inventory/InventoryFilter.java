
package dragonshoard.arboretum.sorting.inventory;

import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.sorting.tiles.TileGeneticFilter;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class InventoryFilter extends InventoryAdapterTile<TileGeneticFilter> {

    public InventoryFilter(TileGeneticFilter tile) {
        super(tile, 6, "Items");
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack stack, Direction side) {
        return false;
    }
}
