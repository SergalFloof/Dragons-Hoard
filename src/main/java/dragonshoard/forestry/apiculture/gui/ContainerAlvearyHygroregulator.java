
package dragonshoard.forestry.apiculture.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.apiculture.inventory.InventoryHygroregulator;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotLiquidIn;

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
