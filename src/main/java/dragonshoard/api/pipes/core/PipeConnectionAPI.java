package dragonshoard.api.pipes.core;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.level.block.Block;

public final class PipeConnectionAPI {

    private static final Map<Block, ICustomPipeConnection> connections =
            new HashMap<>();

    private static final ICustomPipeConnection NOTHING =
            (level, pos, direction, state) -> 0.0F;

    private PipeConnectionAPI() {
    }

    public static void registerConnection(
            Block block,
            ICustomPipeConnection connection
    ) {
        connections.put(block, connection);
    }

    public static void registerConnectionAsNothing(Block block) {
        connections.put(block, NOTHING);
    }

    public static ICustomPipeConnection getCustomConnection(Block block) {
        if (block instanceof ICustomPipeConnection connection) {
            return connection;
        }

        return connections.get(block);
    }
}