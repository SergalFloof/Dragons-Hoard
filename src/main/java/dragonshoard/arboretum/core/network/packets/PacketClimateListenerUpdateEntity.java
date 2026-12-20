
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketClimateListenerUpdateEntity extends ForestryPacket implements IForestryPacketClient {

    private final Entity entity;
    private final IClimateState state;

    public PacketClimateListenerUpdateEntity(Entity entity, IClimateState state) {
        this.entity = entity;
        this.state = state;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeEntityById(entity);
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
            Entity entity = data.readEntityById(player.level());
            IClimateState state = data.readClimateState();

            if (entity == null) {
                return;
            }

            IClimateListener listener = entity.getCapability(
                    ClimateCapabilities.CLIMATE_LISTENER
            ).resolve().orElse(null);

            if (listener != null) {
                listener.setClimateState(state);
            }
        }
    }
}
