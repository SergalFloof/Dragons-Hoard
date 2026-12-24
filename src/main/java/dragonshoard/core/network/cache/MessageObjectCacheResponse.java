package dragonshoard.core.network.cache;

import java.io.IOException;
import java.util.function.Supplier;

import dragonshoard.core.network.PacketBufferBC;
import io.netty.buffer.Unpooled;
import net.minecraftforge.network.NetworkEvent;

public class MessageObjectCacheResponse {

    private static final int MAX_IDS = 32767;
    private static final int MAX_VALUE_SIZE = 65535;

    private int cacheId;
    private int[] ids;
    private byte[][] values;

    public MessageObjectCacheResponse() {
    }

    MessageObjectCacheResponse(int cacheId, int[] ids, byte[][] values) {
        if (ids.length != values.length || ids.length > MAX_IDS) {
            throw new IllegalArgumentException(
                    "Invalid object cache response arrays"
            );
        }

        if (cacheId < 0 || cacheId > 255) {
            throw new IllegalArgumentException(
                    "Invalid object cache ID: " + cacheId
            );
        }

        this.cacheId = cacheId;
        this.ids = ids.clone();
        this.values = new byte[values.length][];

        for (int i = 0; i < values.length; i++) {
            if (values[i] == null || values[i].length > MAX_VALUE_SIZE) {
                throw new IllegalArgumentException(
                        "Invalid cached value size at index " + i
                );
            }

            this.values[i] = values[i].clone();
        }
    }

    public void encode(PacketBufferBC buffer) {
        if (ids == null || values == null
                || ids.length != values.length
                || ids.length > MAX_IDS) {
            throw new IllegalStateException(
                    "Invalid object cache response"
            );
        }

        buffer.writeByte(cacheId);
        buffer.writeShort(ids.length);

        for (int i = 0; i < ids.length; i++) {
            byte[] value = values[i];

            if (value == null || value.length > MAX_VALUE_SIZE) {
                throw new IllegalStateException(
                        "Invalid cached value size at index " + i
                );
            }

            buffer.writeInt(ids[i]);
            buffer.writeShort(value.length);
            buffer.writeBytes(value);
        }
    }

    public static MessageObjectCacheResponse decode(
            PacketBufferBC buffer
    ) {
        MessageObjectCacheResponse message =
                new MessageObjectCacheResponse();

        message.cacheId = buffer.readUnsignedByte();

        int count = buffer.readUnsignedShort();

        if (count > MAX_IDS || buffer.readableBytes() < count * 6L) {
            throw new IllegalArgumentException(
                    "Invalid object cache response count: " + count
            );
        }

        message.ids = new int[count];
        message.values = new byte[count][];

        for (int i = 0; i < count; i++) {
            message.ids[i] = buffer.readInt();

            int length = buffer.readUnsignedShort();

            if (length > MAX_VALUE_SIZE
                    || length > buffer.readableBytes()) {
                throw new IllegalArgumentException(
                        "Invalid cached value length: " + length
                );
            }

            message.values[i] = new byte[length];
            buffer.readBytes(message.values[i]);
        }

        return message;
    }

    public static void handle(
            MessageObjectCacheResponse message,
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

            for (int i = 0; i < message.ids.length; i++) {
                PacketBufferBC payload = new PacketBufferBC(
                        Unpooled.copiedBuffer(message.values[i])
                );

                try {
                    cache.readObjectClient(message.ids[i], payload);

                    if (payload.isReadable()) {
                        throw new IOException(
                                "Unconsumed bytes in cached object "
                                        + message.ids[i]
                        );
                    }
                } catch (IOException exception) {
                    throw new RuntimeException(exception);
                } finally {
                    payload.release();
                }
            }
        });

        context.setPacketHandled(true);
    }
}