
package dragonshoard.arboretum.farming.logic;

import java.util.Collection;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmLogicInfernal extends FarmLogicHomogeneous {

    public FarmLogicInfernal(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.infernal";
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.NETHER_WART);
    }

    @Override
    public int getFertilizerConsumption() {
        return 20;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return 0;
    }

    @Override
    public Collection<ICrop> harvest(
            Level level,
            IFarmHousing housing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        Stack<ICrop> crops = new Stack<>();

        for (int i = 0; i < extent; i++) {
            BlockPos position = translateWithOffset(pos.above(), direction, i);

            if (!level.hasChunkAt(position)) {
                break;
            }

            if (level.isEmptyBlock(position)) {
                continue;
            }

            BlockState blockState = level.getBlockState(position);

            for (IFarmable farmable : getFarmables()) {
                ICrop crop = farmable.getCropAt(level, position, blockState);

                if (crop != null) {
                    crops.push(crop);
                    break;
                }
            }
        }

        return crops;
    }

    @Override
    protected boolean maintainGermlings(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        for (int i = 0; i < extent; i++) {
            BlockPos position = translateWithOffset(pos, direction, i);

            if (!level.hasChunkAt(position)) {
                break;
            }

            BlockState blockState = level.getBlockState(position);

            if (!blockState.isAir()
                    && !CoreBlockUtil.isReplaceableBlock(blockState, level, position)) {
                continue;
            }

            BlockPos soilPosition = position.below();

            if (!level.hasChunkAt(soilPosition)) {
                continue;
            }

            BlockState soilState = level.getBlockState(soilPosition);

            if (isAcceptedSoil(soilState)) {
                return trySetCrop(level, farmHousing, position, direction);
            }
        }

        return false;
    }
}
