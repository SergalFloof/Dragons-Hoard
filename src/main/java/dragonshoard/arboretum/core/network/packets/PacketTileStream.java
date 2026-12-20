package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketTileStream extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;
    private final IStreamable streamable;

    public <T extends BlockEntity & IStreamable> PacketTileStream(T streamable) {
        this.pos = streamable.getBlockPos();
        this.streamable = streamable;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.TILE_FORESTRY_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        streamable.writeData(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            BlockPos pos = data.readBlockPos();

            IStreamable tile = CoreBlockEntityUtil.getTile(player.level(), pos, IStreamable.class);
            if (tile != null) {
                tile.readData(data);
            }
        }
    }
}