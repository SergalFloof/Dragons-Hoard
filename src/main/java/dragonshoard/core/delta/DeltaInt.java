
package dragonshoard.core.delta;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

public class DeltaInt {

    public final String name;
    public final DeltaManager.EnumNetworkVisibility visibility;

    private int staticStartValue = 0;
    private int staticEndValue = 0;

    private double dynamicValueLast = 0.0D;
    private double dynamicValueThis;

    public final List<DeltaIntEntry> changingEntries = new ArrayList<>();

    private final DeltaManager manager;
    private long tick = 0L;

    public DeltaInt(String name, DeltaManager.EnumNetworkVisibility visibility, DeltaManager manager) {
        this.name = name;
        this.visibility = visibility;
        this.manager = manager;
    }

    public void tick() {
        Iterator<DeltaIntEntry> iter = changingEntries.iterator();

        while (iter.hasNext()) {
            DeltaIntEntry delta = iter.next();

            if (tick >= delta.endTick) {
                iter.remove();
                staticEndValue += delta.delta;
            } else if (tick >= delta.startTick && !delta.hasStarted) {
                staticStartValue += delta.delta;
                delta.hasStarted = true;
            }
        }

        double dynamic = staticEndValue;

        for (DeltaIntEntry entry : changingEntries) {
            if (tick < entry.startTick) {
                continue;
            }

            long duration = entry.endTick - entry.startTick;
            long elapsed = tick - entry.startTick;
            double interp = (double) elapsed / duration;

            dynamic += entry.delta * interp;
        }

        dynamicValueLast = dynamicValueThis;
        dynamicValueThis = dynamic;
        tick++;
    }

    public double getDynamic(float partialTicks) {
        if (partialTicks <= 0.0F) {
            return dynamicValueLast;
        }

        if (partialTicks >= 1.0F) {
            return dynamicValueThis;
        }

        double a = dynamicValueLast * (1.0F - partialTicks);
        double b = dynamicValueThis * partialTicks;

        return a + b;
    }

    public int getStatic(boolean start) {
        return start ? staticStartValue : staticEndValue;
    }

    void receiveData(DeltaManager.EnumDeltaMessage type, FriendlyByteBuf buffer) {
        if (type == DeltaManager.EnumDeltaMessage.ADD_SINGLE) {
            long start = buffer.readLong();
            long end = buffer.readLong();
            int delta = buffer.readInt();

            changingEntries.add(new DeltaIntEntry(start + tick, end + tick, delta));
        } else if (type == DeltaManager.EnumDeltaMessage.SET_VALUE) {
            changingEntries.clear();

            int value = buffer.readInt();
            staticStartValue = value;
            staticEndValue = value;
            dynamicValueLast = value;
            dynamicValueThis = value;
        } else if (type == DeltaManager.EnumDeltaMessage.CURRENT_STATE) {
            staticStartValue = buffer.readInt();
            staticEndValue = buffer.readInt();

            changingEntries.clear();

            int count = buffer.readUnsignedShort();

            for (int i = 0; i < count; i++) {
                long start = buffer.readLong() + tick;
                long end = buffer.readLong() + tick;
                int delta = buffer.readInt();

                DeltaIntEntry entry = new DeltaIntEntry(start, end, delta);
                entry.hasStarted = buffer.readBoolean();
                changingEntries.add(entry);
            }
        }
    }

    void writeState(FriendlyByteBuf buffer) {
        buffer.writeInt(staticStartValue);
        buffer.writeInt(staticEndValue);
        buffer.writeShort(changingEntries.size());

        for (DeltaIntEntry delta : changingEntries) {
            buffer.writeLong(delta.startTick - tick);
            buffer.writeLong(delta.endTick - tick);
            buffer.writeInt(delta.delta);
            buffer.writeBoolean(delta.hasStarted);
        }
    }

    public void addDelta(long start, long end, int delta) {
        DeltaIntEntry entry = new DeltaIntEntry(start + tick, end + tick, delta);
        changingEntries.add(entry);

        manager.sendDeltaMessage(DeltaManager.EnumDeltaMessage.ADD_SINGLE, this, buffer -> {
            buffer.writeLong(entry.startTick - tick);
            buffer.writeLong(entry.endTick - tick);
            buffer.writeInt(entry.delta);
        });
    }

    public void setValue(int value) {
        changingEntries.clear();

        staticStartValue = value;
        staticEndValue = value;
        dynamicValueLast = value;
        dynamicValueThis = value;

        manager.sendDeltaMessage(
                DeltaManager.EnumDeltaMessage.SET_VALUE,
                this,
                buffer -> buffer.writeInt(value)
        );
    }

    public void readFromNBT(CompoundTag nbt) {
        tick = nbt.getLong("tick");
        staticStartValue = nbt.getInt("static-start");
        staticEndValue = nbt.getInt("static-end");

        changingEntries.clear();

        ListTag list = nbt.getList("changing", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryNbt = list.getCompound(i);

            long start = entryNbt.getLong("start");
            long end = entryNbt.getLong("end");
            int delta = entryNbt.getInt("delta");

            DeltaIntEntry entry = new DeltaIntEntry(start, end, delta);
            entry.hasStarted = entryNbt.getBoolean("started");

            changingEntries.add(entry);
        }
    }

    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();

        nbt.putLong("tick", tick);
        nbt.putInt("static-start", staticStartValue);
        nbt.putInt("static-end", staticEndValue);

        ListTag list = new ListTag();

        for (DeltaIntEntry entry : changingEntries) {
            CompoundTag entryNbt = new CompoundTag();

            entryNbt.putLong("start", entry.startTick);
            entryNbt.putLong("end", entry.endTick);
            entryNbt.putInt("delta", entry.delta);
            entryNbt.putBoolean("started", entry.hasStarted);

            list.add(entryNbt);
        }

        nbt.put("changing", list);
        return nbt;
    }

    private static class DeltaIntEntry {
        private boolean hasStarted = false;

        private final long startTick;
        private final long endTick;
        private final int delta;

        public DeltaIntEntry(long startTick, long endTick, int delta) {
            this.startTick = startTick;
            this.endTick = endTick;
            this.delta = delta;
        }
    }
}
