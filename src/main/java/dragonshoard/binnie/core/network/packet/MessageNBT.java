package dragonshoard.binnie.core.network.packet;

import io.netty.buffer.ByteBuf;

import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

import java.io.IOException;

public class MessageNBT extends MessageBase {

    @Nullable
    private CompoundTag nbt;

    public MessageNBT(final int id) {
        super(id);
    }

    public MessageNBT(final int id, final CompoundTag nbt) {
        this(id);
        this.setTagCompound(nbt);
    }

    public MessageNBT(final MessageBinnie message) {
        super(message);
    }

    @Nullable
    public CompoundTag getTagCompound() {
        return this.nbt;
    }

    void setTagCompound(@Nullable final CompoundTag nbt) {
        this.nbt = nbt;
    }

    @Override
    public void writeData(final ByteBuf data) throws IOException {
        this.writeNBTTagCompound(this.nbt, data);
    }

    @Override
    public void readData(final ByteBuf data) throws IOException {
        this.nbt = this.readNBTTagCompound(data);
    }
}