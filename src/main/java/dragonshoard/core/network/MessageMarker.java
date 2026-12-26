package dragonshoard.core.network;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import dragonshoard.DragonsHoard;
import dragonshoard.api.IBuildCraftMod;
import dragonshoard.api.core.BCLog;
import dragonshoard.core.marker.MarkerCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class MessageMarker {

    private static final boolean DEBUG = MessageManager.DEBUG;
    private static final int MAX_POSITIONS = 32767;

    public boolean add;
    public boolean multiple;
    public final List<BlockPos> positions = new ArrayList<>();
    public boolean connection;
    public int cacheId;
    public int count;

    public MessageMarker() {
    }

    public void encode(PacketBufferBC buffer) {
        count = positions.size();

        if (count > MAX_POSITIONS) {
            throw new IllegalArgumentException(
                    "Too many marker positions: " + count
            );
        }

        multiple = count != 1;

        buffer.writeBoolean(add);
        buffer.writeBoolean(multiple);
        buffer.writeBoolean(connection);
        buffer.writeShort(cacheId);

        if (multiple) {
            buffer.writeShort(count);
        }

        for (BlockPos pos : positions) {
            buffer.writeBlockPos(pos);
        }
    }

    public static MessageMarker decode(PacketBufferBC buffer) {
        MessageMarker message = new MessageMarker();

        message.add = buffer.readBoolean();
        message.multiple = buffer.readBoolean();
        message.connection = buffer.readBoolean();
        message.cacheId = buffer.readShort();

        message.count = message.multiple
                ? buffer.readUnsignedShort()
                : 1;

        if (message.count > MAX_POSITIONS) {
            throw new IllegalArgumentException(
                    "Invalid marker position count: " + message.count
            );
        }

        if ((long) message.count * 8L > buffer.readableBytes()) {
            throw new IllegalArgumentException(
                    "Marker packet does not contain enough position data"
            );
        }

        for (int i = 0; i < message.count; i++) {
            message.positions.add(buffer.readBlockPos());
        }

        return message;
    }

    @Override
    public String toString() {
        boolean[] flags = {add, multiple, connection};

        return "Message Marker ["
                + Arrays.toString(flags)
                + ", cacheId " + cacheId
                + ", count = " + count
                + ", positions = " + positions
                + "]";
    }

    public static void handle(
            MessageMarker message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            Level level = net.minecraft.client.Minecraft
                    .getInstance().level;

            if (level == null) {
                if (DEBUG) {
                    BCLog.logger.warn(
                            "[lib.messages][marker] The world was null for a message!"
                    );
                }
                return;
            }

            if (message.cacheId < 0
                    || message.cacheId >= MarkerCache.CACHES.size()) {
                if (DEBUG) {
                    BCLog.logger.warn(
                            "[lib.messages][marker] The cache ID "
                                    + message.cacheId
                                    + " was invalid!"
                    );
                }
                return;
            }

            MarkerCache<?> cache = MarkerCache.CACHES.get(message.cacheId);
            cache.getSubCache(level).handleMessageMain(message);
        });

        context.setPacketHandled(true);
    }
    
    private enum NetworkModule implements IBuildCraftMod {
        INSTANCE;

        @Override
        public String getModId() {
            return DragonsHoard.MOD_ID;
        }
    }

    public static void register() {
        MessageManager.registerMessageClass(
                NetworkModule.INSTANCE,
                MessageMarker.class,
                MessageMarker::encode,
                MessageMarker::decode,
                MessageMarker::handle,
                NetworkDirection.PLAY_TO_CLIENT
        );
    }
}