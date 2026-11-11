
package forestry.database.inventory;

import net.minecraft.world.item.ItemStack;

import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.ISpeciesRoot;
import forestry.core.inventory.InventoryAdapterTile;
import forestry.core.utils.GeneticsUtil;
import forestry.database.tiles.TileDatabase;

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
