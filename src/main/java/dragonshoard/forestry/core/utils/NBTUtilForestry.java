
package dragonshoard.forestry.core.utils;

import com.google.common.collect.ForwardingList;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;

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
import net.minecraftforge.energy.EnergyStorage;
import dragonshoard.core.util.Log;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;

import io.netty.buffer.Unpooled;

/**
 * Utilities for working with NBT data.
 */
public final class NBTUtilForestry {

    private NBTUtilForestry() {
    }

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
            EnumNBTType type
    ) {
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

    /**
     * Reads a list of compound tags and passes each entry to the consumer.
     */
    public static void readFromList(
            CompoundTag compound,
            String listKey,
            Consumer<CompoundTag> consumer
    ) {
        if (!compound.contains(listKey, Tag.TAG_LIST)) {
            return;
        }

        ListTag tagList = compound.getList(listKey, Tag.TAG_COMPOUND);

        for (int i = 0; i < tagList.size(); i++) {
            consumer.accept(tagList.getCompound(i));
        }
    }

    /**
     * Writes map entries into a list of compound tags.
     */
    public static <K, V> void writeToList(
            CompoundTag compound,
            String listKey,
            Map<K, V> content,
            BiFunction<K, V, CompoundTag> writer
    ) {
        ListTag tagList = new ListTag();

        for (Map.Entry<K, V> entry : content.entrySet()) {
            tagList.add(writer.apply(entry.getKey(), entry.getValue()));
        }

        compound.put(listKey, tagList);
    }

    /**
     * Reads an EnergyStorage instance from a compound tag.
     */
    public static void readEnergyStorage(
            EnergyStorage storage,
            String key,
            CompoundTag nbt
    ) {
        if (nbt.contains(key, Tag.TAG_COMPOUND)) {
            storage.deserializeNBT(nbt.getCompound(key));
        }
    }

    /**
     * Writes an EnergyStorage instance into a compound tag.
     */
    public static void writeEnergyStorage(
            EnergyStorage storage,
            String key,
            CompoundTag nbt
    ) {
        nbt.put(key, storage.serializeNBT());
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
