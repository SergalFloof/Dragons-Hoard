
package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public abstract class PipeBehaviourSeparate extends PipeBehaviour {

    public PipeBehaviourSeparate(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourSeparate(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @Override
    public boolean canConnect(Direction face, PipeBehaviour other) {
        if (other instanceof PipeBehaviourSeparate) {
            return other.getClass() == getClass();
        }

        return true;
    }
}
