package dragonshoard.binnie.extrabees.worldgen;

import dragonshoard.forestry.api.apiculture.hives.IHiveGen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

public class WorldGenHiveRock implements IHiveGen {

    public WorldGenHiveRock() {
    }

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
        // Find the surface height at this X/Z coordinate.
        int worldHeight = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                x,
                z
        );

        if (worldHeight <= 0) {
            return null;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(x, worldHeight, z);

        for (int i = 0; i < 10; i++) {
            pos.setY(level.getRandom().nextInt(worldHeight));

            if (isValidLocation(level, pos)) {
                return pos.immutable();
            }
        }

        return null;
    }

    @Override
    public boolean isValidLocation(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);

        if (blockState.is(Blocks.STONE)) {
            return hasAirOnOneSide(level, pos);
        }

        return false;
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