
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.inventory.ItemInventoryImprinter;
import dragonshoard.arboretum.apiculture.network.packets.PacketImprintSelectionResponse;
import dragonshoard.arboretum.core.gui.ContainerItemInventory;
import dragonshoard.arboretum.core.gui.IGuiSelectable;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class ContainerImprinter
        extends ContainerItemInventory<ItemInventoryImprinter>
        implements IGuiSelectable {

    public ContainerImprinter(Inventory playerInventory, ItemInventoryImprinter inventory) {
        super(inventory, playerInventory, 8, 103);

        // Input
        addForestrySlot(new SlotFiltered(inventory, 0, 152, 12));

        // Output
        addForestrySlot(new SlotOutput(inventory, 1, 152, 72));
    }

    @Override
    public void handleSelectionRequest(ServerPlayer player, int primary, int secondary) {
        if (primary == 0) {
            if (secondary == 0) {
                inventory.advancePrimary();
            } else {
                inventory.regressPrimary();
            }
        } else {
            if (secondary == 0) {
                inventory.advanceSecondary();
            } else {
                inventory.regressSecondary();
            }
        }

        PacketImprintSelectionResponse packetResponse =
                new PacketImprintSelectionResponse(
                        inventory.getPrimaryIndex(),
                        inventory.getSecondaryIndex()
                );

        NetworkUtil.sendToPlayer(packetResponse, player);
    }

    public void setSelection(int primary, int secondary) {
        inventory.setPrimaryIndex(primary);
        inventory.setSecondaryIndex(secondary);
    }
    
    @Override
    public boolean stillValid(Player player) {
        return inventory.stillValid(player);
    }

}
