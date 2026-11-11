package dragonshoard.forestry.core.utils;

import com.google.common.collect.ForwardingList;

import java.io.IOException;
import java.util.List;

import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;

import io.netty.buffer.Unpooled;

/**
 * Utilities for working with NBT data.
 */
public abstract class NBTUtilForestry {

    public enum EnumNBTType {
        END(EndTag.class),
        BYTE(ByteTag.class),
        SHORT(ShortTag.class),
        INT(IntTag.class),
        LONG(LongTag.class),
        FLOAT(FloatTag.class),
        DOUBLE(DoubleTag.class),
        BYTE_ARRAY(ByteArrayTag.class),
        STRING(StringTag.class),
        LIST(ListTag.class),
        COMPOUND(CompoundTag.class),
        INT_ARRAY(IntArrayTag.class),
        LONG_ARRAY(LongArrayTag.class);

        public static final EnumNBTType[] VALUES = values();

        public final Class<? extends Tag> classObject;

        EnumNBTType(Class<? extends Tag> classObject) {
            this.classObject = classObject;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends Tag> NBTList<T> getNBTList(
            CompoundTag nbt,
            String tag,
            EnumNBTType type) {
        ListTag list = nbt.getList(tag, getTagId(type));
        return new NBTList<>((List<T>) (List<?>) list);
    }

    private static int getTagId(EnumNBTType type) {
        return switch (type) {
            case END -> Tag.TAG_END;
            case BYTE -> Tag.TAG_BYTE;
            case SHORT -> Tag.TAG_SHORT;
            case INT -> Tag.TAG_INT;
            case LONG -> Tag.TAG_LONG;
            case FLOAT -> Tag.TAG_FLOAT;
            case DOUBLE -> Tag.TAG_DOUBLE;
            case BYTE_ARRAY -> Tag.TAG_BYTE_ARRAY;
            case STRING -> Tag.TAG_STRING;
            case LIST -> Tag.TAG_LIST;
            case COMPOUND -> Tag.TAG_COMPOUND;
            case INT_ARRAY -> Tag.TAG_INT_ARRAY;
            case LONG_ARRAY -> Tag.TAG_LONG_ARRAY;
        };
    }

    public static long[] getLongArray(Tag nbt) {
        if (nbt instanceof LongArrayTag longArray) {
            return longArray.getAsLongArray().clone();
        }

        return new long[0];
    }

    public static class NBTList<T extends Tag> extends ForwardingList<T> {

        private final List<T> backingList;

        public NBTList(List<T> backingList) {
            this.backingList = backingList;
        }

        @Override
        protected List<T> delegate() {
            return backingList;
        }
    }

    public static CompoundTag writeStreamableToNbt(
            IStreamable streamable,
            CompoundTag nbt) {
        PacketBufferForestry data =
                new PacketBufferForestry(Unpooled.buffer());

        streamable.writeData(data);

        byte[] bytes = new byte[data.readableBytes()];
        data.getBytes(data.readerIndex(), bytes);
        nbt.putByteArray("dataBytes", bytes);

        data.release();
        return nbt;
    }

    @OnlyIn(Dist.CLIENT)
    public static void readStreamableFromNbt(
            IStreamable streamable,
            CompoundTag nbt) {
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