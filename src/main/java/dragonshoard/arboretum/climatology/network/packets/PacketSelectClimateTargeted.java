
package dragonshoard.arboretum.climatology.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import dragonshoard.arboretum.api.climate.IClimateHousing;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.core.world.CoreBlockEntityUtil;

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

            IClimateHousing housing = CoreBlockEntityUtil.getTile(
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
