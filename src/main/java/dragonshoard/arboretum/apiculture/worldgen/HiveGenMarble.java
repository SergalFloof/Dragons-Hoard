package dragonshoard.arboretum.apiculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.hives.IHiveGen;

public class HiveGenMarble implements IHiveGen {

    private static final TagKey<Block> MARBLE_BLOCKS =
            TagKey.create(
                    Registries.BLOCK,
                    new ResourceLocation("forge", "stone/marble")
            );

    @Nullable
    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        int worldHeight = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                x,
                z
        );

        if (worldHeight <= 0) {
            return null;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(x, 0, z);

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

        if (blockState.isAir() || !blockState.is(MARBLE_BLOCKS)) {
            return false;
        }

        int otherFaces = 0;

        for (Direction direction : Direction.values()) {
            BlockState adjacentState = level.getBlockState(
                    pos.relative(direction)
            );

            if (!adjacentState.is(MARBLE_BLOCKS)) {
                otherFaces++;
            }
        }

        return otherFaces == 1;
    }

    @Override
    public boolean canReplace(
            BlockState blockState,
            Level level,
            BlockPos pos
    ) {
        return blockState.is(MARBLE_BLOCKS);
    }
}