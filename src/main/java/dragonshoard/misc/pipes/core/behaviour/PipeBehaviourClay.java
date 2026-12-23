package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipe.ConnectedType;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventFluid;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class PipeBehaviourClay extends PipeBehaviour {

    public PipeBehaviourClay(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourClay(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @PipeEventHandler
    public void orderSides(PipeEventItem.SideCheck ordering) {
        for (Direction face : Direction.values()) {
            ConnectedType type = pipe.getConnectedType(face);
            if (type == ConnectedType.TILE) {
                ordering.increasePriority(face, 100);
            }
        }
    }

    @PipeEventHandler
    public void orderSides(PipeEventFluid.SideCheck ordering) {
        for (Direction face : Direction.values()) {
            ConnectedType type = pipe.getConnectedType(face);
            if (type == ConnectedType.TILE) {
                ordering.increasePriority(face, 100);
            }
        }
    }
}