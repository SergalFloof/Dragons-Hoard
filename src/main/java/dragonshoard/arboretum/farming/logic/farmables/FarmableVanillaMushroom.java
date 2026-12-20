
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmableVanillaMushroom extends FarmableBase {

    private final Block hugeMushroomBlock;

    public FarmableVanillaMushroom(
            ItemStack mushroom,
            BlockState plantedMushroom,
            Block hugeMushroomBlock) {
        super(
                mushroom,
                plantedMushroom,
                hugeMushroomBlock.defaultBlockState(),
                false
        );

        this.hugeMushroomBlock = hugeMushroomBlock;
    }

    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        if (!blockState.is(hugeMushroomBlock)) {
            return null;
        }

        return new CropDestroy(level, blockState, pos);
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        if (!plantedState.canSurvive(level, pos)) {
            return false;
        }

        return CoreBlockUtil.setBlockWithPlaceSound(level, pos, plantedState);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addProducts(germling);
    }
}
