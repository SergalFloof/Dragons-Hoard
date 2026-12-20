
package dragonshoard.arboretum.energy.gui;

import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

public class ContainerEnginePeat extends ContainerTile<TileEnginePeat> {

    public ContainerEnginePeat(
            int containerId,
            Inventory playerInventory,
            TileEnginePeat tile) {

        super(
                MenuRegistry.PEAT_ENGINE.get(),
                containerId,
                tile,
                playerInventory,
                8,
                84
        );

        addSlot(new SlotFiltered(tile, 0, 44, 46));

        addSlot(new SlotOutput(tile, 1, 98, 35));
        addSlot(new SlotOutput(tile, 2, 98, 53));
        addSlot(new SlotOutput(tile, 3, 116, 35));
        addSlot(new SlotOutput(tile, 4, 116, 53));
    }

    public ContainerEnginePeat(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(containerId, playerInventory, getEngine(playerInventory, data));
    }

    public TileEnginePeat getEngine() {
        return tile;
    }

    private static TileEnginePeat getEngine(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos)
                instanceof TileEnginePeat engine) {
            return engine;
        }
        throw new IllegalStateException("No peat engine block entity found at " + pos);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        sendPacketToListeners(new PacketGuiUpdate(tile));
    }
}
