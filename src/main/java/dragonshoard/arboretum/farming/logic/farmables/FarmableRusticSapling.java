
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmableRusticSapling implements IFarmable {

    protected final Item germling;
    protected final Block germlingBlock;

    private final ItemStack[] windfall;

    public FarmableRusticSapling(Item germling, ItemStack[] windfall) {
        this.germling = germling;
        this.germlingBlock = Block.byItem(germling);
        this.windfall = windfall;
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        if (this.germlingBlock == Blocks.AIR) {
            return false;
        }

        BlockState blockState = this.germlingBlock.defaultBlockState();

        return CoreBlockUtil.setBlockWithPlaceSound(level, pos, blockState);
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(germlingBlock);
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.is(BlockTags.LOGS)) {
            return null;
        }

        return new CropDestroy(level, blockState, pos);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return itemstack.is(germling);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(new ItemStack(germling));
        info.addProducts(windfall);
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        for (ItemStack drop : windfall) {
            if (ItemStack.isSameItemSameTags(drop, itemstack)) {
                return true;
            }
        }

        return false;
    }
}
