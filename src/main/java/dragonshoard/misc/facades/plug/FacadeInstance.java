package dragonshoard.misc.facades.plug;

import dragonshoard.api.facades.FacadeType;
import dragonshoard.api.facades.IFacade;
import dragonshoard.api.facades.IFacadePhasedState;
import dragonshoard.core.network.PacketBufferBC;

import java.util.Arrays;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

public class FacadeInstance implements IFacade {

    public final FacadePhasedState[] phasedStates;
    public final FacadeType type;
    public final boolean isHollow;

    public FacadeInstance(
        FacadePhasedState[] phasedStates,
        boolean isHollow
    ) {
        if (phasedStates == null) {
            throw new NullPointerException("phasedStates");
        }

        if (phasedStates.length == 0) {
            throw new IllegalArgumentException(
                "phasedStates.length was 0"
            );
        }

        if (phasedStates.length > 17) {
            throw new IllegalArgumentException(
                "phasedStates.length was > 17"
            );
        }

        this.phasedStates = phasedStates;
        this.type = phasedStates.length == 1
            ? FacadeType.Basic
            : FacadeType.Phased;
        this.isHollow = isHollow;
    }

    public static FacadeInstance createSingle(
        FacadeBlockStateInfo info,
        boolean isHollow
    ) {
        return new FacadeInstance(
            new FacadePhasedState[] {
                new FacadePhasedState(info, null)
            },
            isHollow
        );
    }

    public static FacadeInstance readFromNbt(
    	    CompoundTag nbt,
    	    HolderLookup<Block> blockLookup
    	) {
    	    ListTag list = nbt.getList(
    	        "states",
    	        CompoundTag.TAG_COMPOUND
    	    );

    	    if (list.isEmpty()) {
    	        return createSingle(
    	            FacadeStateManager.defaultState,
    	            false
    	        );
    	    }

    	    FacadePhasedState[] states =
    	        new FacadePhasedState[list.size()];

    	    for (int i = 0; i < list.size(); i++) {
    	        states[i] = FacadePhasedState.readFromNbt(
    	            list.getCompound(i),
    	            blockLookup
    	        );
    	    }

    	    boolean hollow = nbt.getBoolean("isHollow");

    	    return new FacadeInstance(states, hollow);
    	}

    public CompoundTag writeToNbt() {
        CompoundTag nbt = new CompoundTag();
        ListTag list = new ListTag();

        for (FacadePhasedState state : this.phasedStates) {
            list.add(state.writeToNbt());
        }

        nbt.put("states", list);
        nbt.putBoolean("isHollow", this.isHollow);

        return nbt;
    }

    public static FacadeInstance readFromBuffer(PacketBufferBC buf) {
        boolean hollow = buf.readBoolean();
        int count = buf.readFixedBits(5);

        if (count < 1 || count > 17) {
            throw new IllegalArgumentException(
                "Invalid facade phased state count: " + count
            );
        }

        FacadePhasedState[] states =
            new FacadePhasedState[count];

        for (int i = 0; i < count; i++) {
            states[i] = FacadePhasedState.readFromBuffer(buf);
        }

        return new FacadeInstance(states, hollow);
    }

    public void writeToBuffer(PacketBufferBC buf) {
        buf.writeBoolean(this.isHollow);
        buf.writeFixedBits(this.phasedStates.length, 5);

        for (FacadePhasedState state : this.phasedStates) {
            state.writeToBuffer(buf);
        }
    }

    public boolean canAddColour(DyeColor colour) {
        for (FacadePhasedState state : this.phasedStates) {
            if (state.activeColour == colour) {
                return false;
            }
        }

        return true;
    }

    @Nullable
    public FacadeInstance withState(FacadePhasedState state) {
        if (canAddColour(state.activeColour)) {
            FacadePhasedState[] newStates =
                Arrays.copyOf(
                    this.phasedStates,
                    this.phasedStates.length + 1
                );

            newStates[newStates.length - 1] = state;

            return new FacadeInstance(newStates, this.isHollow);
        }

        return null;
    }

    public FacadePhasedState getCurrentStateForStack() {
        int count = this.phasedStates.length;

        if (count == 1) {
            return this.phasedStates[0];
        }

        int now = (int) (System.currentTimeMillis() % 100000L);

        return this.phasedStates[now / 500 % count];
    }

    public FacadeInstance withSwappedIsHollow() {
        return new FacadeInstance(
            this.phasedStates,
            !this.isHollow
        );
    }

    public boolean areAllStatesSolid(Direction side) {
        for (FacadePhasedState state : this.phasedStates) {
            if (!state.isSideSolid(side)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public FacadeType getType() {
        return this.type;
    }

    @Override
    public boolean isHollow() {
        return this.isHollow;
    }

    @Override
    public IFacadePhasedState[] getPhasedStates() {
        return this.phasedStates;
    }
}