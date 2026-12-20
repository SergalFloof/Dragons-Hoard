
package dragonshoard.arboretum.database.inventory;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import net.minecraft.world.item.ItemStack;

public class InventoryDatabase extends InventoryAdapterTile<TileDatabase> {

    public InventoryDatabase(TileDatabase tile) {
        super(tile, 136, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        ItemStack geneticStack =
                GeneticsUtil.convertToGeneticEquivalent(itemStack);

        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(geneticStack);

        return speciesRoot != null;
    }
}
