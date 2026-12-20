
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

public class FarmableStacked implements IFarmable {

    protected final ItemStack germling;
    protected final Block cropBlock;
    protected final int matureHeight;
    protected final ItemStack fruit;

    public FarmableStacked(ItemStack germling, Block cropBlock, int matureHeight) {
        this(germling, germling, cropBlock, matureHeight);
    }

    public FarmableStacked(
            ItemStack germling,
            ItemStack fruit,
            Block cropBlock,
            int matureHeight) {
        this.germling = germling;
        this.fruit = fruit;
        this.cropBlock = cropBlock;
        this.matureHeight = matureHeight;
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(cropBlock);
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        BlockPos cropPos = pos.above(matureHeight - 1);
        BlockState matureState = level.getBlockState(cropPos);

        if (!matureState.is(cropBlock)) {
            return null;
        }

        return new CropDestroy(level, matureState, cropPos);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return ItemStack.isSameItem(germling, itemstack);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(germling);
        info.addProducts(fruit);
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
                cropBlock.defaultBlockState()
        );
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }
}
