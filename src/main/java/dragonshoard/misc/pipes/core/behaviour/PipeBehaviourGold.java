package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.nbt.CompoundTag;

public class PipeBehaviourGold extends PipeBehaviour {

    private static final double SPEED_DELTA = 0.07;
    private static final double SPEED_TARGET = 0.25;

    public PipeBehaviourGold(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourGold(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @PipeEventHandler
    public static void modifySpeed(PipeEventItem.ModifySpeed event) {
        event.modifyTo(SPEED_TARGET, SPEED_DELTA);
    }
}