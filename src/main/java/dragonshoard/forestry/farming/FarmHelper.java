
package dragonshoard.forestry.farming;

import com.google.common.collect.ImmutableSet;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.ICrop;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmListener;
import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.core.utils.TopDownBlockPosComparator;

public class FarmHelper {

    public enum Stage {
        CULTIVATE,
        HARVEST;

        public Stage next() {
            return this == CULTIVATE ? HARVEST : CULTIVATE;
        }
    }

    public static class FarmWorkStatus {
        public boolean didWork = false;
        public boolean hasFarmland = false;
        public boolean hasFertilizer = true;
        public boolean hasLiquid = true;
    }

    private static FarmDirection getLayoutDirection(FarmDirection farmSide) {
        switch (farmSide) {
            case NORTH:
                return FarmDirection.WEST;
            case WEST:
                return FarmDirection.SOUTH;
            case SOUTH:
                return FarmDirection.EAST;
            case EAST:
                return FarmDirection.NORTH;
            default:
                throw new IllegalArgumentException("Invalid farm direction: " + farmSide);
        }
    }

    public static FarmDirection getReversedLayoutDirection(FarmDirection farmSide) {
        switch (farmSide) {
            case NORTH:
                return FarmDirection.EAST;
            case WEST:
                return FarmDirection.NORTH;
            case SOUTH:
                return FarmDirection.WEST;
            case EAST:
                return FarmDirection.SOUTH;
            default:
                throw new IllegalArgumentException("Invalid farm direction: " + farmSide);
        }
    }

    public static final ImmutableSet<Block> bricks = ImmutableSet.of(
            Blocks.BRICKS,
            Blocks.STONE_BRICKS,
            Blocks.SANDSTONE,
            Blocks.NETHER_BRICKS,
            Blocks.QUARTZ_BLOCK
    );

    private static FarmDirection getOpposite(FarmDirection farmDirection) {
        Direction opposite = farmDirection.getFacing().getOpposite();
        return FarmDirection.getFarmDirection(opposite);
    }

    /**
     * @return The corner of the farm for the given side and layout.
     */
    private static BlockPos getFarmMultiblockCorner(
            BlockPos start,
            FarmDirection farmSide,
            FarmDirection layoutDirection,
            BlockPos minFarmCoord,
            BlockPos maxFarmCoord) {

        BlockPos edge = getFarmMultiblockEdge(
                start, farmSide, maxFarmCoord, minFarmCoord);

        return getFarmMultiblockEdge(
                edge, getOpposite(layoutDirection), maxFarmCoord, minFarmCoord);
    }

    /**
     * @return The edge of the farm for the given starting point and direction.
     */
    private static BlockPos getFarmMultiblockEdge(
            BlockPos start,
            FarmDirection direction,
            BlockPos maxFarmCoord,
            BlockPos minFarmCoord) {

        switch (direction) {
            case NORTH:
                return new BlockPos(start.getX(), start.getY(), minFarmCoord.getZ());
            case EAST:
                return new BlockPos(maxFarmCoord.getX(), start.getY(), start.getZ());
            case SOUTH:
                return new BlockPos(start.getX(), start.getY(), maxFarmCoord.getZ());
            case WEST:
                return new BlockPos(minFarmCoord.getX(), start.getY(), start.getZ());
            default:
                throw new IllegalArgumentException("Invalid farm direction: " + direction);
        }
    }

    public static void createTargets(
            Level level,
            IFarmHousing farmHousing,
            Map<FarmDirection, List<FarmTarget>> targets,
            BlockPos targetStart,
            int allowedExtent,
            int farmSizeNorthSouth,
            int farmSizeEastWest,
            BlockPos minFarmCoord,
            BlockPos maxFarmCoord) {

        for (FarmDirection farmSide : FarmDirection.values()) {
            int farmWidth;

            if (farmSide == FarmDirection.NORTH || farmSide == FarmDirection.SOUTH) {
                farmWidth = farmSizeEastWest;
            } else {
                farmWidth = farmSizeNorthSouth;
            }

            // Targets extend sideways in a pinwheel pattern around the farm.
            final int targetMaxLimit = allowedExtent + farmWidth;

            FarmDirection layoutDirection = getLayoutDirection(farmSide);

            List<FarmTarget> farmSideTargets = new ArrayList<>();
            targets.put(farmSide, farmSideTargets);

            BlockPos targetLocation = getFarmMultiblockCorner(
                    targetStart,
                    farmSide,
                    layoutDirection,
                    minFarmCoord,
                    maxFarmCoord);

            BlockPos firstLocation = targetLocation.relative(farmSide.getFacing());
            BlockPos firstGroundPosition = getGroundPosition(level, farmHousing, firstLocation);

            if (firstGroundPosition != null) {
                int groundHeight = firstGroundPosition.getY();

                for (int i = 0; i < allowedExtent; i++) {
                    targetLocation = targetLocation.relative(farmSide.getFacing());

                    BlockPos groundLocation = new BlockPos(
                            targetLocation.getX(),
                            groundHeight,
                            targetLocation.getZ());

                    if (!level.hasChunkAt(groundLocation)
                            || !farmHousing.isValidPlatform(level, groundLocation)) {
                        break;
                    }

                    int targetLimit = targetMaxLimit;
                    if (!farmHousing.isSquare()) {
                        targetLimit = targetMaxLimit - i - 1;
                    }

                    FarmTarget target = new FarmTarget(
                            targetLocation,
                            layoutDirection,
                            targetLimit);

                    farmSideTargets.add(target);
                }
            }
        }
    }

