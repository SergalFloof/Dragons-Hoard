package dragonshoard.binnie.extrabees.worldgen;

import dragonshoard.forestry.api.apiculture.hives.IHiveGen;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

public class WorldGenHiveWater implements IHiveGen {

    public WorldGenHiveWater() {
    }

    @Nullable
    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        // Find the surface height at this X/Z coordinate.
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
        if (!level.getBlockState(pos).is(Blocks.WATER)) {
            return false;
        }

        BlockState blockBelow = level.getBlockState(pos.below());

        return blockBelow.is(BlockTags.SAND)
                || blockBelow.is(Blocks.CLAY)
                || blockBelow.is(BlockTags.DIRT)
                || blockBelow.is(BlockTags.BASE_STONE_OVERWORLD);
    }

    @Override
    public boolean canReplace(
            BlockState blockState,
            Level level,
            BlockPos pos
    ) {
        return blockState.is(Blocks.WATER);
    }
}