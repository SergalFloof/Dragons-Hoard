
package dragonshoard.forestry.farming.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.core.util.CoreBlockUtil;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.api.farming.ISoil;
import dragonshoard.forestry.core.utils.BlockUtil;

public abstract class FarmLogicHomogeneous extends FarmLogicSoil {

    public FarmLogicHomogeneous(IFarmProperties properties, boolean isManual) {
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

    protected boolean trySetCrop(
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
    public boolean cultivate(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        return maintainSoil(level, farmHousing, pos, direction, extent)
                || maintainGermlings(level, farmHousing, pos.above(), direction, extent);
    }

    private boolean maintainSoil(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        if (!farmHousing.canPlantSoil(isManual)) {
            return false;
        }

        for (ISoil soil : getSoils()) {
            NonNullList<ItemStack> resources = NonNullList.create();
            resources.add(soil.getResource());

            if (!farmHousing.getFarmInventory().hasResources(resources)) {
                continue;
            }

            for (int i = 0; i < extent; i++) {
                BlockPos position = translateWithOffset(pos, direction, i);

                if (!level.hasChunkAt(position)
                        || farmHousing.isValidPlatform(level, pos)) {
                    break;
                }

                BlockState soilState = level.getBlockState(position);

                if (!CoreBlockUtil.isBreakableBlock(soilState, level, position)
                        || isAcceptedSoil(soilState)) {
                    continue;
                }

                BlockPos platformPosition = position.below();

                if (!farmHousing.isValidPlatform(level, platformPosition)) {
                    break;
                }

                for (ItemStack stack : CoreBlockUtil.getBlockDrops(level, position)) {
                    farmHousing.addPendingProduce(stack);
                }

                BlockUtil.setBlockWithPlaceSound(
                        level,
                        position,
                        soil.getSoilState());

                farmHousing.getFarmInventory().removeResources(resources);
                return true;
            }
        }

        return false;
    }

    protected abstract boolean maintainGermlings(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent);
}
