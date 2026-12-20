
package dragonshoard.arboretum.apiculture.network.packets;

import dragonshoard.arboretum.apiculture.tiles.TileCandle;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.core.world.CoreBlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketCandleUpdate extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;
    private final int colour;
    private final boolean lit;

    public PacketCandleUpdate(TileCandle tileCandle) {
        this.pos = tileCandle.getBlockPos();
        this.colour = tileCandle.getColour();
        this.lit = tileCandle.isLit();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.CANDLE_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeInt(colour);
        data.writeBoolean(lit);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            int colour = data.readInt();
            boolean lit = data.readBoolean();

            CoreBlockEntityUtil.actOnTile(
                    player.level(),
                    pos,
                    TileCandle.class,
                    tile -> tile.onPacketUpdate(colour, lit)
            );
        }
    }
}
