
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.core.climate.ClimateRoot;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketClimateListenerUpdate extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;
    private final IClimateState state;

    public PacketClimateListenerUpdate(BlockPos pos, IClimateState state) {
        this.pos = pos;
        this.state = state;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeClimateState(state);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.CLIMATE_LISTENER_UPDATE;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            BlockPos pos = data.readBlockPos();
            IClimateState state = data.readClimateState();

            IClimateListener listener = ClimateRoot.getInstance()
                    .getListener(player.level(), pos);

            if (listener != null) {
                listener.setClimateState(state);
            }
        }
    }
}
