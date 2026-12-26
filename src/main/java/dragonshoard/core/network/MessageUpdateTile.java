package dragonshoard.core.network;

import java.io.IOException;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import dragonshoard.DragonsHoard;
import dragonshoard.api.IBuildCraftMod;
import dragonshoard.api.core.BCLog;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class MessageUpdateTile {

    private static final int MAX_PAYLOAD_SIZE = 16 * 1024 * 1024;

    private final BlockPos pos;
    private final PacketBufferBC payload;

    public MessageUpdateTile(BlockPos pos, PacketBufferBC payload) {
        this.pos = pos;
        this.payload = payload;

        if (getPayloadSize() > MAX_PAYLOAD_SIZE) {
            throw new IllegalStateException(
                    "Can't write out " + getPayloadSize() + " bytes!"
            );
        }
    }

    public int getPayloadSize() {
        return payload == null ? 0 : payload.readableBytes();
    }

    public void encode(PacketBufferBC buffer) {
        buffer.writeBlockPos(pos);

        int length = getPayloadSize();

        if (length > MAX_PAYLOAD_SIZE) {
            throw new IllegalStateException(
                    "Can't write out " + length + " bytes!"
            );
        }

        buffer.writeMedium(length);
        buffer.writeBytes(
                payload,
                payload.readerIndex(),
                length
        );
    }

    public static MessageUpdateTile decode(PacketBufferBC buffer) {
        BlockPos pos = buffer.readBlockPos();
        int length = buffer.readUnsignedMedium();

        if (length > MAX_PAYLOAD_SIZE || length > buffer.readableBytes()) {
            throw new IllegalArgumentException(
                    "Invalid tile payload size: " + length
            );
        }

        PacketBufferBC payload = new PacketBufferBC(
                buffer.readBytes(length)
        );

        return new MessageUpdateTile(pos, payload);
    }

    public static void handle(
            MessageUpdateTile message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            try {
                Level level;
                String recipient;

                if (context.getDirection().getReceptionSide() == LogicalSide.SERVER) {
                    @Nullable ServerPlayer player = context.getSender();
                    if (player == null) {
                        return;
                    }
                    level = player.level();
                    recipient = player.getGameProfile().getName();
                } else {
                    level = Minecraft.getInstance().level;
                    recipient = "client";
                }

                if (level == null) {
                    return;
                }

                BlockEntity tile = level.getBlockEntity(message.pos);

                if (tile instanceof IPayloadReceiver receiver) {
                    receiver.receivePayload(context, message.payload);
                } else {
                    BCLog.logger.warn(
                            "Dropped tile update for "
                                    + recipient
                                    + " at "
                                    + message.pos
                                    + " (found "
                                    + tile
                                    + ")"
                    );
                }
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            } finally {
                message.payload.release();
            }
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
                MessageUpdateTile.class,
                MessageUpdateTile::encode,
                MessageUpdateTile::decode,
                MessageUpdateTile::handle,
                null
        );
    }
}