
package dragonshoard.forestry.farming.logic;

import java.util.Collection;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.ICrop;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.blocks.BlockBogEarth;
import dragonshoard.forestry.farming.logic.crops.CropPeat;

public class FarmLogicPeat extends FarmLogicWatered {

    public FarmLogicPeat(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public int getFertilizerConsumption() {
        return 2;
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.peat";
    }

    @Override
    public boolean isAcceptedGermling(ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean isAcceptedWindfall(ItemStack stack) {
        return false;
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
            BlockPos position = translateWithOffset(pos, direction, i);

            if (!level.hasChunkAt(position)) {
                return crops;
            }

            BlockState blockState = level.getBlockState(position);

            if (!(blockState.getBlock() instanceof BlockBogEarth)) {
                continue;
            }

            BlockBogEarth.SoilType soilType =
                    BlockBogEarth.getTypeFromState(blockState);

            if (soilType == BlockBogEarth.SoilType.PEAT) {
                crops.push(new CropPeat(level, position));
            }
        }

        return crops;
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(ModuleCore.getItems().peat);
    }
}
