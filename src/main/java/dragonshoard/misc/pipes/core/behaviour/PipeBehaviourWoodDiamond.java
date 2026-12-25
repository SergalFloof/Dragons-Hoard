
package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.items.ItemStackHandler;

public class PipeBehaviourWoodDiamond extends PipeBehaviourWood {

    public enum FilterMode {
        WHITE_LIST,
        BLACK_LIST,
        ROUND_ROBIN;

        public static FilterMode get(int index) {
            if (index < 0 || index >= values().length) {
                return WHITE_LIST;
            }
            return values()[index];
        }
    }

    public final ItemStackHandler filters = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            PipeBehaviourWoodDiamond.this.onSlotChanged(slot);
        }
    };

    public FilterMode filterMode = FilterMode.WHITE_LIST;
    public int currentFilter = 0;
    public boolean filterValid = false;

    public PipeBehaviourWoodDiamond(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourWoodDiamond(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("filters")) {
            filters.deserializeNBT(nbt.getCompound("filters"));
        }

        filterMode = FilterMode.get(nbt.getByte("mode"));
        currentFilter = Math.floorMod(nbt.getByte("currentFilter"), filters.getSlots());
        updateFilterValid();
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.put("filters", filters.serializeNBT());
        nbt.putByte("mode", (byte) filterMode.ordinal());
        nbt.putByte("currentFilter", (byte) currentFilter);
        return nbt;
    }

    @Override
    public void writePayload(FriendlyByteBuf buffer, LogicalSide side) {
        super.writePayload(buffer, side);

        if (side == LogicalSide.SERVER) {
            buffer.writeByte(filterMode.ordinal());
            buffer.writeByte(currentFilter);
            buffer.writeBoolean(filterValid);
        }
    }

    @Override
    public void readPayload(FriendlyByteBuf buffer, LogicalSide side) throws IOException {
        super.readPayload(buffer, side);

        if (side == LogicalSide.CLIENT) {
            filterMode = FilterMode.get(buffer.readUnsignedByte());
            currentFilter = buffer.readUnsignedByte() % filters.getSlots();
            filterValid = buffer.readBoolean();
        }
    }

    @Override
    public boolean onPipeActivate(
            Player player,
            HitResult trace,
            float hitX,
            float hitY,
            float hitZ,
            EnumPipePart part
    ) {
        return super.onPipeActivate(player, trace, hitX, hitY, hitZ, part);
    }

    private void onSlotChanged(int slot) {
        if (!filters.getStackInSlot(slot).isEmpty()) {
            if (!filterValid) {
                currentFilter = slot;
                filterValid = true;
            }
        } else if (slot == currentFilter) {
            advanceFilter();
        }

        pipe.getHolder().scheduleNetworkUpdate(PipeMessageReceiver.BEHAVIOUR);
    }

    private void updateFilterValid() {
        filterValid = false;

        for (int i = 0; i < filters.getSlots(); i++) {
            if (!filters.getStackInSlot(i).isEmpty()) {
                filterValid = true;
                break;
            }
        }
    }

    private void advanceFilter() {
        int lastFilter = currentFilter;
        filterValid = false;

        for (int i = 0; i < filters.getSlots(); i++) {
            currentFilter = (currentFilter + 1) % filters.getSlots();

            if (!filters.getStackInSlot(currentFilter).isEmpty()) {
                filterValid = true;
                break;
            }
        }

        if (lastFilter != currentFilter) {
            pipe.getHolder().scheduleNetworkUpdate(PipeMessageReceiver.BEHAVIOUR);
        }
    }
}
