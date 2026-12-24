
package dragonshoard.misc.pump.tile;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.core.SafeTimeTracker;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.fluid.Tank;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.util.AdvancementUtil;
import dragonshoard.core.util.BlockUtil;
import dragonshoard.core.util.FluidUtilBC;
import dragonshoard.registry.BlockEntityReg;
import dragonshoard.registry.BlockReg;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class TilePump extends TileMiner {

    public static final boolean DEBUG_PUMP =
            BCDebugging.shouldDebugComplex("factory.pump");

    private static final Direction[] SEARCH_NORMAL = {
            Direction.UP,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST
    };

    private static final Direction[] SEARCH_GASEOUS = {
            Direction.DOWN,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST
    };

    private static final ResourceLocation ADVANCEMENT_DRAIN_ANY =
            new ResourceLocation("buildcraftfactory", "draining_the_world");

    private static final ResourceLocation ADVANCEMENT_DRAIN_OIL =
            new ResourceLocation("buildcraftfactory", "oil_platform");

    public static final class FluidPath {

        public final BlockPos thisPos;

        @Nullable
        public final FluidPath parent;

        public FluidPath(BlockPos thisPos, @Nullable FluidPath parent) {
            this.thisPos = thisPos;
            this.parent = parent;
        }

        public FluidPath and(BlockPos pos) {
            return new FluidPath(pos, this);
        }
    }

    private final Tank tank =
            new Tank("tank", 16_000, this);

    private boolean queueBuilt;

    private final Map<BlockPos, FluidPath> paths = new HashMap<>();

    @Nullable
    private BlockPos fluidConnection;

    private final Deque<BlockPos> queue = new ArrayDeque<>();

    private boolean isInfiniteWaterSource;

    private final SafeTimeTracker rebuildDelay =
            new SafeTimeTracker(30);

    /** Position just below the bottom of the pump tube. */
    @Nullable
    private BlockPos targetPos;

    public TilePump(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);

        tank.setCanFill(false);
        tankManager.add(tank);

        caps.addCapabilityInstance(
                ForgeCapabilities.FLUID_HANDLER,
                tank,
                EnumPipePart.VALUES
        );
    }

    private void buildQueue() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        queue.clear();
        paths.clear();

        Fluid queueFluid = null;
        isInfiniteWaterSource = false;
        fluidConnection = null;

        Set<BlockPos> checked = new HashSet<>();
        List<BlockPos> nextPositions = new ArrayList<>();

        BlockPos.MutableBlockPos cursor =
                new BlockPos.MutableBlockPos();

        for (int y = worldPosition.getY() - 1;
                y >= serverLevel.getMinBuildHeight();
                y--) {

            if (worldPosition.getY() - y > BCCoreConfig.miningMaxDepth) {
                break;
            }

            cursor.set(worldPosition.getX(), y, worldPosition.getZ());

            Fluid fluid = BlockUtil.getFluidWithFlowing(
                    serverLevel,
                    cursor
            );

            if (fluid != null && fluid != Fluids.EMPTY) {
                queueFluid = fluid;

                BlockPos start = cursor.immutable();

                nextPositions.add(start);
                paths.put(start, new FluidPath(start, null));
                checked.add(start);

                if (BlockUtil.getFluid(serverLevel, start) != null) {
                    queue.add(start);
                }

                fluidConnection = start;
                targetPos = start;
                break;
            }

            BlockState state = serverLevel.getBlockState(cursor);

            if (!state.isAir()
                    && !state.is(BlockReg.TUBE.get())) {
                break;
            }
        }

        if (nextPositions.isEmpty() || queueFluid == null) {
            targetPos = null;
            return;
        }

        buildQueue0(
                serverLevel,
                queueFluid,
                nextPositions,
                checked
        );
    }

    private void buildQueue0(
            ServerLevel world,
            Fluid queueFluid,
            List<BlockPos> nextPositions,
            Set<BlockPos> checked
    ) {
        Direction[] directions =
                queueFluid.getFluidType().isLighterThanAir()
                        ? SEARCH_GASEOUS
                        : SEARCH_NORMAL;

        boolean isWater =
                !BCCoreConfig.pumpsConsumeWater
                        && queueFluid == Fluids.WATER;

        int maxLengthSquared =
                BCCoreConfig.pumpMaxDistance
                        * BCCoreConfig.pumpMaxDistance;

        outer:
        while (!nextPositions.isEmpty()) {
            List<BlockPos> currentPositions =
                    new ArrayList<>(nextPositions);

            nextPositions.clear();

            for (BlockPos position : currentPositions) {
                int count = 0;

                for (Direction direction : directions) {
                    BlockPos offset = position.relative(direction);

                    if (offset.distSqr(targetPos) > maxLengthSquared) {
                        continue;
                    }

                    boolean isNew = checked.add(offset);

                    if (!isNew) {
                        count++;
                        continue;
                    }

                    Fluid fluidAt =
                            BlockUtil.getFluidWithFlowing(world, offset);

                    if (fluidAt != queueFluid) {
                        continue;
                    }

                    FluidPath oldPath = paths.get(position);
                    FluidPath path = new FluidPath(offset, oldPath);

                    paths.put(offset, path);

                    if (BlockUtil.getFluid(world, offset) != null) {
                        queue.add(offset);
                    }

                    nextPositions.add(offset);
                    count++;
                }

                if (isWater && count >= 2) {
                    BlockState below =
                            world.getBlockState(position.below());

                    Fluid fluidBelow =
                            BlockUtil.getFluidWithoutFlowing(below);

                    if (fluidBelow == Fluids.WATER
                            || below.isSolid()) {
                        isInfiniteWaterSource = true;
                        break outer;
                    }
                }
            }
        }
    }

    private boolean canDrain(BlockPos blockPos) {
        Fluid fluid = BlockUtil.getFluid(level, blockPos);

        if (fluid == null) {
            return false;
        }

        Fluid tankFluid = tank.getFluidType();

        return tankFluid == null || fluid == tankFluid;
    }

    private void nextPos() {
        while (!queue.isEmpty()) {
            currentPos = queue.removeLast();

            if (canDrain(currentPos)) {
                updateLength();
                return;
            }
        }

        currentPos = null;
        updateLength();
    }

    @Override
    protected BlockPos getTargetPos() {
        if (queue.isEmpty()) {
            return null;
        }

        return targetPos;
    }

    @Override
    public void tick() {
        if (level == null) {
            return;
        }

        if (!level.isClientSide && !queueBuilt) {
            buildQueue();
            queueBuilt = true;
            nextPos();
        }

        super.tick();

        if (!level.isClientSide) {
            FluidUtilBC.pushFluidAround(level, worldPosition, tank);
        }
    }

    @Override
    protected void mine() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (tank.getFluidAmount() > tank.getCapacity() / 2) {
            return;
        }

        // 10,000 Forge Energy per successful pump operation.
        final int energyRequired = 10_000;

        if (currentPos != null && paths.containsKey(currentPos)) {
            int remaining = energyRequired - progress;

            if (remaining > 0) {
                progress += consumeEnergy(remaining);
            }

            if (progress < energyRequired) {
                return;
            }

            FluidStack drain =
                    BlockUtil.drainBlock(serverLevel, currentPos, false);

            if (drain == null || drain.isEmpty()) {
                if (DEBUG_PUMP) {
                    BCLog.logger.info(
                            "Pump at " + worldPosition
                                    + " could not drain " + currentPos
                    );
                }

                rebuildQueueIfReady();
                return;
            }

            BlockPos invalid =
                    getFirstInvalidPointOnPath(currentPos);

            if (invalid != null) {
                if (DEBUG_PUMP) {
                    BCLog.logger.info(
                            "Pump at " + worldPosition
                                    + " has an invalid fluid path at "
                                    + invalid
                    );
                }

                rebuildQueueIfReady();
                return;
            }

            if (!canDrain(currentPos)) {
                rebuildQueueIfReady();
                return;
            }

            int accepted = tank.fill(
                    drain,
                    IFluidHandler.FluidAction.SIMULATE
            );

            if (accepted < drain.getAmount()) {
                return;
            }

            tank.fill(drain, IFluidHandler.FluidAction.EXECUTE);
            progress = 0;

            isInfiniteWaterSource &=
                    !BCCoreConfig.pumpsConsumeWater;

            if (isInfiniteWaterSource) {
                isInfiniteWaterSource =
                        drain.getFluid() == Fluids.WATER;
            }

            if (getOwner() != null && getOwner().getId() != null) {
                AdvancementUtil.unlockAdvancement(
                        getOwner().getId(),
                        ADVANCEMENT_DRAIN_ANY
                );
            }

            if (!isInfiniteWaterSource) {
                BlockUtil.drainBlock(
                        serverLevel,
                        currentPos,
                        true
                );

                paths.remove(currentPos);
                nextPos();
            }

            setChanged();
            return;
        }

        rebuildQueueIfReady();
    }

    private void rebuildQueueIfReady() {
        if (!rebuildDelay.markTimeIfDelay(level)) {
            return;
        }

        if (DEBUG_PUMP) {
            BCLog.logger.info(
                    "Pump at " + worldPosition
                            + " is rebuilding its fluid search queue."
            );
        }

        buildQueue();
        nextPos();
    }

    @Nullable
    private BlockPos getFirstInvalidPointOnPath(BlockPos from) {
        FluidPath path = paths.get(from);

        if (path == null) {
            return from;
        }

        do {
            Fluid fluid =
                    BlockUtil.getFluidWithFlowing(level, path.thisPos);

            if (fluid == null || fluid == Fluids.EMPTY) {
                return path.thisPos;
            }

            path = path.parent;
        } while (path != null);

        return null;
    }

    public Tank getTank() {
        return tank;
    }

    public boolean isInfiniteWaterSource() {
        return isInfiniteWaterSource;
    }

    public int getQueueSize() {
        return queue.size();
    }

    public void invalidateQueue() {
        queueBuilt = false;
        queue.clear();
        paths.clear();
        currentPos = null;
        targetPos = null;
        setChanged();
    }

    @Override
    protected void saveAdditional(
            net.minecraft.nbt.CompoundTag tag
    ) {
        super.saveAdditional(tag);

        tag.put("pumpTank", tank.serializeNBT());
        tag.putBoolean("queueBuilt", queueBuilt);
        tag.putBoolean("infiniteWater", isInfiniteWaterSource);

        if (currentPos != null) {
            tag.putLong("currentPos", currentPos.asLong());
        }

        if (targetPos != null) {
            tag.putLong("targetPos", targetPos.asLong());
        }

        if (fluidConnection != null) {
            tag.putLong("fluidConnection", fluidConnection.asLong());
        }
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);

        if (tag.contains("pumpTank")) {
            tank.readFromNBT(tag.getCompound("pumpTank"));
        }

        queueBuilt = tag.getBoolean("queueBuilt");
        isInfiniteWaterSource =
                tag.getBoolean("infiniteWater");

        currentPos = tag.contains("currentPos")
                ? BlockPos.of(tag.getLong("currentPos"))
                : null;

        targetPos = tag.contains("targetPos")
                ? BlockPos.of(tag.getLong("targetPos"))
                : null;

        fluidConnection = tag.contains("fluidConnection")
                ? BlockPos.of(tag.getLong("fluidConnection"))
                : null;

        // The search path is reconstructed after loading.
        queueBuilt = false;
        queue.clear();
        paths.clear();
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        super.getDebugInfo(left, right, side);

        left.add("fluid = " + tank.getDebugString());
        left.add("queue size = " + queue.size());
        left.add("infinite water = " + isInfiniteWaterSource);
        left.add("fluid connection = " + fluidConnection);
    }
}
