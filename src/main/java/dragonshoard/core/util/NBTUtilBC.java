
package dragonshoard.core.util;

import dragonshoard.api.core.BCLog;

import java.util.BitSet;
import java.util.EnumSet;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class NBTUtilBC {

    public static final CompoundTag NBT_NULL = new CompoundTag();

    private static final String NULL_ENUM_STRING = "_NULL";

    private NBTUtilBC() {
    }

    public static <N extends Tag> Optional<N> toOptional(N value) {
        return value == NBT_NULL ? Optional.empty() : Optional.ofNullable(value);
    }

    public static Tag merge(Tag destination, Tag source) {
        if (source == null) {
            return null;
        }

        if (destination == null) {
            return source;
        }

        if (destination instanceof CompoundTag dest && source instanceof CompoundTag src) {
            CompoundTag result = new CompoundTag();

            for (String key : dest.getAllKeys()) {
                if (!src.contains(key)) {
                    result.put(key, dest.get(key).copy());
                }
            }

            for (String key : src.getAllKeys()) {
                Tag sourceValue = src.get(key);

                if (sourceValue == NBT_NULL) {
                    continue;
                }

                if (dest.contains(key)) {
                    result.put(key, merge(dest.get(key), sourceValue));
                } else {
                    result.put(key, sourceValue.copy());
                }
            }

            return result;
        }

        return source;
    }

    public static CompoundTag getItemData(@Nonnull ItemStack stack) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }

        return stack.getOrCreateTag();
    }

    public static IntArrayTag writeBlockPos(BlockPos pos) {
        if (pos == null) {
            throw new NullPointerException("Cannot return a null NBT tag: pos was null!");
        }

        return new IntArrayTag(new int[] {
                pos.getX(), pos.getY(), pos.getZ()
        });
    }

    public static CompoundTag writeBlockPosAsCompound(BlockPos pos) {
        if (pos == null) {
            throw new NullPointerException("Cannot return a null NBT tag: pos was null!");
        }

        CompoundTag nbt = new CompoundTag();
        nbt.putInt("x", pos.getX());
        nbt.putInt("y", pos.getY());
        nbt.putInt("z", pos.getZ());
        return nbt;
    }

    @Nullable
    public static BlockPos readBlockPos(Tag base) {
        if (base == null) {
            return null;
        }

        if (base instanceof IntArrayTag arrayTag) {
            int[] array = arrayTag.getAsIntArray();

            if (array.length == 3) {
                return new BlockPos(array[0], array[1], array[2]);
            }

            return null;
        }

        if (base instanceof CompoundTag nbt) {
            if (nbt.contains("i") && nbt.contains("j") && nbt.contains("k")) {
                return new BlockPos(
                        nbt.getInt("i"),
                        nbt.getInt("j"),
                        nbt.getInt("k")
                );
            }

            if (nbt.contains("x") && nbt.contains("y") && nbt.contains("z")) {
                return new BlockPos(
                        nbt.getInt("x"),
                        nbt.getInt("y"),
                        nbt.getInt("z")
                );
            }

            if (nbt.contains("pos")) {
                return readBlockPos(nbt.get("pos"));
            }

            BCLog.logger.warn(
                    "Attempted to read a block position from a compound tag without the correct sub-tags! ("
                            + base + ")",
                    new Throwable()
            );

            return null;
        }

        BCLog.logger.warn(
                "Attempted to read a block position from an invalid tag! (" + base + ")",
                new Throwable()
        );

        return null;
    }

    public static ListTag writeVec3d(Vec3 vec) {
        ListTag list = new ListTag();
        list.add(DoubleTag.valueOf(vec.x));
        list.add(DoubleTag.valueOf(vec.y));
        list.add(DoubleTag.valueOf(vec.z));
        return list;
    }

    @Nullable
    public static Vec3 readVec3d(Tag tag) {
        if (tag instanceof ListTag list) {
            return readVec3d(list);
        }

        return null;
    }

    public static Vec3 readVec3d(ListTag list) {
        return new Vec3(
                list.getDouble(0),
                list.getDouble(1),
                list.getDouble(2)
        );
    }

    public static <E extends Enum<E>> Tag writeEnum(E value) {
        return StringTag.valueOf(value == null ? NULL_ENUM_STRING : value.name());
    }

    @Nullable
    public static <E extends Enum<E>> E readEnum(Tag tag, Class<E> clazz) {
        if (tag instanceof StringTag stringTag) {
            String value = stringTag.getAsString();

            if (NULL_ENUM_STRING.equals(value)) {
                return null;
            }

            try {
                return Enum.valueOf(clazz, value);
            } catch (Throwable t) {
                BCLog.logger.warn(
                        "Tried and failed to read the value (" + value + ") from "
                                + clazz.getSimpleName(),
                        t
                );
                return null;
            }
        }

        if (tag instanceof ByteTag byteTag) {
            byte value = byteTag.getAsByte();
            E[] constants = clazz.getEnumConstants();

            if (value < 0 || value >= constants.length) {
                return null;
            }

            return constants[value];
        }

        if (tag != null) {
            BCLog.logger.warn(
                    new IllegalArgumentException(
                            "Tried to read an enum value when it was not a string!"
                    )
            );
        }

        return null;
    }

    public static Tag writeDoubleArray(double[] data) {
        ListTag list = new ListTag();

        for (double value : data) {
            list.add(DoubleTag.valueOf(value));
        }

        return list;
    }

    public static double[] readDoubleArray(Tag tag, int intendedLength) {
        double[] result = new double[intendedLength];

        if (tag instanceof ListTag list) {
            for (int i = 0; i < list.size() && i < intendedLength; i++) {
                result[i] = list.getDouble(i);
            }
        }

        return result;
    }

    public static <E extends Enum<E>> Tag writeEnumSet(EnumSet<E> set, Class<E> clazz) {
        E[] constants = clazz.getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException("Not an enum type " + clazz);
        }

        BitSet bitSet = new BitSet();

        for (E value : constants) {
            if (set.contains(value)) {
                bitSet.set(value.ordinal());
            }
        }

        byte[] bytes = bitSet.toByteArray();

        if (bytes.length == 1) {
            return ByteTag.valueOf(bytes[0]);
        }

        return new ByteArrayTag(bytes);
    }

    public static <E extends Enum<E>> EnumSet<E> readEnumSet(Tag tag, Class<E> clazz) {
        E[] constants = clazz.getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException("Not an enum type " + clazz);
        }

        byte[] bytes;

        if (tag instanceof ByteTag byteTag) {
            bytes = new byte[] { byteTag.getAsByte() };
        } else if (tag instanceof ByteArrayTag byteArrayTag) {
            bytes = byteArrayTag.getAsByteArray();
        } else {
            bytes = new byte[0];
            BCLog.logger.warn("[lib.nbt] Tried to read an enum set from " + tag);
        }

        BitSet bitSet = BitSet.valueOf(bytes);
        EnumSet<E> result = EnumSet.noneOf(clazz);

        for (E value : constants) {
            if (bitSet.get(value.ordinal())) {
                result.add(value);
            }
        }

        return result;
    }

    public static ListTag writeCompoundList(Stream<CompoundTag> stream) {
        ListTag list = new ListTag();
        stream.forEach(tag -> list.add(tag));
        return list;
    }

    public static Stream<CompoundTag> readCompoundList(Tag tag) {
        if (tag == null) {
            return Stream.empty();
        }

        if (!(tag instanceof ListTag list)) {
            throw new IllegalArgumentException("Expected an NBT list, got " + tag);
        }

        return IntStream.range(0, list.size()).mapToObj(list::getCompound);
    }

    public static ListTag writeStringList(Stream<String> stream) {
        ListTag list = new ListTag();
        stream.map(StringTag::valueOf).forEach(list::add);
        return list;
    }

    public static Stream<String> readStringList(Tag tag) {
        if (tag == null) {
            return Stream.empty();
        }

        if (!(tag instanceof ListTag list)) {
            throw new IllegalArgumentException("Expected an NBT list, got " + tag);
        }

        return IntStream.range(0, list.size()).mapToObj(list::getString);
    }
}
