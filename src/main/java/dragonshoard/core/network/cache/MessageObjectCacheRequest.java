package dragonshoard.core.network.cache;

import java.util.function.Supplier;

import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.PacketBufferBC;
import io.netty.buffer.Unpooled;
import net.minecraftforge.network.NetworkEvent;

public class MessageObjectCacheRequest {

    private static final int MAX_IDS = 32767;

    private int cacheId;
    private int[] ids;

    public MessageObjectCacheRequest() {
    }

    MessageObjectCacheRequest(NetworkedObjectCache<?> cache, int[] ids) {
        this.cacheId = BuildCraftObjectCaches.CACHES.indexOf(cache);

        if (cacheId < 0 || cacheId > 255) {
            throw new IllegalArgumentException(
                    "Invalid object cache ID: " + cacheId
            );
        }

        if (ids.length > MAX_IDS) {
            throw new IllegalStateException(
                    "Tried to request too many IDs! (" + ids.length + ")"
            );
        }

        this.ids = ids.clone();
    }

    public void encode(PacketBufferBC buffer) {
        if (ids == null || ids.length > MAX_IDS) {
            throw new IllegalStateException("Invalid object cache request");
        }

        buffer.writeByte(cacheId);
        buffer.writeShort(ids.length);

        for (int id : ids) {
            buffer.writeInt(id);
        }
    }

    public static MessageObjectCacheRequest decode(PacketBufferBC buffer) {
        MessageObjectCacheRequest message = new MessageObjectCacheRequest();

        message.cacheId = buffer.readUnsignedByte();

        int idCount = buffer.readUnsignedShort();

        if (idCount > MAX_IDS || buffer.readableBytes() < idCount * 4L) {
            throw new IllegalArgumentException(
                    "Invalid object cache request size: " + idCount
            );
        }

        message.ids = new int[idCount];

        for (int i = 0; i < idCount; i++) {
            message.ids[i] = buffer.readInt();
        }

        return message;
    }

    public static void handle(
            MessageObjectCacheRequest message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            if (message.cacheId < 0
                    || message.cacheId >= BuildCraftObjectCaches.CACHES.size()) {
                return;
            }

            NetworkedObjectCache<?> cache =
                    BuildCraftObjectCaches.CACHES.get(message.cacheId);

            byte[][] values = new byte[message.ids.length][];

            PacketBufferBC buffer =
                    new PacketBufferBC(Unpooled.buffer());

            try {
                for (int i = 0; i < message.ids.length; i++) {
                    cache.writeObjectServer(message.ids[i], buffer);

                    values[i] = new byte[buffer.readableBytes()];
                    buffer.readBytes(values[i]);
                    buffer.clear();
                }

                MessageManager.sendTo(
                        new MessageObjectCacheResponse(
                                message.cacheId,
                                message.ids,
                                values
                        ),
                        context.getSender()
                );
            } finally {
                buffer.release();
            }
        });

        context.setPacketHandled(true);
    }
}