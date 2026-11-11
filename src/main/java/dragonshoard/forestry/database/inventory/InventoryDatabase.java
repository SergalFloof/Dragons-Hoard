
package dragonshoard.forestry.database.inventory;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.core.utils.GeneticsUtil;
import dragonshoard.forestry.database.tiles.TileDatabase;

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
