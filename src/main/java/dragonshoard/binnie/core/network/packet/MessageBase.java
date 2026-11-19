package dragonshoard.binnie.core.network.packet;

import dragonshoard.binnie.core.util.Log;

import io.netty.buffer.ByteBuf;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

import javax.annotation.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class MessageBase {

    private int id;

    public MessageBase(final int id) {
        this.id = id;
    }

    public MessageBase(final MessageBinnie message) {
        final ByteBuf data = message.getData();

        try {
            this.readData(data);
        } catch (IOException e) {
            Log.error("Failed to read message data.", e);
        } finally {
            data.release();
        }
    }

    public MessageBinnie GetMessage() {
        return new MessageBinnie(this.id, this);
    }

    @Nullable
    protected CompoundTag readNBTTagCompound(final ByteBuf data) throws IOException {
        final short length = data.readShort();

        if (length < 0) {
            return null;
        }

        final byte[] compressed = new byte[length];
        data.readBytes(compressed);

        return NbtIo.readCompressed(new ByteArrayInputStream(compressed));
    }

    protected void writeNBTTagCompound(
            @Nullable final CompoundTag tag,
            final ByteBuf data
    ) throws IOException {
        if (tag == null) {
            data.writeShort(-1);
            return;
        }

        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        NbtIo.writeCompressed(tag, output);
        output.flush();

        final byte[] compressed = output.toByteArray();

        if (compressed.length > Short.MAX_VALUE) {
            throw new IOException("Compressed NBT data exceeds the maximum supported packet size.");
        }

        data.writeShort(compressed.length);
        data.writeBytes(compressed);
    }

    public void writeData(final ByteBuf data) throws IOException {
    }

    public void readData(final ByteBuf data) throws IOException {
    }
}