
package dragonshoard.forestry.factory.gui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;

import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerLiquidTanks;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;
import dragonshoard.forestry.core.gui.slots.SlotWatched;
import dragonshoard.forestry.core.gui.slots.SlotWorking;
import dragonshoard.forestry.core.inventory.watchers.ISlotChangeWatcher;
import dragonshoard.forestry.factory.tiles.TileMoistener;

public class ContainerMoistener extends ContainerLiquidTanks<TileMoistener>
        implements ISlotChangeWatcher {

    public ContainerMoistener(
            int containerId,
            Inventory playerInventory,
            TileMoistener tile
    ) {
        super(MenuRegistry.MOISTENER.get(), containerId, tile, playerInventory, 8, 84);

        // Stash
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotFiltered(
                        tile,
                        column + row * 3,
                        39 + column * 18,
                        16 + row * 18
                ));
            }
        }

        // Reservoir
        for (int column = 0; column < 3; column++) {
            addSlot(new SlotFiltered(
                    tile,
                    column + 6,
                    39 + column * 18,
                    58
            ));
        }

        // Working slot
        addSlot(new SlotWorking(tile, 9, 105, 37));

        // Product slot
        addSlot(new SlotFiltered(tile, 10, 143, 55));

        // Boxes
        addSlot(
                new SlotWatched(tile, 11, 143, 19)
                        .setChangeWatcher(this)
        );

        // Burn time
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getBurnTimeForSync();
            }

            @Override
            public void set(int value) {
                tile.setBurnTimeFromSync(value);
            }
        });

        // Total burn time
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getTotalTimeForSync();
            }

            @Override
            public void set(int value) {
                tile.setTotalTimeFromSync(value);
            }
        });

        // Production time
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getProductionTimeForSync();
            }

            @Override
            public void set(int value) {
                tile.setProductionTimeFromSync(value);
            }
        });

        // Time per item
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getTimePerItemForSync();
            }

            @Override
            public void set(int value) {
                tile.setTimePerItemFromSync(value);
            }
        });
    }

    @Override
    public void onSlotChanged(Container inventory, int slot) {
        tile.checkRecipe();
    }
}
