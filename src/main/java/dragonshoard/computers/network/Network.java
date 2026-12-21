package dragonshoard.computers.network;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.BiConsumer;

public final class Network
{
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
        .named(new ResourceLocation(DragonsComputers.MOD_ID, "main"))
        .networkProtocolVersion(() -> PROTOCOL_VERSION)
        .clientAcceptedVersions(PROTOCOL_VERSION::equals)
        .serverAcceptedVersions(PROTOCOL_VERSION::equals)
        .simpleChannel();

    private static boolean registered = false;

    private Network()
    {
    }

    /**
     * Registers the packet type and its handler.
     */
    public static void register(BiConsumer<ComputerCraftPacket, Player> packetHandler)
    {
        if (registered)
        {
            return;
        }

        registered = true;

        CHANNEL.registerMessage(
            0,
            ComputerCraftPacket.class,
            ComputerCraftPacket::toBytes,
            Network::decodePacket,
            (packet, contextSupplier) ->
            {
                NetworkEvent.Context context = contextSupplier.get();

                context.enqueueWork(() ->
                {
                    Player sender = context.getSender();
                    packetHandler.accept(packet, sender);
                });

                context.setPacketHandled(true);
            },
            Optional.empty()
        );
    }

    private static ComputerCraftPacket decodePacket(ByteBuf buffer)
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.fromBytes(buffer);
        return packet;
    }

    /**
     * Sends a packet to a specific player.
     */
    public static void sendToPlayer(ServerPlayer player, ComputerCraftPacket packet)
    {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /**
     * Sends a packet to every connected player.
     */
    public static void sendToAllPlayers(ComputerCraftPacket packet)
    {
        CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
    }

    /**
     * Sends a packet from the client to the server.
     */
    public static void sendToServer(ComputerCraftPacket packet)
    {
        CHANNEL.sendToServer(packet);
    }
}