
package dragonshoard.arboretum.farming.logic.farmables;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.core.util.CoreBlockUtil;

/**
 * For blocks that are harvestable once they reach a certain age.
 */
public class FarmableAgingCrop implements IFarmable {

    protected final ItemStack germling;
    protected final Block cropBlock;
    protected final Property<Integer> ageProperty;
    protected final int minHarvestAge;

    @Nullable
    protected final Integer replantAge;

    protected final ItemStack[] products;

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            Property<Integer> ageProperty,
            int minHarvestAge) {
        this(germling, cropBlock, new ItemStack[0], ageProperty, minHarvestAge, null);
    }

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            Property<Integer> ageProperty,
            int minHarvestAge,
            @Nullable Integer replantAge) {
        this(germling, cropBlock, new ItemStack[0], ageProperty, minHarvestAge, replantAge);
    }

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            ItemStack product,
            Property<Integer> ageProperty,
            int minHarvestAge) {
        this(germling, cropBlock, new ItemStack[]{product}, ageProperty, minHarvestAge, null);
    }

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            ItemStack product,
            Property<Integer> ageProperty,
            int minHarvestAge,
            @Nullable Integer replantAge) {
        this(germling, cropBlock, new ItemStack[]{product}, ageProperty, minHarvestAge, replantAge);
    }

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            ItemStack[] products,
            Property<Integer> ageProperty,
            int minHarvestAge) {
        this(germling, cropBlock, products, ageProperty, minHarvestAge, null);
    }

    public FarmableAgingCrop(
            ItemStack germling,
            Block cropBlock,
            ItemStack[] products,
            Property<Integer> ageProperty,
            int minHarvestAge,
            @Nullable Integer replantAge) {

        this.germling = Preconditions.checkNotNull(germling);
        this.cropBlock = Preconditions.checkNotNull(cropBlock);
        this.ageProperty = Preconditions.checkNotNull(ageProperty);
        this.products = Preconditions.checkNotNull(products);
        this.minHarvestAge = minHarvestAge;
        this.replantAge = replantAge;
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(cropBlock)
                && blockState.getValue(ageProperty) <= minHarvestAge;
    }

    @Nullable
    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.is(cropBlock)) {
            return null;
        }

        if (blockState.getValue(ageProperty) < minHarvestAge) {
            return null;
        }

        BlockState replantState = getReplantState(blockState);

        return new CropDestroy(
                level,
                blockState,
                pos,
                replantState,
                germling
        );
    }

    @Nullable
    protected BlockState getReplantState(BlockState blockState) {
        if (replantAge == null) {
            return null;
        }

        return blockState.setValue(ageProperty, replantAge);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return ItemStack.isSameItem(germling, itemstack);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addProducts(products);
        info.addGermlings(germling);
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        BlockState plantedState = cropBlock.defaultBlockState()
                .setValue(ageProperty, 0);

        return CoreBlockUtil.setBlockWithPlaceSound(level, pos, plantedState);
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }
}
