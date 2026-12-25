package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.core.tile.item.ItemHandlerSimple;
import dragonshoard.core.tile.item.StackInsertionFunction;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public abstract class PipeBehaviourDiamond extends PipeBehaviour {

    public static final int FILTERS_PER_SIDE = 9;

    public final ItemHandlerSimple filters = new ItemHandlerSimple(
            FILTERS_PER_SIDE * 6,
            (slot, stack) -> true,
            StackInsertionFunction.getDefaultInserter(),
            (handler, slot, before, after) -> {
                if (!pipe.getHolder().getPipeWorld().isClientSide) {
                    pipe.getHolder().scheduleNetworkUpdate(
                            PipeMessageReceiver.BEHAVIOUR
                    );
                    pipe.markForUpdate();
                }
            }
    );

    public PipeBehaviourDiamond(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourDiamond(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("filters")) {
            filters.deserializeNBT(nbt.getCompound("filters"));
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.put("filters", filters.serializeNBT());
        return nbt;
    }

    @Override
    public int getTextureIndex(Direction face) {
        return face == null ? 0 : face.ordinal() + 1;
    }
}