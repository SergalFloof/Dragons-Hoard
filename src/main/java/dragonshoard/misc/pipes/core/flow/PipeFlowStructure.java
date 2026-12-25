
package dragonshoard.misc.pipes.core.flow;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeFlow;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PipeFlowStructure extends PipeFlow {

    public PipeFlowStructure(IPipe pipe) {
        super(pipe);
    }

    public PipeFlowStructure(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @Override
    public boolean canConnect(Direction direction, PipeFlow other) {
        return other instanceof PipeFlowStructure;
    }

    @Override
    public boolean canConnect(Direction direction, BlockEntity otherTile) {
        return false;
    }
}
