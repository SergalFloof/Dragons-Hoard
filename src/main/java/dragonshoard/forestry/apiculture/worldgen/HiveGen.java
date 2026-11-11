
package dragonshoard.forestry.apiculture.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.hives.IHiveGen;
import dragonshoard.forestry.core.utils.BlockUtil;

public abstract class HiveGen implements IHiveGen {

    public static boolean isTreeBlock(BlockState blockState, Level level, BlockPos pos) {
        return blockState.is(BlockTags.LEAVES)
                || blockState.is(BlockTags.LOGS);
    }

    @Override
    public boolean canReplace(BlockState blockState, Level level, BlockPos pos) {
        return BlockUtil.canReplace(blockState, level, pos);
    }
}
