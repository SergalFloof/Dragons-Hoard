
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.core.ILocatable;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.IStreamableGui;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.tiles.TileUtil;

public class PacketGuiUpdate extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;
    private final IStreamableGui guiDataTile;

    public <T extends IStreamableGui & ILocatable> PacketGuiUpdate(T guiDataTile) {
        this.pos = guiDataTile.getCoordinates();
        this.guiDataTile = guiDataTile;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        guiDataTile.writeGuiData(data);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_UPDATE;
    }

    @SideOnly(Side.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            BlockPos pos = data.readBlockPos();

            IStreamableGui tile = TileUtil.getTile(
                    player.level(),
                    pos,
                    IStreamableGui.class
            );

            if (tile != null) {
                tile.readGuiData(data);
            }
        }
    }
}
