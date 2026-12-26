
package dragonshoard.misc.pipes.core.behaviour;

import dragonshoard.api.pipes.core.IFlowFluid;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.IPipe.ConnectedType;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventFluid;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeFaceTex;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class PipeBehaviourWood extends PipeBehaviourDirectional {

    private static final PipeFaceTex TEX_CLEAR = PipeFaceTex.get(0);
    private static final PipeFaceTex TEX_FILLED = PipeFaceTex.get(1);

    public PipeBehaviourWood(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourWood(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
    }

    @Override
    public PipeFaceTex getTextureData(Direction face) {
        return face != null && face == getCurrentDir()
                ? TEX_FILLED
                : TEX_CLEAR;
    }

    @Override
    public void onTick() {
        super.onTick();

        if (pipe.getHolder().getPipeWorld().isClientSide
                || !(pipe.getFlow() instanceof IFlowFluid fluidFlow)) {
            return;
        }

        Direction extractionSide = getCurrentDir();

        if (extractionSide == null) {
            return;
        }

        int transferPerTick = PipeApi.getFluidTransferInfo(
                pipe.getDefinition()
        ).transferPerTick;

        if (transferPerTick > 0) {
            fluidFlow.tryExtractFluid(
                    transferPerTick,
                    extractionSide,
                    null,
                    false
            );
        }
    }

    @Override
    public boolean canConnect(Direction face, PipeBehaviour other) {
        return !(other instanceof PipeBehaviourWood);
    }

    @Override
    protected boolean canFaceDirection(Direction direction) {
        return direction != null
                && pipe.getConnectedType(direction) == ConnectedType.TILE;
    }

    @PipeEventHandler
    public void fluidSideCheck(PipeEventFluid.SideCheck sideCheck) {
        Direction direction = getCurrentDir();

        if (direction != null) {
            sideCheck.disallow(direction);
        }
    }
}
