
package dragonshoard.forestry.climatology.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.climate.IClimateHousing;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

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
