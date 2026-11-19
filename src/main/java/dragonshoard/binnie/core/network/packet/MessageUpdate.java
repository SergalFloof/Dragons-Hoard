package dragonshoard.binnie.core.network.packet;

import dragonshoard.binnie.core.network.INetworkedEntity;

import io.netty.buffer.ByteBuf;

import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MessageUpdate extends MessageCoordinates {

    @Nullable
    private PacketPayload payload;

    public MessageUpdate(final MessageBinnie message) {
        super(message);
    }

    public MessageUpdate(final int id, final INetworkedEntity tile) {
        super(id, getBlockEntity(tile).getBlockPos());

        tile.writeToPacket(this.payload = new PacketPayload());
    }

    private static BlockEntity getBlockEntity(final INetworkedEntity tile) {
        if (tile instanceof BlockEntity blockEntity) {
            return blockEntity;
        }

        throw new IllegalArgumentException(
                "INetworkedEntity must also be a BlockEntity"
        );
    }

    @Override
    public void writeData(final ByteBuf data) throws IOException {
        super.writeData(data);

        if (this.payload == null) {
            data.writeInt(0);
            data.writeInt(0);
            data.writeInt(0);
            return;
        }

        data.writeInt(this.payload.getIntPayload().size());
        data.writeInt(this.payload.getFloatPayload().size());
        data.writeInt(this.payload.getStringPayload().size());

        for (final int intData : this.payload.getIntPayload()) {
            data.writeInt(intData);
        }

        for (final float floatData : this.payload.getFloatPayload()) {
            data.writeFloat(floatData);
        }

        for (final String stringData : this.payload.getStringPayload()) {
            final byte[] bytes = stringData.getBytes(StandardCharsets.UTF_8);

            data.writeShort(bytes.length);
            data.writeBytes(bytes);
        }
    }

    @Override
    public void readData(final ByteBuf data) throws IOException {
        super.readData(data);

        this.payload = new PacketPayload();

        final int intLength = data.readInt();
        final int floatLength = data.readInt();
        final int stringLength = data.readInt();

        this.payload.getIntPayload().clear();
        this.payload.getFloatPayload().clear();
        this.payload.getStringPayload().clear();

        for (int i = 0; i < intLength; ++i) {
            this.payload.addInteger(data.readInt());
        }

        for (int i = 0; i < floatLength; ++i) {
            this.payload.addFloat(data.readFloat());
        }

        for (int i = 0; i < stringLength; ++i) {
            final int length = data.readUnsignedShort();
            final byte[] bytes = new byte[length];

            data.readBytes(bytes);

            this.payload.addString(new String(bytes, StandardCharsets.UTF_8));
        }
    }

    @Nullable
    public PacketPayload getPayload() {
        return this.payload;
    }
}