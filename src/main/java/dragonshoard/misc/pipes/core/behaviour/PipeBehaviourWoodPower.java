package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IFlowRedstoneFlux;
import dragonshoard.api.pipes.core.PipeBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

public class PipeBehaviourWoodPower extends PipeBehaviour {

    public PipeBehaviourWoodPower(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourWoodPower(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @Override
    public boolean canConnect(Direction face, PipeBehaviour other) {
        return !(other instanceof PipeBehaviourWoodPower);
    }

    @Override
    public int getTextureIndex(Direction face) {
        if (face == null) {
            return 0;
        }

        if (pipe.getConnectedPipe(face) != null) {
            return 0;
        }

        BlockEntity tile = pipe.getConnectedTile(face);

        if (tile == null || !(pipe.getFlow() instanceof IFlowRedstoneFlux)) {
            return 0;
        }

        IEnergyStorage receiver = tile.getCapability(
                ForgeCapabilities.ENERGY,
                face.getOpposite()
        ).orElse(null);

        return receiver == null || !receiver.canReceive() ? 1 : 0;
    }
}