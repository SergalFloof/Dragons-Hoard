
package dragonshoard.forestry.farming.logic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.core.util.CoreBlockUtil;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.ICrop;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.api.farming.ISoil;
import dragonshoard.forestry.core.utils.BlockUtil;
import dragonshoard.forestry.farming.logic.farmables.FarmableCocoa;

public class FarmLogicCocoa extends FarmLogicSoil {

    private static final int[] LAYOUT_POSITIONS = {4, 1, 3, 0, 2};

    private final IFarmable cocoa = new FarmableCocoa();

    public FarmLogicCocoa(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(Items.COCOA_BEANS);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.cocoa";
    }

    @Override
    public int getFertilizerConsumption() {
        return 120;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return (int) (20 * hydrationModifier);
    }

    @Override
    public boolean isAcceptedGermling(ItemStack itemStack) {
        return cocoa.isGermling(itemStack);
    }

    @Override
    public boolean isAcceptedWindfall(ItemStack stack) {
        return false;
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

        BlockPos position = farmHousing.getValidPosition(
                direction, pos, extent, pos.above());

        boolean result = tryPlantingCocoa(level, farmHousing, position, direction);

        farmHousing.increaseExtent(direction, pos, extent);

        return result;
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

        BlockPos cornerPos = farmHousing.getFarmCorner(direction);
        int distance = getDistanceValue(
                direction.getFacing().getClockWise(), cornerPos, pos);
        int layoutExtent = LAYOUT_POSITIONS[distance % LAYOUT_POSITIONS.length];

        for (ISoil soil : getSoils()) {
            NonNullList<ItemStack> resources = NonNullList.create();
            resources.add(soil.getResource());

            for (int i = 0; i < extent; i++) {
                BlockPos position = translateWithOffset(pos, direction, i);

                if (!level.hasChunkAt(position)) {
                    break;
                }

                if (!isValidPosition(direction, position, pos, layoutExtent)
                        || !farmHousing.getFarmInventory().hasResources(resources)) {
                    continue;
                }

                BlockPos platformPosition = position.below();

                if (!farmHousing.isValidPlatform(level, platformPosition)) {
                    break;
                }

                for (int z = 0; z < 3; z++) {
                    BlockPos location = position.above(z);
                    BlockState state = level.getBlockState(location);

                    if ((z == 0 && !state.isAir())
                            || (z > 0 && isAcceptedSoil(state))
                            || !CoreBlockUtil.isBreakableBlock(state, level, location)) {
                        continue;
                    }

                    if (!CoreBlockUtil.isReplaceableBlock(state, level, location)) {
                        CoreBlockUtil.getBlockDrops(level, location)
                                .forEach(farmHousing::addPendingProduce);

                        level.removeBlock(location, false);

                        return trySetSoil(
                                level,
                                farmHousing,
                                location,
                                soil.getResource(),
                                soil.getSoilState());
                    }

                    if (!isManual) {
                        return trySetSoil(
                                level,
                                farmHousing,
                                location,
                                soil.getResource(),
                                soil.getSoilState());
                    }
                }
            }
        }

        return false;
    }

    protected int getDistanceValue(Direction facing, BlockPos posA, BlockPos posB) {
        BlockPos delta = posA.subtract(posB);

        int value = switch (facing.getAxis()) {
            case X -> delta.getX();
            case Y -> delta.getY();
            case Z -> delta.getZ();
        };

        return Math.abs(value);
    }

    // Original layout: 4, 1, 3, 0, 2
    protected boolean isValidPosition(
            FarmDirection direction,
            BlockPos pos,
            BlockPos logicPos,
            int layoutExtent) {

        int distance = getDistanceValue(direction.getFacing(), pos, logicPos);
        return distance % LAYOUT_POSITIONS.length == layoutExtent;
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

    @Override
    public Collection<ICrop> harvest(
            Level level,
            IFarmHousing housing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        BlockPos position = housing.getValidPosition(
                direction, pos, extent, pos.above());

        Collection<ICrop> crops = getHarvestBlocks(level, position);

        housing.increaseExtent(direction, pos, extent);

        return crops;
    }

    private boolean tryPlantingCocoa(
            Level level,
            IFarmHousing farmHousing,
            BlockPos position,
            FarmDirection farmDirection) {

    	BlockPos.MutableBlockPos current = new BlockPos.MutableBlockPos(
    	        position.getX(),
    	        position.getY(),
    	        position.getZ()
    	);

        BlockState blockState = level.getBlockState(current);

        while (isJungleTreeTrunk(blockState)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos candidate = current.relative(direction);

                if (level.hasChunkAt(candidate) && level.isEmptyBlock(candidate)) {
                    return farmHousing.plantGermling(
                            cocoa, level, candidate, farmDirection);
                }
            }

            current.move(Direction.UP);

            if (current.getY() - position.getY() > 1) {
                break;
            }

            blockState = level.getBlockState(current);
        }

        return false;
    }

    private static boolean isJungleTreeTrunk(BlockState blockState) {
        return blockState.is(Blocks.JUNGLE_LOG);
    }

    private Collection<ICrop> getHarvestBlocks(Level level, BlockPos position) {
        Set<BlockPos> seen = new HashSet<>();
        Stack<ICrop> crops = new Stack<>();

        // Determine what type we want to harvest.
        BlockState blockState = level.getBlockState(position);

        ICrop crop = null;

        if (!blockState.is(BlockTags.LOGS)) {
            crop = cocoa.getCropAt(level, position, blockState);

            if (crop == null) {
                return crops;
            }
        }

        if (crop != null) {
            crops.add(crop);
        }

        List<BlockPos> candidates =
                processHarvestBlock(level, crops, seen, position, position);

        List<BlockPos> temp = new ArrayList<>();

        while (!candidates.isEmpty() && crops.size() < 20) {
            for (BlockPos candidate : candidates) {
                temp.addAll(
                        processHarvestBlock(level, crops, seen, position, candidate));
            }

            candidates.clear();
            candidates.addAll(temp);
            temp.clear();
        }

        return crops;
    }

    private List<BlockPos> processHarvestBlock(
            Level level,
            Stack<ICrop> crops,
            Set<BlockPos> seen,
            BlockPos start,
            BlockPos position) {

        List<BlockPos> candidates = new ArrayList<>();

        // Get additional candidates to return.
        for (int i = -1; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    BlockPos candidate = position.offset(i, j, k);

                    if (candidate.equals(position)) {
                        continue;
                    }

                    if (Math.abs(candidate.getX() - start.getX()) > 5) {
                        continue;
                    }

                    if (Math.abs(candidate.getZ() - start.getZ()) > 5) {
                        continue;
                    }

                    if (seen.contains(candidate)) {
                        continue;
                    }

                    if (!level.hasChunkAt(candidate)) {
                        continue;
                    }

                    BlockState candidateState = level.getBlockState(candidate);
                    ICrop crop = cocoa.getCropAt(level, candidate, candidateState);

                    if (crop != null) {
                        crops.push(crop);
                        candidates.add(candidate);
                        seen.add(candidate);
                    } else if (candidateState.is(BlockTags.LOGS)) {
                        candidates.add(candidate);
                        seen.add(candidate);
                    }
                }
            }
        }

        return candidates;
    }
}
