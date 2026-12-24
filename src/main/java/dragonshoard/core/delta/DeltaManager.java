
package dragonshoard.core.delta;



import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import dragonshoard.core.network.IPayloadWriter;
import dragonshoard.core.network.PacketBufferBC;
import net.minecraft.nbt.CompoundTag;

public class DeltaManager {

    private final IDeltaMessageSender sender;

    public enum EnumDeltaMessage {
        ADD_SINGLE,
        SET_VALUE,
        CURRENT_STATE
    }

    public enum EnumNetworkVisibility {
        NONE,
        GUI_ONLY,
        RENDER
    }

    private final Map<EnumNetworkVisibility, List<DeltaInt>> deltas =
            new EnumMap<>(EnumNetworkVisibility.class);

    public DeltaManager(IDeltaMessageSender sender) {
        this.sender = sender;

        deltas.put(EnumNetworkVisibility.NONE, new ArrayList<>());
        deltas.put(EnumNetworkVisibility.GUI_ONLY, new ArrayList<>());
        deltas.put(EnumNetworkVisibility.RENDER, new ArrayList<>());
    }

    public DeltaInt addDelta(String name, EnumNetworkVisibility visibility) {
        DeltaInt delta = new DeltaInt(name, visibility, this);
        deltas.get(visibility).add(delta);
        return delta;
    }

    public void tick() {
        for (List<DeltaInt> innerList : deltas.values()) {
            for (DeltaInt delta : innerList) {
                delta.tick();
            }
        }
    }

    public void receiveDeltaData(
            boolean gui,
            EnumDeltaMessage type,
            PacketBufferBC buffer
    ) {
        EnumNetworkVisibility visibility = gui
                ? EnumNetworkVisibility.GUI_ONLY
                : EnumNetworkVisibility.RENDER;

        if (type == EnumDeltaMessage.CURRENT_STATE) {
            for (DeltaInt delta : deltas.get(visibility)) {
                delta.receiveData(EnumDeltaMessage.CURRENT_STATE, buffer);
            }
        } else {
            int index = buffer.readUnsignedByte();
            DeltaInt delta = deltas.get(visibility).get(index);
            delta.receiveData(type, buffer);
        }
    }

    void sendDeltaMessage(
            EnumDeltaMessage type,
            DeltaInt from,
            IPayloadWriter writer
    ) {
        EnumNetworkVisibility visibility = from.visibility;

        if (visibility == EnumNetworkVisibility.NONE) {
            return;
        }

        boolean gui = visibility == EnumNetworkVisibility.GUI_ONLY;

        int index = deltas.get(visibility).indexOf(from);

        if (index == -1) {
            throw new IllegalArgumentException("Unknown delta!");
        }

        sender.sendDeltaMessage(gui, type, buffer -> {
            buffer.writeByte(index);
            writer.write(buffer);
        });
    }

    public void writeDeltaState(boolean gui, PacketBufferBC buffer) {
        EnumNetworkVisibility visibility = gui
                ? EnumNetworkVisibility.GUI_ONLY
                : EnumNetworkVisibility.RENDER;

        for (DeltaInt delta : deltas.get(visibility)) {
            delta.writeState(buffer);
        }
    }

    public void readFromNBT(CompoundTag nbt) {
        for (List<DeltaInt> innerList : deltas.values()) {
            for (DeltaInt delta : innerList) {
                delta.readFromNBT(nbt.getCompound(delta.name));
            }
        }
    }

    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();

        for (List<DeltaInt> innerList : deltas.values()) {
            for (DeltaInt delta : innerList) {
                nbt.put(delta.name, delta.writeToNBT());
            }
        }

        return nbt;
    }

    public interface IDeltaMessageSender {
        void sendDeltaMessage(
                boolean gui,
                EnumDeltaMessage type,
                IPayloadWriter writer
        );
    }
}
