package dragonshoard.core.network;

import java.io.IOException;
import java.util.function.Supplier;


import dragonshoard.api.core.BCLog;
import dragonshoard.core.gui.ContainerBC_Neptune;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;

public class MessageContainer {

    private final int windowId;
    private final int msgId;
    private final PacketBufferBC payload;

    public MessageContainer(
            int windowId,
            int msgId,
            PacketBufferBC payload
    ) {
        this.windowId = windowId;
        this.msgId = msgId;
        this.payload = payload;

        if (payload.readableBytes() > 65535) {
            throw new IllegalStateException(
                    "Container payload exceeds maximum size: "
                            + payload.readableBytes()
            );
        }
    }

    public void encode(PacketBufferBC buffer) {
        int length = payload.readableBytes();

        if (length > 65535) {
            throw new IllegalStateException(
                    "Container payload exceeds maximum size: " + length
            );
        }

        buffer.writeInt(windowId);
        buffer.writeShort(msgId);
        buffer.writeShort(length);
        buffer.writeBytes(payload, payload.readerIndex(), length);
    }

    public static MessageContainer decode(PacketBufferBC buffer) {
        int windowId = buffer.readInt();
        int msgId = buffer.readUnsignedShort();
        int payloadSize = buffer.readUnsignedShort();

        if (payloadSize > buffer.readableBytes()) {
            throw new IllegalArgumentException(
                    "Invalid container payload size: " + payloadSize
            );
        }

        PacketBufferBC payload = new PacketBufferBC(
                buffer.readBytes(payloadSize)
        );

        return new MessageContainer(windowId, msgId, payload);
    }

    public static void handle(
            MessageContainer message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            try {
                if (context.getDirection().getReceptionSide().isServer()) {
                    ServerPlayer player = context.getSender();

                    if (player != null) {
                        handleForPlayer(message, player, context, true);
                    }
                } else {
                    DistExecutor.unsafeRunWhenOn(
                            Dist.CLIENT,
                            () -> () -> {
                                Player player = Minecraft.getInstance().player;

                                if (player != null) {
                                    handleForPlayer(
                                            message,
                                            player,
                                            context,
                                            false
                                    );
                                }
                            }
                    );
                }
            } finally {
                message.payload.release();
            }
        });

        context.setPacketHandled(true);
    }

    private static void handleForPlayer(
            MessageContainer message,
            Player player,
            NetworkEvent.Context context,
            boolean serverSide
    ) {
        if (!(player.containerMenu instanceof ContainerBC_Neptune container)
                || container.containerId != message.windowId) {
            return;
        }

        try {
            container.readMessage(
                    message.msgId,
                    message.payload,
                    context
            );

            if (message.payload.isReadable()) {
                String extra = container.getClass()
                        + ", id = "
                        + container.getIdAllocator().getNameFor(message.msgId);

                BCLog.logger.warn(
                        "Container packet was not fully read: " + extra
                );
            }
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }
    
    private enum NetworkModule implements dragonshoard.api.IBuildCraftMod {
        INSTANCE;

        @Override
        public String getModId() {
            return dragonshoard.DragonsHoard.MOD_ID;
        }
    }

    public static void register() {
        MessageManager.registerMessageClass(
                NetworkModule.INSTANCE,
                MessageContainer.class,
                MessageContainer::encode,
                MessageContainer::decode,
                MessageContainer::handle,
                null
        );
    }
}