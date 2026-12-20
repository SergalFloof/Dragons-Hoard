
package dragonshoard.arboretum.farming.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmLogicGourd extends FarmLogicWatered {

    public FarmLogicGourd(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.MELON);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.gourd";
    }

    @Override
    public int getFertilizerConsumption() {
        return 10;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return (int) (40 * hydrationModifier);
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
    public boolean isAcceptedWindfall(ItemStack stack) {
        return false;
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

            if ((!state.isAir()
                    && !CoreBlockUtil.isReplaceableBlock(state, level, position))
                    || !isValidPosition(
                            farmHousing,
                            direction,
                            position,
                            CultivationType.CROP)) {
                continue;
            }

            BlockPos groundPosition = position.below();

            if (!level.hasChunkAt(groundPosition)) {
                continue;
            }

            BlockState groundState = level.getBlockState(groundPosition);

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
    protected boolean isValidPosition(
            IFarmHousing housing,
            FarmDirection direction,
            BlockPos position,
            CultivationType type) {

        BlockPos farmLocation = housing.getFarmCorner(direction)
                .relative(direction.getFacing());

        int xVal = farmLocation.getX() & 1;
        int zVal = farmLocation.getZ() & 1;

        boolean uneven = ((position.getX() & 1) != xVal)
                ^ ((position.getZ() & 1) != zVal);

        return (type == CultivationType.WATER) != uneven;
    }
}
