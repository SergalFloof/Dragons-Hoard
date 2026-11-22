
package dragonshoard.forestry.botany.network;

import java.io.IOException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

public class PacketFieldKit extends ForestryPacket
        implements IForestryPacketClient {

    private final CompoundTag data;

    public PacketFieldKit(CompoundTag data) {
        this.data = data.copy();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.FIELD_KIT;
    }

    @Override
    protected void writeData(PacketBufferForestry buffer) {
        buffer.writeNbt(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry buffer,
                Player player
        ) throws IOException {
            CompoundTag data = buffer.readNbt();

            if (data != null) {
                PacketID.FIELDKIT.onUseFieldKit(data);
            }
        }
    }
}
