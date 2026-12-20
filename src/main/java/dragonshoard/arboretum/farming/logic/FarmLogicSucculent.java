package dragonshoard.arboretum.farming.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmLogicSucculent extends FarmLogicHomogeneous {

    public FarmLogicSucculent(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.GREEN_DYE);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.succulent";
    }

    @Override
    public int getFertilizerConsumption() {
        return 10;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return 1;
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

            BlockState state = level.getBlockState(position);

            if (!state.isAir()
                    && !CoreBlockUtil.isReplaceableBlock(state, level, position)) {
                continue;
            }

            BlockPos soilPos = position.below();

            if (!level.hasChunkAt(soilPos)) {
                continue;
            }

            BlockState soilState = level.getBlockState(soilPos);

            if (!isAcceptedSoil(soilState) || !canPlace(level, position)) {
                continue;
            }

            if (trySetCrop(level, farmHousing, position, direction)) {
                return true;
            }
        }

        return false;
    }

    private boolean canPlace(Level level, BlockPos position) {
        return Blocks.CACTUS.defaultBlockState().canSurvive(level, position);
    }

    @Override
    public boolean isAcceptedWindfall(ItemStack stack) {
        return false;
    }
}
