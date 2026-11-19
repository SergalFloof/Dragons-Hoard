package dragonshoard.binnie.core.network;

import dragonshoard.binnie.core.network.packet.MessageBinnie;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public interface IPacketID extends IOrdinaled {

    void onMessage(
            MessageBinnie message,
            Supplier<NetworkEvent.Context> contextSupplier
    );
}