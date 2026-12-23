package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeBehaviour;

import net.minecraft.nbt.CompoundTag;

public class PipeBehaviourStructure extends PipeBehaviour {

    public PipeBehaviourStructure(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourStructure(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }
}