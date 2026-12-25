
package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;
import java.util.EnumMap;
import java.util.EnumSet;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.items.ItemStackHandler;

public class PipeBehaviourEmzuli extends PipeBehaviourWood {

    public enum SlotIndex {
        SQUARE(DyeColor.RED),
        CIRCLE(DyeColor.GREEN),
        TRIANGLE(DyeColor.BLUE),
        CROSS(DyeColor.YELLOW);

        public static final SlotIndex[] VALUES = values();

        public final DyeColor colour;

        SlotIndex(DyeColor colour) {
            this.colour = colour;
        }

        public SlotIndex next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public final EnumMap<SlotIndex, DyeColor> slotColours =
            new EnumMap<>(SlotIndex.class);

    public final ItemStackHandler invFilters = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            PipeBehaviourEmzuli.this.onFilterChanged(slot);
        }
    };

    private final EnumSet<SlotIndex> activeSlots =
            EnumSet.noneOf(SlotIndex.class);

    private final byte[] activatedTtl = new byte[SlotIndex.VALUES.length];

    private SlotIndex currentSlot;

    public PipeBehaviourEmzuli(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourEmzuli(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("Filters")) {
            invFilters.deserializeNBT(nbt.getCompound("Filters"));
        }

        for (SlotIndex index : SlotIndex.VALUES) {
            String key = "slotColors[" + index.ordinal() + "]";
            int colour = nbt.getInt(key);

            if (nbt.contains(key)) {
                slotColours.put(index, DyeColor.byId(colour));
            }

            activatedTtl[index.ordinal()] =
                    nbt.getByte("activatedTtl[" + index.ordinal() + "]");
        }

        for (int ordinal : nbt.getIntArray("activeSlots")) {
            if (ordinal >= 0 && ordinal < SlotIndex.VALUES.length) {
                activeSlots.add(SlotIndex.VALUES[ordinal]);
            }
        }

        int current = nbt.getInt("currentSlot");
        if (current >= 0 && current < SlotIndex.VALUES.length) {
            currentSlot = SlotIndex.VALUES[current];
        }

        if (currentSlot == null || !isSlotAvailable(currentSlot)) {
            currentSlot = getNextSlot();
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();

        nbt.put("Filters", invFilters.serializeNBT());

        int[] active = activeSlots.stream()
                .mapToInt(Enum::ordinal)
                .toArray();

        nbt.putIntArray("activeSlots", active);
        nbt.putInt("currentSlot",
                currentSlot == null ? -1 : currentSlot.ordinal());

        for (SlotIndex index : SlotIndex.VALUES) {
            DyeColor colour = slotColours.get(index);

            if (colour != null) {
                nbt.putInt(
                        "slotColors[" + index.ordinal() + "]",
                        colour.getId()
                );
            }

            nbt.putByte(
                    "activatedTtl[" + index.ordinal() + "]",
                    activatedTtl[index.ordinal()]
            );
        }

        return nbt;
    }

    @Override
    public void writePayload(FriendlyByteBuf buffer, LogicalSide side) {
        super.writePayload(buffer, side);

        if (side == LogicalSide.SERVER) {
            for (SlotIndex index : SlotIndex.VALUES) {
                DyeColor colour = slotColours.get(index);
                buffer.writeBoolean(colour != null);

                if (colour != null) {
                    buffer.writeEnum(colour);
                }

                buffer.writeByte(activatedTtl[index.ordinal()]);
            }

            buffer.writeByte(activeSlots.size());

            for (SlotIndex index : activeSlots) {
                buffer.writeEnum(index);
            }

            buffer.writeInt(
                    currentSlot == null ? -1 : currentSlot.ordinal()
            );
        }
    }

    @Override
    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        super.readPayload(buffer, side);

        if (side == LogicalSide.CLIENT) {
            for (SlotIndex index : SlotIndex.VALUES) {
                if (buffer.readBoolean()) {
                    slotColours.put(index, buffer.readEnum(DyeColor.class));
                } else {
                    slotColours.remove(index);
                }

                activatedTtl[index.ordinal()] = buffer.readByte();
            }

            activeSlots.clear();

            int activeCount = buffer.readUnsignedByte();

            for (int i = 0; i < activeCount; i++) {
                activeSlots.add(buffer.readEnum(SlotIndex.class));
            }

            int current = buffer.readInt();

            currentSlot = current >= 0 && current < SlotIndex.VALUES.length
                    ? SlotIndex.VALUES[current]
                    : null;
        }
    }

    @Override
    public void onTick() {
        super.onTick();

        if (pipe.getHolder().getPipeWorld().isClientSide()) {
            return;
        }

        boolean changed = false;

        for (SlotIndex index : SlotIndex.VALUES) {
            int ordinal = index.ordinal();
            byte ttl = activatedTtl[ordinal];

            if (ttl > 0) {
                ttl--;
                activatedTtl[ordinal] = ttl;
                changed = true;
            }

            if (ttl == 0 && activeSlots.remove(index)) {
                changed = true;

                if (currentSlot == index) {
                    currentSlot = getNextSlot();
                }
            }
        }

        if (changed) {
            pipe.getHolder().scheduleNetworkUpdate(
                    PipeMessageReceiver.BEHAVIOUR
            );
        }
    }

    public void activateSlot(SlotIndex index) {
        if (index == null || invFilters.getStackInSlot(index.ordinal()).isEmpty()) {
            return;
        }

        activeSlots.add(index);
        activatedTtl[index.ordinal()] = 2;

        if (currentSlot == null) {
            currentSlot = index;
        }

        pipe.getHolder().scheduleNetworkUpdate(
                PipeMessageReceiver.BEHAVIOUR
        );
    }

    public void setSlotColour(SlotIndex index, DyeColor colour) {
        if (index == null) {
            return;
        }

        if (colour == null) {
            slotColours.remove(index);
        } else {
            slotColours.put(index, colour);
        }

        pipe.getHolder().scheduleNetworkUpdate(
                PipeMessageReceiver.BEHAVIOUR
        );
    }

    private void onFilterChanged(int slot) {
        SlotIndex changed = SlotIndex.VALUES[slot];

        if (invFilters.getStackInSlot(slot).isEmpty()) {
            activeSlots.remove(changed);
            activatedTtl[slot] = 0;

            if (currentSlot == changed) {
                currentSlot = getNextSlot();
            }
        } else if (currentSlot == null) {
            currentSlot = changed;
        }

        pipe.getHolder().scheduleNetworkUpdate(
                PipeMessageReceiver.BEHAVIOUR
        );
    }

    private boolean isSlotAvailable(SlotIndex index) {
        return activeSlots.contains(index)
                && !invFilters.getStackInSlot(index.ordinal()).isEmpty();
    }

    private SlotIndex getNextSlot() {
        SlotIndex start = currentSlot == null
                ? SlotIndex.CROSS
                : currentSlot;

        SlotIndex next = start;

        for (int i = 0; i < SlotIndex.VALUES.length; i++) {
            next = next.next();

            if (isSlotAvailable(next)) {
                return next;
            }
        }

        return null;
    }

    public SlotIndex getCurrentSlot() {
        return currentSlot;
    }

    public EnumSet<SlotIndex> getActiveSlots() {
        return EnumSet.copyOf(activeSlots);
    }
}
