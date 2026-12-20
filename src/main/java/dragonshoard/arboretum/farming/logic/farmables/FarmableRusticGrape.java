
package dragonshoard.arboretum.farming.logic.farmables;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class FarmableRusticGrape implements IFarmable {

    public static final BooleanProperty GRAPES = BooleanProperty.create("grapes");

    private final Block cropBlock;

    public FarmableRusticGrape(Block cropBlock) {
        this.cropBlock = Preconditions.checkNotNull(cropBlock);
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(cropBlock);
    }

    @Nullable
    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.is(cropBlock)) {
            return null;
        }

        if (!blockState.hasProperty(GRAPES) || !blockState.getValue(GRAPES)) {
            return null;
        }

        BlockState replantState = getReplantState(blockState);
        return new CropDestroy(level, blockState, pos, replantState);
    }

    @Nullable
    protected BlockState getReplantState(BlockState blockState) {
        return blockState.hasProperty(GRAPES)
                ? blockState.setValue(GRAPES, false)
                : null;
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return false;
    }

    @Override
    public boolean plantSaplingAt(
            net.minecraft.world.entity.player.Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {
        return false;
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }
}
