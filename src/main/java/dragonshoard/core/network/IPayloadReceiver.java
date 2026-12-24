package dragonshoard.core.network;

import java.io.IOException;

import net.minecraftforge.network.NetworkEvent;

@FunctionalInterface
public interface IPayloadReceiver {

    void receivePayload(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException;
}