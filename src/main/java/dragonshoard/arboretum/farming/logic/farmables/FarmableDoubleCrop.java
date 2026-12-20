
package dragonshoard.arboretum.farming.logic.farmables;

import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.farming.logic.crops.CropDestroyDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FarmableDoubleCrop extends FarmableBase {

    private final BlockState topMatureState;

    public FarmableDoubleCrop(
            ItemStack germling,
            BlockState plantedState,
            BlockState matureState,
            BlockState topMatureState,
            boolean replant) {
        super(germling, plantedState, matureState, replant);
        this.topMatureState = topMatureState;
    }

    @Override
    public boolean isSaplingAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {
        return blockState.is(plantedState.getBlock())
                && !blockState.equals(topMatureState);
    }

    @Override
    public ICrop getCropAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {

        BlockPos upperPos = pos.above();
        BlockState upperState = level.getBlockState(upperPos);

        if (!blockState.equals(matureState)
                || !upperState.equals(topMatureState)) {
            return null;
        }

        return new CropDestroyDouble(
                level,
                blockState,
                upperState,
                pos,
                replant ? plantedState : null
        );
    }
}
