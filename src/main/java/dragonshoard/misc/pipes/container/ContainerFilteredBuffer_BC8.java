package dragonshoard.misc.pipes.container;

import dragonshoard.core.gui.ContainerBCTile;
import dragonshoard.core.gui.slot.SlotBase;
import dragonshoard.core.gui.slot.SlotPhantom;
import dragonshoard.misc.pipes.tile.TileFilteredBuffer;

import net.minecraft.world.entity.player.Player;

public class ContainerFilteredBuffer_BC8
        extends ContainerBCTile<TileFilteredBuffer> {

    public ContainerFilteredBuffer_BC8(
            Player player,
            TileFilteredBuffer tile
    ) {
        super(player, tile);

        addFullPlayerInventory(86);

        for (int i = 0; i < 9; i++) {
            addSlot(new SlotPhantom(
                    tile.invFilter,
                    i,
                    8 + i * 18,
                    27,
                    false
            ));

            addSlot(new SlotBase(
                    tile.invMain,
                    i,
                    8 + i * 18,
                    61
            ));
        }
    }
}