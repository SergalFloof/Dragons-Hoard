package dragonshoard.api.pipes.core;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

public interface IPipe extends ICapabilityProvider {

    IPipeHolder getHolder();

    PipeDefinition getDefinition();

    PipeBehaviour getBehaviour();

    PipeFlow getFlow();

    DyeColor getColour();

    void setColour(DyeColor colour);

    void markForUpdate();

    BlockEntity getConnectedTile(Direction direction);

    IPipe getConnectedPipe(Direction direction);

    boolean isConnected(Direction direction);

    ConnectedType getConnectedType(Direction direction);

    enum ConnectedType {
        TILE,
        PIPE
    }
}