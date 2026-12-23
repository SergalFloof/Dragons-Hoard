package dragonshoard.api.pipes.core;

import net.minecraft.core.Direction;

public interface IFlowPower extends IFlowPowerLike {

    void reconfigure();

    long tryExtractPower(long power, Direction from);
}