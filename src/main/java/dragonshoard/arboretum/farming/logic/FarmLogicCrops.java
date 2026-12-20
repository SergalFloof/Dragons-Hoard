
package dragonshoard.arboretum.farming.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmLogicCrops extends FarmLogicWatered {

    public FarmLogicCrops(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public boolean isAcceptedGermling(ItemStack itemStack) {
        for (IFarmable germling : getFarmables()) {
            if (germling.isGermling(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isAcceptedWindfall(ItemStack itemStack) {
        for (IFarmable germling : getFarmables()) {
            if (germling.isWindfall(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public NonNullList<ItemStack> collect(Level level, IFarmHousing farmHousing) {
        return collectEntityItems(level, farmHousing, false);
    }

    @Override
    protected boolean maintainCrops(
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

            BlockState state = level.getBlockState(position);

            if (!state.isAir()
                    && !CoreBlockUtil.isReplaceableBlock(state, level, position)) {
                continue;
            }

            BlockState groundState = level.getBlockState(position.below());

            if (isAcceptedSoil(groundState)) {
                return trySetCrop(level, farmHousing, position, direction);
            }
        }

        return false;
    }

    private boolean trySetCrop(
            Level level,
            IFarmHousing farmHousing,
            BlockPos position,
            FarmDirection direction) {

        for (IFarmable candidate : getFarmables()) {
            if (farmHousing.plantGermling(candidate, level, position, direction)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.WHEAT);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.crops";
    }
}
