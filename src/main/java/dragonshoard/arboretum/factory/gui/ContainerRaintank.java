
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.factory.inventory.InventoryRaintank;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;

public class ContainerRaintank extends ContainerLiquidTanks<TileRaintank> {

    public ContainerRaintank(
            int containerId,
            Inventory playerInventory,
            TileRaintank tile
    ) {
        super(MenuRegistry.RAINTANK.get(), containerId, tile, playerInventory, 8, 84);

        addSlot(new SlotEmptyLiquidContainerIn(
                tile,
                InventoryRaintank.SLOT_RESOURCE,
                116,
                19
        ));

        addSlot(new SlotOutput(
                tile,
                InventoryRaintank.SLOT_PRODUCT,
                116,
                55
        ));

        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getFillingProgressForSync();
            }

            @Override
            public void set(int value) {
                tile.setFillingProgressFromSync(value);
            }
        });
    }
}
