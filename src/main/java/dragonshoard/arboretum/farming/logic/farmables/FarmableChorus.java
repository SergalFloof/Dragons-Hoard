
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropChorusFlower;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmableChorus implements IFarmable {

    public static final IFarmable INSTANCE = new FarmableChorus();

    private final ItemStack germling;
    private final ItemStack fruit;

    private FarmableChorus() {
        this.germling = new ItemStack(Blocks.CHORUS_FLOWER);
        this.fruit = new ItemStack(Items.CHORUS_FRUIT);
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(Blocks.CHORUS_FLOWER);
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.is(Blocks.CHORUS_FLOWER)) {
            return null;
        }

        if (blockState.getValue(ChorusFlowerBlock.AGE) < 5) {
            return null;
        }

        return new CropChorusFlower(level, pos);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return ItemStack.isSameItem(germling, itemstack);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(germling);
        info.addProducts(germling, fruit);
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return ItemStack.isSameItem(fruit, itemstack);
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        if (!canPlace(level, pos)) {
            return false;
        }

        return CoreBlockUtil.setBlockWithPlaceSound(
                level,
                pos,
                Blocks.CHORUS_FLOWER.defaultBlockState()
        );
    }

    private boolean canPlace(Level level, BlockPos position) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos offsetPosition = position.offset(x, 0, z);
                BlockState state = level.getBlockState(offsetPosition);

                if (state.is(Blocks.CHORUS_FLOWER)
                        || state.is(Blocks.CHORUS_PLANT)) {
                    return false;
                }
            }
        }

        return true;
    }
}
