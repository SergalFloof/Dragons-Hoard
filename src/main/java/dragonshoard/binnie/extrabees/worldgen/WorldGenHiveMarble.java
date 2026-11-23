package dragonshoard.binnie.extrabees.worldgen;

import dragonshoard.forestry.api.apiculture.hives.IHiveGen;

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

public class WorldGenHiveMarble implements IHiveGen {

    private static final TagKey<Block> MARBLE_BLOCKS =
            TagKey.create(
                    Registries.BLOCK,
                    new ResourceLocation("forge", "stone/marble")
            );

    public WorldGenHiveMarble() {
        // TODO: Add configuration options or support additional marble tags.
    }

    @Nullable
    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        // Find the top position at this X/Z coordinate.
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

        // Generate when exactly one adjacent face is not marble.
        int otherFace = 0;

        for (Direction direction : Direction.values()) {
            BlockState adjacentState = level.getBlockState(
                    pos.relative(direction)
            );

            if (!adjacentState.is(MARBLE_BLOCKS)) {
                otherFace++;
            }
        }

        return otherFace == 1;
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