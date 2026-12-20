
package dragonshoard.arboretum.core.utils;

import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.core.util.Log;
import io.netty.buffer.Unpooled;

/**
 * Utilities for working with NBT data.
 */
public final class NBTUtilForestry {

    private NBTUtilForestry() {
    }

    public static CompoundTag writeStreamableToNbt(
            IStreamable streamable,
            CompoundTag nbt
    ) {
        PacketBufferForestry data =
                new PacketBufferForestry(Unpooled.buffer());

        try {
            streamable.writeData(data);

            byte[] bytes = new byte[data.readableBytes()];
            data.getBytes(data.readerIndex(), bytes);
            nbt.putByteArray("dataBytes", bytes);
        } finally {
            data.release();
        }

        return nbt;
    }

    @OnlyIn(Dist.CLIENT)
    public static void readStreamableFromNbt(
            IStreamable streamable,
            CompoundTag nbt
    ) {
        if (!nbt.contains("dataBytes", Tag.TAG_BYTE_ARRAY)) {
            return;
        }

        byte[] bytes = nbt.getByteArray("dataBytes");
        PacketBufferForestry data =
                new PacketBufferForestry(Unpooled.wrappedBuffer(bytes));

        try {
            streamable.readData(data);
        } catch (IOException e) {
            Log.error("Failed to read streamable data", e);
        } finally {
            data.release();
        }
    }
}
