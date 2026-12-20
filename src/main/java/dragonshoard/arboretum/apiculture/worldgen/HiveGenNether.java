package dragonshoard.arboretum.apiculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.hives.IHiveGen;

public class HiveGenNether implements IHiveGen {

    private boolean embedInWall(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(Blocks.NETHERRACK)) {
            return false;
        }

        if (!level.getBlockState(pos.above()).is(Blocks.NETHERRACK)) {
            return false;
        }

        for (Direction direction : Direction.values()) {
            if (level.isEmptyBlock(pos.relative(direction))) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    @Override
    public BlockPos getPosForHive(Level level, int x, int z) {
        BlockPos biomePos = new BlockPos(x, 0, z);

        if (!level.getBiome(biomePos).is(BiomeTags.IS_NETHER)) {
            return null;
        }

        int maxHeight = level.getMaxBuildHeight();

        if (maxHeight <= 0) {
            return null;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(x, 0, z);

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
        if (!level.getBiome(pos).is(BiomeTags.IS_NETHER)) {
            return false;
        }

        BlockState blockState = level.getBlockState(pos);

        return blockState.is(Blocks.NETHERRACK)
                && embedInWall(level, pos);
    }

    @Override
    public boolean canReplace(
            BlockState state,
            Level level,
            BlockPos pos
    ) {
        return state.is(Blocks.NETHERRACK);
    }
}