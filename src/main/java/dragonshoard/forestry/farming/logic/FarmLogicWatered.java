
package dragonshoard.forestry.farming.logic;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import dragonshoard.core.util.CoreBlockUtil;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.ISoil;
import dragonshoard.forestry.core.utils.BlockUtil;

public abstract class FarmLogicWatered extends FarmLogicSoil {

    private static final FluidStack STACK_WATER = new FluidStack(Fluids.WATER, 1000);

    public FarmLogicWatered(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public int getFertilizerConsumption() {
        return 5;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return (int) (20 * hydrationModifier);
    }

    @Override
    public boolean cultivate(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        if (maintainSoil(level, farmHousing, pos, direction, extent)) {
            return true;
        }

        if (!isManual && maintainWater(level, farmHousing, pos, direction, extent)) {
            return true;
        }

        return maintainCrops(level, farmHousing, pos.above(), direction, extent);
    }

    protected boolean isValidPosition(
            IFarmHousing housing,
            FarmDirection direction,
            BlockPos pos,
            CultivationType type) {
        return true;
    }

    protected boolean maintainSoil(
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

            for (int i = 0; i < extent; i++) {
                BlockPos position = translateWithOffset(pos, direction, i);

                if (!level.hasChunkAt(position)) {
                    break;
                }

                BlockState state = level.getBlockState(position);

                if (!isValidPosition(farmHousing, direction, position, CultivationType.SOIL)
                        || !CoreBlockUtil.isBreakableBlock(state, level, position)
                        || isAcceptedSoil(state)
                        || isWaterSourceBlock(level, position)
                        || !farmHousing.getFarmInventory().hasResources(resources)) {
                    continue;
                }

                BlockPos platformPosition = position.below();

                if (!farmHousing.isValidPlatform(level, platformPosition)) {
                    break;
                }

                if (!CoreBlockUtil.isReplaceableBlock(state, level, position)) {
                    CoreBlockUtil.getBlockDrops(level, position)
                            .forEach(farmHousing::addPendingProduce);

                    level.removeBlock(position, false);

                    return trySetSoil(
                            level,
                            farmHousing,
                            position,
                            soil.getResource(),
                            soil.getSoilState());
                }

                if (!isManual) {
                    if (trySetWater(level, farmHousing, position)) {
                        return true;
                    }

                    return trySetSoil(
                            level,
                            farmHousing,
                            position,
                            soil.getResource(),
                            soil.getSoilState());
                }
            }
        }

        return false;
    }

    protected boolean maintainWater(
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

            if (!isValidPosition(farmHousing, direction, position, CultivationType.WATER)) {
                continue;
            }

            BlockPos platformPosition = position.below();

            if (!farmHousing.isValidPlatform(level, platformPosition)) {
                break;
            }

            BlockState state = level.getBlockState(position);

            if (CoreBlockUtil.isBreakableBlock(state, level, position)
                    && trySetWater(level, farmHousing, position)) {
                return true;
            }
        }

        return false;
    }

    protected boolean maintainCrops(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {
        return false;
    }

    protected boolean trySetSoil(
            Level level,
            IFarmHousing farmHousing,
            BlockPos position,
            ItemStack resource,
            BlockState ground) {

        NonNullList<ItemStack> resources = NonNullList.create();
        resources.add(resource);

        if (!farmHousing.getFarmInventory().hasResources(resources)) {
            return false;
        }

        if (!BlockUtil.setBlockWithPlaceSound(level, position, ground)) {
            return false;
        }

        farmHousing.getFarmInventory().removeResources(resources);
        return true;
    }

    protected boolean trySetWater(
            Level level,
            IFarmHousing farmHousing,
            BlockPos position) {

        if (isWaterSourceBlock(level, position)) {
            return false;
        }

        Pair<WaterStatus, BlockPos> waterPair = canPlaceWater(level, position);
        WaterStatus status = waterPair.getKey();

        if (status == WaterStatus.NO_WATER) {
            if (!farmHousing.hasLiquid(STACK_WATER)) {
                return false;
            }

            CoreBlockUtil.getBlockDrops(level, position)
                    .forEach(farmHousing::addPendingProduce);

            BlockUtil.setBlockWithPlaceSound(
                    level,
                    position,
                    Blocks.WATER.defaultBlockState());

            farmHousing.removeLiquid(STACK_WATER);
            return true;

        } else if (status == WaterStatus.ICE) {
            BlockUtil.setBlockWithPlaceSound(
                    level,
                    waterPair.getValue(),
                    Blocks.WATER.defaultBlockState());
        }

        return false;
    }

    private Pair<WaterStatus, BlockPos> canPlaceWater(Level level, BlockPos position) {

        // Don't place water close to other water.
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos offsetPosition = position.offset(x, 0, z);

                if (!level.hasChunkAt(offsetPosition)) {
                    return Pair.of(WaterStatus.WATER_SOURCE, BlockPos.ZERO);
                }

                if (isWaterSourceBlock(level, offsetPosition)) {
                    return Pair.of(WaterStatus.WATER_SOURCE, BlockPos.ZERO);
                }

                if (isIceBlock(level, offsetPosition)
                        && !couldFlow(level, offsetPosition)) {
                    return Pair.of(WaterStatus.ICE, offsetPosition);
                }
            }
        }

        // Don't place water if it can flow into blocks next to it.
        if (couldFlow(level, position)) {
            return Pair.of(WaterStatus.AIR, BlockPos.ZERO);
        }

        return Pair.of(WaterStatus.NO_WATER, BlockPos.ZERO);
    }

    private boolean couldFlow(Level level, BlockPos position) {
        for (int x = -1; x <= 1; x++) {
            BlockPos offsetPosition = position.offset(x, 0, 0);

            if (!level.hasChunkAt(offsetPosition) || level.isEmptyBlock(offsetPosition)) {
                return true;
            }
        }

        for (int z = -1; z <= 1; z++) {
            BlockPos offsetPosition = position.offset(0, 0, z);

            if (!level.hasChunkAt(offsetPosition) || level.isEmptyBlock(offsetPosition)) {
                return true;
            }
        }

        return false;
    }


    private enum WaterStatus {
        NO_WATER,
        WATER_SOURCE,
        AIR,
        ICE
    }

    public enum CultivationType {
        WATER,
        SOIL,
        CROP
    }
}
