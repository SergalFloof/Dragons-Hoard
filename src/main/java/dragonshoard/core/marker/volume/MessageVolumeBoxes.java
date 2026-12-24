
package dragonshoard.core.marker.volume;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.Unpooled;

import dragonshoard.api.IBuildCraftMod;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.PacketBufferBC;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;

public class MessageVolumeBoxes {

    private final List<byte[]> buffers = new ArrayList<>();

    public MessageVolumeBoxes() {
    }

    public MessageVolumeBoxes(List<VolumeBox> volumeBoxes) {
        for (VolumeBox volumeBox : volumeBoxes) {
            PacketBufferBC buffer =
                    new PacketBufferBC(Unpooled.buffer());

            volumeBox.toBytes(buffer);

            byte[] data = new byte[buffer.readableBytes()];
            buffer.getBytes(buffer.readerIndex(), data);

            buffers.add(data);
            buffer.release();
        }
    }

    public void toBytes(PacketBufferBC buffer) {
        buffer.writeInt(buffers.size());

        for (byte[] data : buffers) {
            buffer.writeVarInt(data.length);
            buffer.writeBytes(data);
        }
    }

    public static MessageVolumeBoxes fromBytes(PacketBufferBC buffer) {
        MessageVolumeBoxes message = new MessageVolumeBoxes();

        int count = buffer.readInt();

        if (count < 0 || count > 4096) {
            throw new IllegalArgumentException(
                    "Invalid volume box count: " + count
            );
        }

        for (int i = 0; i < count; i++) {
            int length = buffer.readVarInt();

            if (length < 0 || length > buffer.readableBytes()) {
                throw new IllegalArgumentException(
                        "Invalid volume box packet length: " + length
                );
            }

            byte[] data = new byte[length];
            buffer.readBytes(data);

            message.buffers.add(data);
        }

        return message;
    }

    public static void register(IBuildCraftMod module) {
        MessageManager.registerMessageClass(
                module,
                MessageVolumeBoxes.class,
                MessageVolumeBoxes::toBytes,
                MessageVolumeBoxes::fromBytes,
                MessageVolumeBoxes::handle,
                NetworkDirection.PLAY_TO_CLIENT
        );
    }

    public void handle(
            java.util.function.Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> this::handleClient
                )
        );

        context.setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private void handleClient() {
        Level level = Minecraft.getInstance().level;

        if (level == null) {
            return;
        }

        List<VolumeBox> receivedBoxes = new ArrayList<>();

        for (byte[] data : buffers) {
            PacketBufferBC buffer =
                    new PacketBufferBC(Unpooled.wrappedBuffer(data));

            try {
                receivedBoxes.add(new VolumeBox(level, buffer));
            } catch (IOException exception) {
                throw new RuntimeException(
                        "Failed to deserialize volume box",
                        exception
                );
            } finally {
                buffer.release();
            }
        }

        ClientVolumeBoxes.INSTANCE.volumeBoxes.removeIf(
                existing -> !receivedBoxes.contains(existing)
        );

        for (int i = 0; i < receivedBoxes.size(); i++) {
            VolumeBox received = receivedBoxes.get(i);

            VolumeBox existing = ClientVolumeBoxes.INSTANCE.volumeBoxes
                    .stream()
                    .filter(box -> box.equals(received))
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                PacketBufferBC buffer =
                        new PacketBufferBC(
                                Unpooled.wrappedBuffer(buffers.get(i))
                        );

                try {
                    existing.fromBytes(buffer);
                } catch (IOException exception) {
                    throw new RuntimeException(
                            "Failed to update volume box",
                            exception
                    );
                } finally {
                    buffer.release();
                }
            } else {
                ClientVolumeBoxes.INSTANCE.volumeBoxes.add(received);

                for (Addon addon : received.addons.values()) {
                    if (addon != null) {
                        addon.onAdded();
                    }
                }
            }
        }
    }
}
