
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmableGourd implements IFarmable {

    private final ItemStack seed;
    private final Block stem;
    private final Block fruit;

    public FarmableGourd(ItemStack seed, Block stem, Block fruit) {
        this.seed = seed;
        this.stem = stem;
        this.fruit = fruit;
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.getBlock() == stem;
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (blockState.getBlock() != fruit) {
            return null;
        }

        return new CropDestroy(level, blockState, pos);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return ItemStack.isSameItem(itemstack, seed);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(seed);
        info.addProducts(new ItemStack(fruit));
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {
        return CoreBlockUtil.setBlockWithPlaceSound(
                level,
                pos,
                stem.defaultBlockState()
        );
    }
}
