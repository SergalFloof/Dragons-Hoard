
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.IContainerCrafting;
import dragonshoard.arboretum.core.gui.slots.SlotCraftMatrix;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.inventory.InventoryGhostCrafting;
import dragonshoard.arboretum.factory.inventory.InventoryFabricator;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;

public class ContainerFabricator extends ContainerLiquidTanks<TileFabricator>
        implements IContainerCrafting {

    public ContainerFabricator(
            int containerId,
            Inventory playerInventory,
            TileFabricator tile
    ) {
        super(MenuRegistry.FABRICATOR.get(), containerId, tile, playerInventory, 8, 129);

        // Internal inventory
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        tile,
                        InventoryFabricator.SLOT_INVENTORY_1
                                + column + row * 9,
                        8 + column * 18,
                        84 + row * 18
                ));
            }
        }

        // Molten resource
        addSlot(new SlotFiltered(
                tile,
                InventoryFabricator.SLOT_METAL,
                26,
                21
        ));

        // Plan
        addSlot(new SlotFiltered(
                tile,
                InventoryFabricator.SLOT_PLAN,
                139,
                17
        ));

        // Result
        addSlot(new SlotOutput(
                tile,
                InventoryFabricator.SLOT_RESULT,
                139,
                53
        ));

        // Crafting matrix
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotCraftMatrix(
                        this,
                        tile.getCraftingInventory(),
                        InventoryGhostCrafting.SLOT_CRAFTING_1
                                + column + row * 3,
                        67 + column * 18,
                        17 + row * 18
                ));
            }
        }

        // Synchronize heat and melting point with the client..
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getHeat();
            }

            @Override
            public void set(int value) {
                tile.setHeat(value);
            }
        });

        // Synchronize melting point with the client.
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tile.getCurrentMeltingPoint();
            }

            @Override
            public void set(int value) {
                tile.setCurrentMeltingPoint(value);
            }
        });
    }

    @Override
    public void onCraftMatrixChanged(
            net.minecraft.world.Container inventory,
            int slot
    ) {
        // The fabricator checks its recipe during its normal processing cycle.
    }

    public TileFabricator getFabricator() {
        return tile;
    }
}
