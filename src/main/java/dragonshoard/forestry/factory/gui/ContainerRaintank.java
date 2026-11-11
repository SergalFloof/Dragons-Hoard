
package dragonshoard.forestry.factory.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;

import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotEmptyLiquidContainerIn;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.factory.inventory.InventoryRaintank;
import dragonshoard.forestry.factory.tiles.TileRaintank;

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
