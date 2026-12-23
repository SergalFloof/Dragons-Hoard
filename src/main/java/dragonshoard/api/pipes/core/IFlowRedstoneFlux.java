package dragonshoard.api.pipes.core;

import net.minecraft.core.Direction;

public interface IFlowRedstoneFlux extends IFlowPowerLike {

    void reconfigure();

    int tryExtractPower(int power, Direction from);
}