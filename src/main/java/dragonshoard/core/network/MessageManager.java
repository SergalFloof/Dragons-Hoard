package dragonshoard.core.network;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Function;

import dragonshoard.api.IBuildCraftMod;
import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class MessageManager {

    public static final boolean DEBUG =
            BCDebugging.shouldDebugLog("lib.messages");

    private static final String PROTOCOL_VERSION = "1";

    private static final Map<IBuildCraftMod, PerModHandler> MOD_HANDLERS =
            new TreeMap<>(MessageManager::compareMods);

    private static final Map<Class<?>, PerMessageInfo<?>> MESSAGE_HANDLERS =
            new HashMap<>();

    private static boolean registered;

    private MessageManager() {
    }

    private static int compareMods(IBuildCraftMod modA, IBuildCraftMod modB) {
        if (modA instanceof Enum<?> enumA
                && modB instanceof Enum<?> enumB
                && enumA.getDeclaringClass() == enumB.getDeclaringClass()) {
            return Integer.compare(enumA.ordinal(), enumB.ordinal());
        }

        return modA.getModId().compareTo(modB.getModId());
    }

    private static class PerModHandler {

        final IBuildCraftMod module;
        final SimpleChannel channel;

        final SortedMap<Class<?>, PerMessageInfo<?>> knownMessages =
                new TreeMap<>(Comparator.comparing(Class::getName));

        PerModHandler(IBuildCraftMod module) {
            this.module = module;

            ResourceLocation channelId =
                    new ResourceLocation(module.getModId(), "second");

            this.channel = NetworkRegistry.newSimpleChannel(
                    channelId,
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals
            );
        }
    }

    private static class PerMessageInfo<T> {

        final PerModHandler modHandler;
        final Class<T> messageClass;

        final BiConsumer<T, PacketBufferBC> encoder;
        final Function<PacketBufferBC, T> decoder;
        final BiConsumer<T, java.util.function.Supplier<NetworkEvent.Context>> handler;
        final Optional<NetworkDirection> direction;

        PerMessageInfo(
                PerModHandler modHandler,
                Class<T> messageClass,
                BiConsumer<T, PacketBufferBC> encoder,
                Function<PacketBufferBC, T> decoder,
                BiConsumer<T, java.util.function.Supplier<NetworkEvent.Context>> handler,
                Optional<NetworkDirection> direction
        ) {
            this.modHandler = modHandler;
            this.messageClass = messageClass;
            this.encoder = encoder;
            this.decoder = decoder;
            this.handler = handler;
            this.direction = direction;
        }

        void register(int id) {
            modHandler.channel.registerMessage(
                    id,
                    messageClass,
                    (message, buffer) -> encoder.accept(message, PacketBufferBC.asPacketBufferBc(buffer)),
                    buffer -> decoder.apply(PacketBufferBC.asPacketBufferBc(buffer)),
                    (message, context) -> handler.accept(message, context),
                    direction
            );

            if (DEBUG) {
                BCLog.logger.info(
                        "[lib.messages] Registered "
                                + messageClass.getName()
                                + " for "
                                + modHandler.module.getModId()
                                + " with direction "
                                + direction
                );
            }
        }
    }

    /**
     * Registers a packet for a BuildCraft module.
     *
     * Register all packets before calling fmlPostInit().
     *
     * A null direction allows the packet to travel in either direction.
     */
    public static <T> void registerMessageClass(
            IBuildCraftMod module,
            Class<T> messageClass,
            BiConsumer<T, PacketBufferBC> encoder,
            Function<PacketBufferBC, T> decoder,
            BiConsumer<T, java.util.function.Supplier<NetworkEvent.Context>> handler,
            NetworkDirection direction
    ) {
        if (registered) {
            throw new IllegalStateException(
                    "Cannot register packet after MessageManager registration"
            );
        }

        PerModHandler modHandler =
                MOD_HANDLERS.computeIfAbsent(module, PerModHandler::new);

        if (modHandler.knownMessages.containsKey(messageClass)) {
            throw new IllegalStateException(
                    "Packet already registered: " + messageClass.getName()
            );
        }

        PerMessageInfo<T> info = new PerMessageInfo<>(
                modHandler,
                messageClass,
                encoder,
                decoder,
                handler,
                Optional.ofNullable(direction)
        );

        modHandler.knownMessages.put(messageClass, info);
        MESSAGE_HANDLERS.put(messageClass, info);
    }

    /**
     * Registers all queued packets in a stable order.
     */
    public static void fmlPostInit() {
        if (registered) {
            return;
        }

        if (DEBUG) {
            BCLog.logger.info(
                    "[lib.messages] Registering packet channels"
            );
        }

        for (PerModHandler modHandler : MOD_HANDLERS.values()) {
            int id = 0;

            for (PerMessageInfo<?> info : modHandler.knownMessages.values()) {
                info.register(id++);
            }

            if (DEBUG) {
                BCLog.logger.info(
                        "[lib.messages] Registered "
                                + id
                                + " packets for "
                                + modHandler.module.getModId()
                );
            }
        }

        registered = true;
    }

    private static PerMessageInfo<?> getMessageInfo(Object message) {
        PerMessageInfo<?> info = MESSAGE_HANDLERS.get(message.getClass());

        if (info == null) {
            throw new IllegalArgumentException(
                    "Cannot send unregistered message "
                            + message.getClass().getName()
            );
        }

        return info;
    }

    public static <T> void sendToServer(T message) {
        getMessageInfo(message).modHandler.channel.send(
                PacketDistributor.SERVER.noArg(),
                message
        );
    }

    public static <T> void sendTo(T message, ServerPlayer player) {
        getMessageInfo(message).modHandler.channel.send(
                PacketDistributor.PLAYER.with(() -> player),
                message
        );
    }

    public static <T> void sendToAll(T message) {
        getMessageInfo(message).modHandler.channel.send(
                PacketDistributor.ALL.noArg(),
                message
        );
    }
    
    public static <T> void sendToAllTrackingChunk(
            T message,
            net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.BlockPos pos
    ) {
        getMessageInfo(message).modHandler.channel.send(
                PacketDistributor.TRACKING_CHUNK.with(
                        () -> level.getChunkAt(pos)
                ),
                message
        );
    }

    public static <T> void sendToAllAround(
            T message,
            ServerPlayer excludedPlayer,
            double x,
            double y,
            double z,
            double radius
    ) {
        getMessageInfo(message).modHandler.channel.send(
                PacketDistributor.NEAR.with(() ->
                        new PacketDistributor.TargetPoint(
                                x,
                                y,
                                z,
                                radius,
                                excludedPlayer.level().dimension()
                        )
                ),
                message
        );
    }

    public static <T> void sendToDimension(T message, ServerPlayer player) {
        getMessageInfo(message).modHandler.channel.send(
        		PacketDistributor.DIMENSION.with(
        		        () -> player.level().dimension()
                ),
                message
        );
    }

    public static SimpleChannel getChannel(IBuildCraftMod module) {
        PerModHandler handler = MOD_HANDLERS.get(module);

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No network channel registered for " + module.getModId()
            );
        }

        return handler.channel;
    }
}