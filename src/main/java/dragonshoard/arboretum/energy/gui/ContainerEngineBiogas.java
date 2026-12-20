
package dragonshoard.arboretum.energy.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import dragonshoard.arboretum.energy.inventory.InventoryEngineBiogas;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

public class ContainerEngineBiogas
        extends ContainerLiquidTanks<TileEngineBiogas> {

    public ContainerEngineBiogas(
            int containerId,
            Inventory playerInventory,
            TileEngineBiogas engine) {

        super(
                MenuRegistry.BIOGAS_ENGINE.get(),
                containerId,
                engine,
                playerInventory,
                8,
                84
        );

        addSlot(new SlotLiquidIn(
                engine,
                InventoryEngineBiogas.SLOT_CAN,
                143,
                40
        ));
    }

    public ContainerEngineBiogas(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(containerId, playerInventory, getEngine(playerInventory, data));
    }

    public TileEngineBiogas getEngine() {
        return tile;
    }

    private static TileEngineBiogas getEngine(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos)
                instanceof TileEngineBiogas engine) {
            return engine;
        }
        throw new IllegalStateException("No biogas engine block entity found at " + pos);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        sendPacketToListeners(new PacketGuiUpdate(tile));
    }
}
