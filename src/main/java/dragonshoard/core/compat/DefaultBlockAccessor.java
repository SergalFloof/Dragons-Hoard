
package dragonshoard.core.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import javax.annotation.Nullable;

public enum DefaultBlockAccessor implements ISoftBlockAccessor {

    DIRECT(true),
    VIA_CHUNK(false);

    private final boolean direct;

    DefaultBlockAccessor(boolean direct) {
        this.direct = direct;
    }

    @Nullable
    @Override
    public BlockEntity getTile(Level level, BlockPos pos, boolean force) {
        if (this.direct || force) {
            if (force || level.hasChunkAt(pos)) {
                return level.getBlockEntity(pos);
            }
            return null;
        }

        LevelChunk chunk = getChunk(level, pos, false);
        if (chunk == null) {
            return null;
        }

        return chunk.getBlockEntity(
                pos,
                force
                        ? LevelChunk.EntityCreationType.IMMEDIATE
                        : LevelChunk.EntityCreationType.CHECK
        );
    }

    @Override
    public net.minecraft.world.level.block.state.BlockState getState(
            Level level,
            BlockPos pos,
            boolean force
    ) {
        if (this.direct || force) {
            if (force || level.hasChunkAt(pos)) {
                return level.getBlockState(pos);
            }
            return Blocks.AIR.defaultBlockState();
        }

        LevelChunk chunk = getChunk(level, pos, false);
        if (chunk == null) {
            return Blocks.AIR.defaultBlockState();
        }

        return chunk.getBlockState(pos);
    }

    @Nullable
    private static LevelChunk getChunk(Level level, BlockPos pos, boolean force) {
        if (!force && !level.hasChunkAt(pos)) {
            return null;
        }

        return level.getChunkAt(pos);
    }
}
