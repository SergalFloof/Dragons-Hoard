package dragonshoard.forestry.database.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import dragonshoard.forestry.core.gui.ContainerAnalyzerProvider;
import dragonshoard.forestry.core.gui.ContainerForestry;
import dragonshoard.forestry.core.gui.slots.SlotFilteredInventory;
import dragonshoard.forestry.database.tiles.TileDatabase;
import dragonshoard.forestry.registration.MenuRegistry;

public class ContainerDatabase extends ContainerAnalyzerProvider<TileDatabase> {

    public ContainerDatabase(TileDatabase tileForestry, Inventory playerInventory) {
        this(-1, playerInventory, tileForestry);
    }

    public ContainerDatabase(
            int containerId,
            Inventory playerInventory,
            TileDatabase tileForestry
    ) {
        super(
                MenuRegistry.DATABASE.get(),
                containerId,
                tileForestry,
                playerInventory,
                29,
                120
        );

        addInventory(this, tileForestry);
    }

    private static void addInventory(ContainerForestry container, TileDatabase inventory) {
        // Hidden slots used to synchronize the database inventory with the client.
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            container.addForestrySlot(
                    new SlotFilteredInventory(inventory, i, -10000, -10000)
            );
        }
    }

    public IItemHandler getItemHandler() {
        return new InvWrapper(tile.getInternalInventory());
    }
}