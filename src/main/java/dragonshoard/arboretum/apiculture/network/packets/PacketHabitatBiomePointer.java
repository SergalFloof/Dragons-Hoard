package dragonshoard.arboretum.apiculture.network.packets;

import dragonshoard.arboretum.apiculture.render.TextureHabitatLocator;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public class PacketHabitatBiomePointer extends ForestryPacket implements IForestryPacketClient {
    private final BlockPos pos;

    public PacketHabitatBiomePointer(BlockPos coordinates) {
        this.pos = coordinates;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.HABITAT_BIOME_POINTER;
    }

    public static class Handler implements IForestryPacketHandlerClient {
        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            TextureHabitatLocator.getInstance().setTargetCoordinates(pos);
        }
    }
}