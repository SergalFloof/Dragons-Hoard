
package dragonshoard.forestry.arboriculture.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.arboriculture.tiles.TileLeaves;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

public class PacketRipeningUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final int value;

    public PacketRipeningUpdate(TileLeaves leaves) {
        this.pos = leaves.getBlockPos();
        this.value = leaves.getFruitColour();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.RIPENING_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeVarInt(value);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            int value = data.readVarInt();

            ClientLevel level = Minecraft.getInstance().level;

            if (level == null) {
                return;
            }

            BlockEntity tile = CoreBlockEntityUtil.getTile(level, pos);

            if (tile instanceof IRipeningPacketReceiver receiver) {
                receiver.fromRipeningPacket(value);
            }
        }
    }
}
