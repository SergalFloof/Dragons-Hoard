
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.core.util.CoreBlockUtil;

public abstract class FarmableBase implements IFarmable {

    protected final ItemStack germling;
    protected final BlockState plantedState;
    protected final BlockState matureState;
    protected final boolean replant;

    public FarmableBase(
            ItemStack germling,
            BlockState plantedState,
            BlockState matureState,
            boolean replant) {
        this.germling = germling;
        this.plantedState = plantedState;
        this.matureState = matureState;
        this.replant = replant;
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.is(plantedState.getBlock())
                && !blockState.equals(matureState);
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.equals(matureState)) {
            return null;
        }

        BlockState replantState = replant ? plantedState : null;

        return new CropDestroy(level, blockState, pos, replantState);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return ItemStack.isSameItem(germling, itemstack);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(germling);
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {
        return CoreBlockUtil.setBlockWithPlaceSound(level, pos, plantedState);
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }
}
