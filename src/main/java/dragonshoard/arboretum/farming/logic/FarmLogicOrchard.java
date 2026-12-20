
package dragonshoard.arboretum.farming.logic;

import com.google.common.collect.ImmutableList;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.genetics.IFruitBearer;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.farming.logic.crops.CropFruit;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class FarmLogicOrchard extends FarmLogic {

    private final ImmutableList<net.minecraft.world.level.block.Block> traversalBlocks;

    public FarmLogicOrchard(IFarmProperties properties, boolean isManual) {
        super(properties, isManual);

        ImmutableList.Builder<net.minecraft.world.level.block.Block> traversalBlocksBuilder =
                ImmutableList.builder();

        // Optional traversal blocks from other mods were disabled in the original implementation.
        this.traversalBlocks = traversalBlocksBuilder.build();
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
    public boolean isAcceptedResource(ItemStack itemStack) {
        return false;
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

        BlockPos position = housing.getValidPosition(
                direction, pos, extent, pos.above());

        Collection<ICrop> crops = getHarvestBlocks(level, position);

        housing.increaseExtent(direction, pos, extent);

        return crops;
    }

    @Override
    public ItemStack getIconItemStack() {
        return new ItemStack(ModuleCore.getItems().fruits);
    }

    @Override
    public String getUnlocalizedName() {
        return "for.farm.orchard";
    }

    private Collection<ICrop> getHarvestBlocks(Level level, BlockPos position) {
        Set<BlockPos> seen = new HashSet<>();
        Stack<ICrop> crops = new Stack<>();

        if (!level.hasChunkAt(position)) {
            return Collections.emptyList();
        }

        BlockState blockState = level.getBlockState(position);

        if (!isLog(blockState)
                && !isBlockTraversable(blockState, traversalBlocks)
                && !isFruitBearer(level, position, blockState)) {
            return crops;
        }

        List<BlockPos> candidates =
                processHarvestBlock(level, crops, seen, position, position);

        List<BlockPos> temp = new ArrayList<>();

        while (!candidates.isEmpty() && crops.size() < 20) {
            for (BlockPos candidate : candidates) {
                temp.addAll(
                        processHarvestBlock(level, crops, seen, position, candidate)
                );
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

        for (int i = -2; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    BlockPos candidate = position.offset(i, j, k);

                    if (Math.abs(candidate.getX() - start.getX()) > 5) {
                        continue;
                    }

                    if (Math.abs(candidate.getZ() - start.getZ()) > 5) {
                        continue;
                    }

                    if (seen.contains(candidate)) {
                        continue;
                    }

                    if (!level.hasChunkAt(candidate) || level.isEmptyBlock(candidate)) {
                        continue;
                    }

                    BlockState blockState = level.getBlockState(candidate);

                    boolean log = isLog(blockState);
                    boolean traversable = isBlockTraversable(blockState, traversalBlocks);
                    boolean fruitBearer = isFruitBearer(level, candidate, blockState);

                    if (!log && !traversable && !fruitBearer) {
                        continue;
                    }

                    seen.add(candidate);
                    candidates.add(candidate);

                    if (fruitBearer) {
                        ICrop crop = getCropAt(level, candidate);

                        if (crop != null) {
                            crops.push(crop);
                        }
                    }
                }
            }
        }

        return candidates;
    }

    private boolean isFruitBearer(
            Level level,
            BlockPos position,
            BlockState blockState) {

        IFruitBearer tile = CoreBlockEntityUtil.getTile(
                level, position, IFruitBearer.class);

        if (tile != null) {
            return true;
        }

        for (IFarmable farmable : getFarmables()) {
            if (farmable.isSaplingAt(level, position, blockState)) {
                return true;
            }
        }

        return false;
    }

    private static boolean isLog(BlockState blockState) {
        return blockState.is(BlockTags.LOGS);
    }

    private static boolean isBlockTraversable(
            BlockState blockState,
            ImmutableList<net.minecraft.world.level.block.Block> traversalBlocks) {

        net.minecraft.world.level.block.Block candidate = blockState.getBlock();

        for (net.minecraft.world.level.block.Block block : traversalBlocks) {
            if (block == candidate) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    private ICrop getCropAt(Level level, BlockPos position) {
        IFruitBearer fruitBearer = CoreBlockEntityUtil.getTile(
                level, position, IFruitBearer.class);

        if (fruitBearer != null) {
            if (fruitBearer.hasFruit() && fruitBearer.getRipeness() >= 0.9f) {
                return new CropFruit(level, position);
            }
        } else {
            return getCrop(level, position);
        }

        return null;
    }
}
