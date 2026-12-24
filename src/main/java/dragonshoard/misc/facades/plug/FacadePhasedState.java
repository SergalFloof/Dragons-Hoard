package dragonshoard.misc.facades.plug;

import dragonshoard.api.facades.IFacadePhasedState;
import dragonshoard.api.facades.IFacadeState;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.MessageUtil;
import dragonshoard.core.util.NBTUtilBC;
import io.netty.buffer.ByteBuf;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;

public class FacadePhasedState implements IFacadePhasedState {

    public final FacadeBlockStateInfo stateInfo;

    @Nullable
    public final DyeColor activeColour;

    public FacadePhasedState(
        FacadeBlockStateInfo stateInfo,
        @Nullable DyeColor activeColour
    ) {
        this.stateInfo = stateInfo;
        this.activeColour = activeColour;
    }

    public static FacadePhasedState readFromNbt(
    	    CompoundTag nbt,
    	    HolderLookup<Block> blockLookup
    	) {
    	    FacadeBlockStateInfo stateInfo = FacadeStateManager.defaultState;

    	    if (nbt.contains("state", CompoundTag.TAG_COMPOUND)) {
    	        try {
    	            BlockState blockState = NbtUtils.readBlockState(
    	                blockLookup,
    	                nbt.getCompound("state")
    	            );

    	            stateInfo = FacadeStateManager.validFacadeStates.get(blockState);

    	            if (stateInfo == null) {
    	                stateInfo = FacadeStateManager.defaultState;
    	            }
    	        } catch (Throwable t) {
    	            throw new RuntimeException(
    	                "Failed badly when reading a facade state!", t
    	            );
    	        }
    	    }

    	    DyeColor colour = NBTUtilBC.readEnum(
    	        nbt.get("activeColour"),
    	        DyeColor.class
    	    );

    	    return new FacadePhasedState(stateInfo, colour);
    	}

    public CompoundTag writeToNbt() {
        CompoundTag nbt = new CompoundTag();

        try {
            nbt.put("state", NbtUtils.writeBlockState(this.stateInfo.state));
        } catch (Throwable t) {
            throw new IllegalStateException(
                "Writing facade block state\n\tState = "
                    + this.stateInfo + "\n\tBlock = "
                    + this.stateInfo.state.getBlock(),
                t
            );
        }

        if (this.activeColour != null) {
            nbt.put(
                "activeColour",
                NBTUtilBC.writeEnum(this.activeColour)
            );
        }

        return nbt;
    }

    public static FacadePhasedState readFromBuffer(PacketBufferBC buf) {
        BlockState state = MessageUtil.readBlockState(buf);
        DyeColor colour = MessageUtil.readEnumOrNull(
            (ByteBuf) buf,
            DyeColor.class
        );

        FacadeBlockStateInfo info =
            FacadeStateManager.validFacadeStates.get(state);

        if (info == null) {
            info = FacadeStateManager.defaultState;
        }

        return new FacadePhasedState(info, colour);
    }

    public void writeToBuffer(PacketBufferBC buf) {
        try {
            MessageUtil.writeBlockState(buf, this.stateInfo.state);
        } catch (Throwable t) {
            throw new IllegalStateException(
                "Writing facade block state\n\tState = "
                    + this.stateInfo.state,
                t
            );
        }

        MessageUtil.writeEnumOrNull(
            (ByteBuf) buf,
            this.activeColour
        );
    }

    public FacadePhasedState withColour(DyeColor colour) {
        return new FacadePhasedState(this.stateInfo, colour);
    }

    public boolean isSideSolid(net.minecraft.core.Direction side) {
        return this.stateInfo.isSideSolid[side.ordinal()];
    }

    @Override
    public String toString() {
        return (this.activeColour == null ? "" : this.activeColour + " ")
            + getState();
    }

    @Override
    public IFacadeState getState() {
        return this.stateInfo;
    }

    @Override
    @Nullable
    public DyeColor getActiveColor() {
        return this.activeColour;
    }
}