package dragonshoard.binnie.core.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.energy.EnergyStorage;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public final class NBTUtil {

    private NBTUtil() {
    }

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

    public static <K, V> void writeToList(
            CompoundTag compound,
            String listKey,
            Map<K, V> content,
            BiFunction<K, V, CompoundTag> consumer
    ) {
        ListTag tagList = new ListTag();

        for (Map.Entry<K, V> entry : content.entrySet()) {
            tagList.add(consumer.apply(entry.getKey(), entry.getValue()));
        }

        compound.put(listKey, tagList);
    }

    public static void readFromNBT(
            EnergyStorage storage,
            String key,
            CompoundTag nbt
    ) {
        if (nbt.contains(key)) {
            storage.deserializeNBT(nbt.get(key));
        }
    }

    public static void writeToNBT(
            EnergyStorage storage,
            String key,
            CompoundTag nbt
    ) {
        nbt.put(key, storage.serializeNBT());
    }
}