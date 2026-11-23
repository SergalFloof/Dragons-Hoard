package dragonshoard.binnie.extrabees.worldgen;

import dragonshoard.forestry.api.apiculture.hives.IHiveGen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class WorldGenHiveNether implements IHiveGen {

    public WorldGenHiveNether() {
    }

    private boolean embedInWall(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(Blocks.NETHERRACK)) {
            return false;
        }

        // Require Netherrack directly above the hive.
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

        if (blockState.is(Blocks.NETHERRACK)) {
            return embedInWall(level, pos);
        }

        return false;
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