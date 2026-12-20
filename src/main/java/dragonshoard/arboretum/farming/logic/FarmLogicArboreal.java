
package dragonshoard.arboretum.farming.logic;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class FarmLogicArboreal extends FarmLogicHomogeneous {

    @Nullable
    private List<IFarmable> farmables;

    public FarmLogicArboreal(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public List<IFarmable> getFarmables() {
        if (farmables == null) {
            farmables = new ArrayList<>(properties.getFarmables());
        }

        return farmables;
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.arboretum";
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Blocks.OAK_SAPLING);
    }

    @Override
    public int getFertilizerConsumption() {
        return 10;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return (int) (10 * hydrationModifier);
    }

    @Override
    public NonNullList<ItemStack> collect(Level level, IFarmHousing farmHousing) {
        return collectEntityItems(level, farmHousing, true);
    }

    @Override
    public Collection<ICrop> harvest(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        BlockPos position = farmHousing.getValidPosition(
                direction,
                pos,
                extent,
                pos.above()
        );

        Collection<ICrop> crops = harvestBlocks(level, position);

        farmHousing.increaseExtent(direction, pos, extent);

        return crops;
    }

    private Collection<ICrop> harvestBlocks(Level level, BlockPos position) {
        // Determine what type of crop we want to harvest.
        IFarmable farmable = getFarmableForBlock(
                level,
                position,
                getFarmables()
        );

        if (farmable == null) {
            return Collections.emptyList();
        }

        // Find all crops of the same type connected to the first one.
        Stack<BlockPos> knownCropPositions = new Stack<>();
        knownCropPositions.add(position);

        Set<BlockPos> checkedBlocks = new HashSet<>();
        Stack<ICrop> crops = new Stack<>();

        while (!knownCropPositions.empty()) {
            BlockPos knownCropPos = knownCropPositions.pop();

            BlockPos.betweenClosed(
                    knownCropPos.offset(-1, -1, -1),
                    knownCropPos.offset(1, 1, 1)
            ).forEach(candidate -> {
                BlockPos candidatePos = candidate.immutable();

                if (!level.hasChunkAt(candidatePos)) {
                    return;
                }

                if (!checkedBlocks.add(candidatePos)) {
                    return;
                }

                BlockState blockState = level.getBlockState(candidatePos);
                ICrop crop = farmable.getCropAt(level, candidatePos, blockState);

                if (crop != null) {
                    crops.push(crop);
                    knownCropPositions.push(candidatePos);
                }
            });

            // Do not continue searching if an adjacent chunk is unloaded.
            // This is handled separately below.
        }

        return crops;
    }

    @Nullable
    private static IFarmable getFarmableForBlock(
            Level level,
            BlockPos position,
            Collection<IFarmable> farmables) {

        if (level.isEmptyBlock(position)) {
            return null;
        }

        BlockState blockState = level.getBlockState(position);

        for (IFarmable farmable : farmables) {
            ICrop crop = farmable.getCropAt(level, position, blockState);

            if (crop != null) {
                return farmable;
            }
        }

        return null;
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

            if (level.isEmptyBlock(position)) {
                BlockPos soilPosition = position.below();
                BlockState soilState = level.getBlockState(soilPosition);

                if (isAcceptedSoil(soilState)) {
                    return plantSapling(level, farmHousing, position, direction);
                }
            }
        }

        return false;
    }

    private boolean plantSapling(
            Level level,
            IFarmHousing farmHousing,
            BlockPos position,
            FarmDirection direction) {

        Collections.shuffle(getFarmables());

        for (IFarmable candidate : getFarmables()) {
            if (farmHousing.plantGermling(candidate, level, position, direction)) {
                return true;
            }
        }

        return false;
    }
}
