package dragonshoard.arboretum.apiculture.inventory;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import net.minecraft.world.item.ItemStack;

public class InventoryAlvearyStimulator
        extends InventoryAdapterTile<TileAlvearyStimulator> {

    public static final int SLOT_CIRCUIT = 0;

    public InventoryAlvearyStimulator(TileAlvearyStimulator stimulator) {
        super(stimulator, 1, "Stimulator");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex == SLOT_CIRCUIT
                && !itemStack.isEmpty()
                && ChipsetManager.circuitRegistry.isChipset(itemStack);
    }
}