package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.ItemInventoryHabitatLocator;
import dragonshoard.arboretum.core.gui.ContainerItemInventory;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class ContainerHabitatLocator extends ContainerItemInventory<ItemInventoryHabitatLocator> {

    public ContainerHabitatLocator(Player player, ItemInventoryHabitatLocator inventory) {
        super(inventory, player.getInventory(), 8, 102);

        // Energy
        addForestrySlot(new SlotFiltered(inventory, 2, 152, 8));

        // Bee to analyze
        addForestrySlot(new SlotFiltered(inventory, 0, 152, 32));

        // Analyzed bee
        addForestrySlot(new SlotOutput(inventory, 1, 152, 75));
    }
    
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}