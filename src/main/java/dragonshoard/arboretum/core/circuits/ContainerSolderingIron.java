package dragonshoard.arboretum.core.circuits;

import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.core.gui.ContainerItemInventory;
import dragonshoard.arboretum.core.gui.IGuiSelectable;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.inventory.ItemInventorySolderingIron;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.packets.PacketGuiLayoutSelect;
import dragonshoard.arboretum.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public class ContainerSolderingIron
        extends ContainerItemInventory<ItemInventorySolderingIron>
        implements IGuiSelectable {

    public ContainerSolderingIron(
            Player player,
            ItemInventorySolderingIron inventory
    ) {
        this(MenuRegistry.SOLDERING_IRON.get(), 0, player, inventory);
    }

    public ContainerSolderingIron(
            MenuType<?> menuType,
            int containerId,
            Player player,
            ItemInventorySolderingIron inventory
    ) {
        super(menuType, containerId, inventory, player.getInventory(), 8, 123);

        // Input
        addForestrySlot(new SlotFiltered(inventory, 0, 152, 12));

        // Output
        addForestrySlot(new SlotOutput(inventory, 1, 152, 92));

        // Ingredients
        addForestrySlot(new SlotFiltered(inventory, 2, 12, 32));
        addForestrySlot(new SlotFiltered(inventory, 3, 12, 52));
        addForestrySlot(new SlotFiltered(inventory, 4, 12, 72));
        addForestrySlot(new SlotFiltered(inventory, 5, 12, 92));
    }

    public ICircuitLayout getLayout() {
        return inventory.getLayout();
    }

    public static void advanceSelection(int index) {
        sendSelectionChange(index, 0);
    }

    public static void regressSelection(int index) {
        sendSelectionChange(index, 1);
    }

    private static void sendSelectionChange(int index, int advance) {
        IForestryPacketServer packet =
                new PacketGuiSelectRequest(index, advance);

        NetworkUtil.sendToServer(packet);
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        if (secondary == 0) {
            if (primary == 0) {
                inventory.advanceLayout();
            }
        } else if (primary == 0) {
            inventory.regressLayout();
        }

        IForestryPacketClient packetResponse =
                new PacketGuiLayoutSelect(inventory.getLayout().getUID());

        NetworkUtil.sendToPlayer(packetResponse, player);
    }

    public void setLayout(ICircuitLayout layout) {
        inventory.setLayout(layout);
    }
}
