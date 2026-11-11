
package forestry.climatology.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import forestry.api.climate.IClimateHousing;
import forestry.api.climate.IClimateState;
import forestry.api.climate.IClimateTransformer;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketHandlerServer;
import forestry.core.network.IForestryPacketServer;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdServer;
import forestry.core.tiles.TileUtil;

public class PacketSelectClimateTargeted
        extends ForestryPacket
        implements IForestryPacketServer {

    private final BlockPos pos;
    private final IClimateState climateState;

    public PacketSelectClimateTargeted(
            BlockPos pos,
            IClimateState climateState) {

        this.pos = pos;
        this.climateState = climateState;
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.SELECT_CLIMATE_TARGETED;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeClimateState(climateState);
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player) {

            BlockPos pos = data.readBlockPos();
            IClimateState climateState = data.readClimateState();

            IClimateHousing housing = TileUtil.getTile(
                    player.level(),
                    pos,
                    IClimateHousing.class
            );

            if (housing != null) {
                IClimateTransformer transformer = housing.getTransformer();
                transformer.setTarget(climateState);
            }
        }
    }
}
