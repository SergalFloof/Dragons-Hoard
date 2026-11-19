package dragonshoard.binnie.core.network.packet;

import dragonshoard.binnie.core.util.Log;

import io.netty.buffer.ByteBuf;

import java.io.IOException;

public final class MessageBinnie {

    private int id;
    private ByteBuf data;
    private MessageBase message;

    public MessageBinnie() {
    }

    public MessageBinnie(final int id, final MessageBase base) {
        this.id = id;
        this.message = base;
    }

    public void toBytes(final ByteBuf buf) {
        buf.writeByte(this.id);

        try {
            if (this.message != null) {
                this.message.writeData(buf);
            }
        } catch (IOException e) {
            Log.error("Failed to write message data.", e);
        }
    }

    public void fromBytes(final ByteBuf buf) {
        this.id = buf.readUnsignedByte();
        this.data = buf.retainedSlice();
    }

    public int getId() {
        return this.id;
    }

    public ByteBuf getData() {
        return this.data;
    }
}