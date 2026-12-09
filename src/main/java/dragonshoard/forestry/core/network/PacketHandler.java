package dragonshoard.forestry.core.network;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Log;

public final class PacketHandler {

    public static final String channelId = "FOR";
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
    		.named(new ResourceLocation(Constants.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private static boolean registered;

    public PacketHandler() {
        registerMessages();
    }

    public static synchronized void registerMessages() {
        if (registered) {
            return;
        }

        CHANNEL.messageBuilder(PacketMessage.class, 0)
                .encoder(PacketMessage::encode)
                .decoder(PacketMessage::decode)
                .consumerMainThread(PacketMessage::handle)
                .add();

        registered = true;
    }

    public static void sendPacket(IForestryPacket packet, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), createMessage(packet));
    }

    public static void sendPacketToServer(IForestryPacket packet) {
        CHANNEL.sendToServer(createMessage(packet));
    }

    private static PacketMessage createMessage(IForestryPacket packet) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(
                io.netty.buffer.Unpooled.buffer());

        try {
            buffer.writeByte(packet.getPacketId().ordinal());

            if (packet instanceof ForestryPacket forestryPacket) {
                forestryPacket.writeData(new PacketBufferForestry(buffer));
            } else {
                throw new IllegalArgumentException(
                        "Unsupported Forestry packet class: " + packet.getClass().getName());
            }

            return new PacketMessage(buffer.copy().array());
        } finally {
            buffer.release();
        }
    }

    private static void handleServerPacket(PacketBufferForestry data, ServerPlayer player)
            throws IOException {
        int index = Byte.toUnsignedInt(data.readByte());
        PacketIdServer[] values = PacketIdServer.VALUES;

        if (index >= values.length) {
            throw new IOException("Invalid server packet ID: " + index);
        }

        values[index].getPacketHandler().onPacketData(data, player);
    }

    private static void handleClientPacket(PacketBufferForestry data, Player player)
            throws IOException {
        int index = Byte.toUnsignedInt(data.readByte());
        PacketIdClient[] values = PacketIdClient.VALUES;

        if (index >= values.length) {
            throw new IOException("Invalid client packet ID: " + index);
        }

        values[index].getPacketHandler().onPacketData(data, player);
    }

    private static final class PacketMessage {

        private final byte[] payload;

        private PacketMessage(byte[] payload) {
            this.payload = payload;
        }

        private static void encode(PacketMessage message, FriendlyByteBuf buffer) {
            buffer.writeByteArray(message.payload);
        }

        private static PacketMessage decode(FriendlyByteBuf buffer) {
            return new PacketMessage(buffer.readByteArray());
        }

        private static void handle(
                PacketMessage message,
                java.util.function.Supplier<NetworkEvent.Context> contextSupplier) {

            NetworkEvent.Context context = contextSupplier.get();

            context.enqueueWork(() -> {
                FriendlyByteBuf buffer = new FriendlyByteBuf(
                        io.netty.buffer.Unpooled.wrappedBuffer(message.payload));
                PacketBufferForestry data = new PacketBufferForestry(buffer);

                try {
                    if (context.getDirection().getReceptionSide().isServer()) {
                        ServerPlayer sender = context.getSender();

                        if (sender != null) {
                            handleServerPacket(data, sender);
                        }
                    } else {
                        ClientHandler.handle(data);
                        return;
                    }
                } catch (IOException exception) {
                    Log.error("Network Error", exception);
                } finally {
                    if (context.getDirection().getReceptionSide().isServer()) {
                        data.release();
                    }
                }
            });

            context.setPacketHandled(true);
        }
    }

    private static final class ClientHandler {

        private static void handle(PacketBufferForestry data) {
            Player player = Minecraft.getInstance().player;

            if (player == null) {
                Log.error("Received Forestry packet before the client player exists.");
                data.release();
                return;
            }

            try {
                handleClientPacket(data, player);
            } catch (IOException exception) {
                Log.error("Network Error", exception);
            } finally {
                data.release();
            }
        }
    }
}