package dragonshoard.binnie.core.network;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.network.packet.MessageBinnie;

import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;

import java.util.function.Supplier;

public abstract class BinniePacketHandler {

    @Nullable
    private IPacketProvider provider;

    public BinniePacketHandler(final AbstractMod mod) {
        this.setProvider(mod);
    }

    private IPacketProvider getProvider() {
        Preconditions.checkState(
                this.provider != null,
                "provider has not been set."
        );

        return this.provider;
    }

    public void setProvider(final IPacketProvider provider) {
        this.provider = provider;
    }

    public void onMessage(
            final MessageBinnie message,
            final Supplier<NetworkEvent.Context> contextSupplier
    ) {
        final int packetId = message.getId();

        for (final IPacketID id : this.getProvider().getPacketIDs()) {
            if (id.ordinal() == packetId) {
                id.onMessage(message, contextSupplier);
                return;
            }
        }

        contextSupplier.get().setPacketHandled(true);
    }
}