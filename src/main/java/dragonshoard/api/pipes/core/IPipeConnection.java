package dragonshoard.api.pipes.core;

import net.minecraft.core.Direction;

@Deprecated
public interface IPipeConnection {

    ConnectOverride overridePipeConnection(
            Object object,
            Direction direction
    );

    enum ConnectOverride {
        CONNECT,
        DISCONNECT,
        DEFAULT
    }
}