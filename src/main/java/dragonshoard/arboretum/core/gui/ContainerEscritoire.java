package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.inventory.InventoryEscritoire;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import dragonshoard.arboretum.core.tiles.EscritoireGame;
import dragonshoard.arboretum.core.tiles.TileEscritoire;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.server.level.ServerPlayer;

public class ContainerEscritoire extends ContainerTile<TileEscritoire>
        implements IGuiSelectable {

    private long lastUpdate;

    public ContainerEscritoire(
            int containerId,
            Player player,
            TileEscritoire tile
    ) {
        super(MenuRegistry.ESCRITOIRE.get(), containerId, tile, player.getInventory(), 34, 153);

        // Analyze slot
        addSlot(
                new SlotFiltered(
                        this.tile,
                        InventoryEscritoire.SLOT_ANALYZE,
                        97,
                        67
                ).setPickupWatcher(this.tile).setStackLimit(1)
        );

        for (int i = 0; i < InventoryEscritoire.SLOTS_INPUT_COUNT; i++) {
        	addSlot(
        	        new SlotFiltered(
        	                this.tile,
        	                InventoryEscritoire.SLOT_INPUT_1 + i,
        	                17,
        	                49 + i * 18
        	        )
        	);
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                addSlot(
                        new SlotOutput(
                                this.tile,
                                InventoryEscritoire.SLOT_RESULTS_1 + i * 2 + j,
                                177 + j * 18,
                                85 + i * 18
                        )
                );
            }
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        long gameLastUpdate = tile.getGame().getLastUpdate();
        if (lastUpdate != gameLastUpdate) {
            lastUpdate = gameLastUpdate;
            sendPacketToListeners(new PacketGuiUpdate(tile));
        }
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        EscritoireGame.Status status = tile.getGame().getStatus();
        if (status != EscritoireGame.Status.PLAYING) {
            return;
        }

        if (primary == -1) {
            tile.probe();
        } else {
            tile.choose(player.getGameProfile(), primary);
        }
    }
}
