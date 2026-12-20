package dragonshoard.arboretum.apiculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.hives.IHiveGen;

public class HiveGenRock implements IHiveGen {

    private boolean hasAirOnOneSide(Level level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = pos.relative(direction);

            if (level.hasChunkAt(sidePos) && level.isEmptyBlock(sidePos)) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        int maxHeight = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                x,
                z
        );

        if (maxHeight <= 0) {
            return null;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(x, maxHeight, z);

        for (int i = 0; i < 10; i++) {
            pos.setY(level.getRandom().nextInt(maxHeight));

            if (isValidLocation(level, pos)) {
                return pos.immutable();
            }
        }

        return null;
    }

    @Override
    public boolean isValidLocation(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);

        return blockState.is(Blocks.STONE)
                && hasAirOnOneSide(level, pos);
    }

    @Override
    public boolean canReplace(
            BlockState blockState,
            Level level,
            BlockPos pos
    ) {
        return blockState.is(Blocks.STONE);
    }
}