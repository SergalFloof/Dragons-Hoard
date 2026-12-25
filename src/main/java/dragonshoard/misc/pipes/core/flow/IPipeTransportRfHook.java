package dragonshoard.misc.pipes.core.flow;

import net.minecraft.core.Direction;

public interface IPipeTransportRfHook {

    /**
     * Override default behavior when receiving energy into the pipe.
     *
     * @return The amount of power used, or -1 for default behavior.
     */
    int receivePower(Direction from, int value);

    /**
     * Override the default requested power.
     */
    int requestPower(Direction from, int amount);
}