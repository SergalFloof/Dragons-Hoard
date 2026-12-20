package dragonshoard.arboretum.apiculture.inventory;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import net.minecraft.world.item.ItemStack;

public class InventoryAlvearyMutator
        extends InventoryAdapterTile<TileAlvearyMutator> {

    public static final int SLOT_MUTATOR = 0;

    public InventoryAlvearyMutator(TileAlvearyMutator mutator) {
        super(mutator, 1, "Mutator");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex == SLOT_MUTATOR
                && AlvearyMutationHandler.isMutationItem(itemStack);
    }
}