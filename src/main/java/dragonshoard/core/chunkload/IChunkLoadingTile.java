package dragonshoard.core.chunkload;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IChunkLoadingTile {

    @Nullable
    default LoadType getLoadType() {
        return LoadType.SOFT;
    }

    @Nullable
    default Set<ChunkPos> getChunksToLoad() {
        BlockPos pos = ((BlockEntity) this).getBlockPos();
        Set<ChunkPos> chunkPositions = new HashSet<>(4);

        for (Direction direction : Direction.values()) {
            chunkPositions.add(new ChunkPos(pos.relative(direction)));
        }

        return chunkPositions;
    }

    enum LoadType {
        SOFT,
        HARD
    }
}