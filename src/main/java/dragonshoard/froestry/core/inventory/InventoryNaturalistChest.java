
package forestry.core.inventory;

import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

import forestry.api.arboriculture.TreeManager;
import forestry.api.genetics.ISpeciesRoot;
import forestry.core.tiles.TileNaturalistChest;

public class InventoryNaturalistChest extends InventoryAdapterTile<TileNaturalistChest> {

    private final ISpeciesRoot speciesRoot;

    public InventoryNaturalistChest(
            TileNaturalistChest tile,
            ISpeciesRoot speciesRoot
    ) {
        super(tile, 125, "Items");
        this.speciesRoot = speciesRoot;
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        if (speciesRoot.isMember(itemStack)) {
            return true;
        }

        if (speciesRoot != TreeManager.treeRoot) {
            return false;
        }

        return itemStack.is(ItemTags.SAPLINGS);
    }

    @Override
    public boolean canExtractItem(
            int slotIndex,
            ItemStack stack,
            Direction side
    ) {
        return true;
    }
}
