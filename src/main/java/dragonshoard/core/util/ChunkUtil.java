
package dragonshoard.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;

public class ChunkUtil {

    private static final ThreadLocal<LevelChunk> lastChunk = new ThreadLocal<>();

    public static LevelChunk getChunk(Level level, BlockPos pos, boolean force) {
        return getChunk(level, pos.getX() >> 4, pos.getZ() >> 4, force);
    }

    public static LevelChunk getChunk(Level level, ChunkPos pos, boolean force) {
        return getChunk(level, pos.x, pos.z, force);
    }

    public static LevelChunk getChunk(Level level, int x, int z, boolean force) {
        LevelChunk chunk = lastChunk.get();

        if (chunk != null) {
            if (chunk.getLevel() == level
                    && chunk.getPos().x == x
                    && chunk.getPos().z == z
                    && level.hasChunk(x, z)) {
                return chunk;
            }

            lastChunk.set(null);
        }

        if (force) {
            chunk = level.getChunk(x, z);
        } else {
            ChunkAccess access = level.getChunkSource().getChunk(
                    x, z, ChunkStatus.FULL, false
            );

            chunk = access instanceof LevelChunk ? (LevelChunk) access : null;
        }

        if (chunk != null) {
            lastChunk.set(chunk);
        }

        return chunk;
    }
}
