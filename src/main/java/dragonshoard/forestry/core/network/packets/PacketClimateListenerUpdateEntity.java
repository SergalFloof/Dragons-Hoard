
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.climate.ClimateCapabilities;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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

    @SideOnly(Side.CLIENT)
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
