
package forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import forestry.apiculture.inventory.InventoryHygroregulator;
import forestry.apiculture.multiblock.TileAlvearyHygroregulator;
import forestry.core.gui.ContainerLiquidTanks;
import forestry.core.gui.slots.SlotLiquidIn;

public class ContainerAlvearyHygroregulator
        extends ContainerLiquidTanks<TileAlvearyHygroregulator> {

    public ContainerAlvearyHygroregulator(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlvearyHygroregulator tile
    ) {
        super(menuType, containerId, tile, playerInventory, 8, 84);

        addForestrySlot(new SlotLiquidIn(
                tile,
                InventoryHygroregulator.SLOT_INPUT,
                56,
                38
        ));
    }
}