    @Nullable
    private static BlockPos getGroundPosition(
            Level level,
            IFarmHousing farmHousing,
            BlockPos targetPosition) {

        if (!level.hasChunkAt(targetPosition)) {
            return null;
        }

        for (int yOffset = 2; yOffset > -4; yOffset--) {
            BlockPos position = targetPosition.offset(0, yOffset, 0);

            if (level.hasChunkAt(position)
                    && farmHousing.isValidPlatform(level, position)) {
                return position;
            }
        }

        return null;
    }

    public static boolean isCycleCanceledByListeners(
            IFarmLogic logic,
            FarmDirection direction,
            Iterable<IFarmListener> farmListeners) {

        for (IFarmListener listener : farmListeners) {
            if (listener.cancelTask(logic, direction)) {
                return true;
            }
        }

        return false;
    }

    public static void setExtents(
            Level level,
            IFarmHousing farmHousing,
            Map<FarmDirection, List<FarmTarget>> targets) {

        for (List<FarmTarget> targetsList : targets.values()) {
            if (!targetsList.isEmpty()) {
                BlockPos groundPosition = getGroundPosition(
                        level,
                        farmHousing,
                        targetsList.get(0).getStart());

                for (FarmTarget target : targetsList) {
                    target.setExtentAndYOffset(level, groundPosition, farmHousing);
                }
            }
        }
    }

    public static boolean cultivateTarget(
            Level level,
            IFarmHousing farmHousing,
            FarmTarget target,
            IFarmLogic logic,
            Iterable<IFarmListener> farmListeners) {

        BlockPos targetPosition = target.getStart().offset(
                0, target.getYOffset(), 0);

        if (logic.cultivate(
                level,
                farmHousing,
                targetPosition,
                target.getDirection(),
                target.getExtent())) {

            for (IFarmListener listener : farmListeners) {
                listener.hasCultivated(
                        logic,
                        targetPosition,
                        target.getDirection(),
                        target.getExtent());
            }

            return true;
        }

        return false;
    }

    public static Collection<ICrop> harvestTargets(
            Level level,
            IFarmHousing housing,
            List<FarmTarget> farmTargets,
            IFarmLogic logic,
            Iterable<IFarmListener> farmListeners) {

        for (FarmTarget target : farmTargets) {
            Collection<ICrop> harvested = harvestTarget(
                    level, housing, target, logic, farmListeners);

            if (!harvested.isEmpty()) {
                return harvested;
            }
        }

        return Collections.emptyList();
    }

    public static Collection<ICrop> harvestTarget(
            Level level,
            IFarmHousing housing,
            FarmTarget target,
            IFarmLogic logic,
            Iterable<IFarmListener> farmListeners) {

        BlockPos pos = target.getStart().offset(0, target.getYOffset(), 0);

        Collection<ICrop> harvested = logic.harvest(
                level,
                housing,
                pos,
                target.getDirection(),
                target.getExtent());

        if (!harvested.isEmpty()) {
            for (IFarmListener listener : farmListeners) {
                listener.hasScheduledHarvest(
                        harvested,
                        logic,
                        pos,
                        target.getDirection(),
                        target.getExtent());
            }
        }

        return harvested;
    }

    public static class TopDownICropComparator implements Comparator<ICrop> {
        public static final TopDownICropComparator INSTANCE =
                new TopDownICropComparator();

        private TopDownICropComparator() {
        }

        @Override
        public int compare(ICrop first, ICrop second) {
            return TopDownBlockPosComparator.INSTANCE.compare(
                    first.getPosition(),
                    second.getPosition());
        }
    }
}
