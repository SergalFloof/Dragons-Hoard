package forestry.database.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import forestry.core.gui.ContainerAnalyzerProvider;
import forestry.core.gui.ContainerForestry;
import forestry.core.gui.slots.SlotFilteredInventory;
import forestry.database.tiles.TileDatabase;

public class ContainerDatabase extends ContainerAnalyzerProvider<TileDatabase> {

    public ContainerDatabase(TileDatabase tileForestry, Inventory playerInventory) {
        super(tileForestry, playerInventory, 29, 120);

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