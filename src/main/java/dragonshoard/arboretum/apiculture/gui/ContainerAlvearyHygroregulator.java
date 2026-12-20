
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.InventoryHygroregulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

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
