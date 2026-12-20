
package dragonshoard.arboretum.farming.logic;

import com.google.common.collect.ImmutableSet;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.arboretum.farming.logic.farmables.FarmableChorus;
import dragonshoard.core.util.CoreBlockUtil;

public class FarmLogicEnder extends FarmLogicHomogeneous {

    private static final Set<Direction> VALID_DIRECTIONS = ImmutableSet.of(
            Direction.UP,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST
    );

    private final IFarmable chorusFarmable;

    public FarmLogicEnder(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
        chorusFarmable = FarmableChorus.INSTANCE;
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.ender";
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.ENDER_EYE);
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
                direction, pos, extent, pos.above());

        Collection<ICrop> crops = harvestBlocks(level, position);

        farmHousing.increaseExtent(direction, pos, extent);

        return crops;
    }

    private Collection<ICrop> harvestBlocks(Level level, BlockPos position) {
        if (!level.hasChunkAt(position) || level.isEmptyBlock(position)) {
            return Collections.emptySet();
        }

        ICrop crop = getCrop(level, position);

        if (crop != null) {
            return Collections.singleton(crop);
        }

        Stack<ICrop> crops = new Stack<>();
        Stack<ICrop> plants = new Stack<>();

        harvestBlock(level, position, Direction.DOWN, plants, crops);

        // Remove all flowers before removing the plants.
        if (!crops.isEmpty()) {
            return crops;
        }

        return plants;
    }

    private boolean harvestBlock(
            Level level,
            BlockPos pos,
            Direction from,
            Stack<ICrop> plants,
            Stack<ICrop> flowers) {

        if (!level.hasChunkAt(pos)) {
            return false;
        }

        BlockState blockState = level.getBlockState(pos);

        if (blockState.is(Blocks.CHORUS_FLOWER)) {
            ICrop crop = chorusFarmable.getCropAt(level, pos, blockState);

            if (crop != null) {
                flowers.push(crop);
            }

            return false;

        } else if (blockState.is(Blocks.CHORUS_PLANT)) {
            boolean canHarvest = true;

            for (Direction facing : VALID_DIRECTIONS) {
                if (facing == from) {
                    continue;
                }

                canHarvest &= harvestBlock(
                        level,
                        pos.relative(facing),
                        facing.getOpposite(),
                        plants,
                        flowers
                );
            }

            if (canHarvest) {
                plants.push(new CropDestroy(
                        level,
                        Blocks.CHORUS_PLANT.defaultBlockState(),
                        pos,
                        null
                ));
            }

            return canHarvest;
        }

        return true;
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

            BlockState blockState = level.getBlockState(soilPos);

            if (!isAcceptedSoil(blockState)) {
                continue;
            }

            if (trySetCrop(level, farmHousing, position, direction)) {
                return true;
            }
        }

        return false;
    }
}
