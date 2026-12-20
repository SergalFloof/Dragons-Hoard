package dragonshoard.arboretum.botany.farming;

import dragonshoard.arboretum.api.farming.IFarmLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class FarmLogic implements IFarmLogic {

    private boolean isManual;

    @Override
    public IFarmLogic setManual(boolean flag) {
        isManual = flag;
        return this;
    }

    protected final boolean isAirBlock(Level level, BlockPos pos) {
        return level.isEmptyBlock(pos);
    }

    protected final BlockState getBlockState(Level level, BlockPos pos) {
        return level.getBlockState(pos);
    }

    protected final Block getBlock(Level level, BlockPos pos) {
        return getBlockState(level, pos).getBlock();
    }

    protected final int getBlockMeta(Level level, BlockPos pos) {
        return Block.getId(getBlockState(level, pos));
    }

    protected final ItemStack getAsItemStack(Level level, BlockPos pos) {
        return new ItemStack(getBlock(level, pos));
    }

    protected final boolean isWaterBlock(Level level, BlockPos pos) {
        return getBlock(level, pos) == Blocks.WATER;
    }

    protected final void setBlock(Level level, BlockPos pos, Block block, int meta) {
        // Legacy metadata has no direct equivalent in modern block states.
        // This helper is retained for compatibility with subclasses that use metadata.
        BlockState state = block.defaultBlockState();
        level.setBlock(pos, state, 2);
    }

    public boolean isManual() {
        return isManual;
    }
}