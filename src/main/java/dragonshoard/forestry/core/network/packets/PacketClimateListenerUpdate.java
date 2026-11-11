
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.core.climate.ClimateRoot;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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

    @SideOnly(Side.CLIENT)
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
