package dragonshoard.forestry.apiculture.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.apiculture.render.TextureHabitatLocator;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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