
package dragonshoard.core.gui;

import java.io.IOException;

import dragonshoard.core.network.IPayloadReceiver;
import dragonshoard.core.network.IPayloadWriter;
import dragonshoard.core.network.PacketBufferBC;

import net.minecraftforge.network.NetworkEvent;

public abstract class Widget_Neptune<C extends ContainerBC_Neptune>
        implements IPayloadReceiver {

    public final C container;

    protected Widget_Neptune(C container) {
        this.container = container;
    }

    public boolean isRemote() {
        return container.player.level().isClientSide;
    }

    protected final void sendWidgetData(IPayloadWriter writer) {
        container.sendWidgetData(this, writer);
    }

    public void handleWidgetDataServer(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException {
    }

    public void handleWidgetDataClient(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException {
    }

    @Override
    public void receivePayload(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException {
        if (context.getDirection().getReceptionSide().isServer()) {
            handleWidgetDataServer(context, buffer);
        } else {
            handleWidgetDataClient(context, buffer);
        }
    }
}
