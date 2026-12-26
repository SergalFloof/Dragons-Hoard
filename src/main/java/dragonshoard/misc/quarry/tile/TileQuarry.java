package dragonshoard.misc.quarry.tile;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.core.chunkload.ChunkLoaderManager;
import dragonshoard.core.chunkload.IChunkLoadingTile;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.util.BlockUtil;
import dragonshoard.core.util.InventoryUtil;
import dragonshoard.core.util.data.AxisOrder;
import dragonshoard.core.util.data.Box;
import dragonshoard.core.util.data.BoxIterator;
import dragonshoard.core.util.data.EnumAxisOrder;
import dragonshoard.misc.quarry.power.QuarryPower;
import dragonshoard.registry.BlockEntityReg;
import dragonshoard.registry.BlockReg;

import com.mojang.authlib.GameProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public class TileQuarry extends TileBC_Neptune
        implements IDebuggable, IChunkLoadingTile {

    public static final boolean DEBUG_QUARRY =
            BCDebugging.shouldDebugLog("builders.quarry");

    private static final int FRAME_MIN_HEIGHT = 4;
    private static final int FRAME_SCAN_PER_TICK = 10;
    private static final int FRAME_SCAN_INITIAL_PER_TICK = 500;
    private static final int TASKS_PER_TICK = 8;

    private static final String NBT_MINING_BOX = "box";
    private static final String NBT_FRAME_BOX = "frame";
    private static final String NBT_ITERATOR = "boxIterator";
    private static final String NBT_POWER = "quarryPower";
    private static final String NBT_TASK_ID = "currentTaskId";
    private static final String NBT_TASK_DATA = "currentTaskData";
    private static final String NBT_DRILL_POS = "drillPos";

    private final QuarryPower quarryPower =
            new QuarryPower(this::setChanged);

    private final IEnergyStorage externalEnergy =
            quarryPower.getExternalStorage();

    private LazyOptional<IEnergyStorage> energyCapability =
            LazyOptional.of(() -> externalEnergy);

    public final Box frameBox = new Box();

    private final Box miningBox = new Box();

    private BoxIterator boxIterator;

    public final List<BlockPos> framePoses = new ArrayList<>();

    private int frameBoxPosesCount;

    private final LinkedList<BlockPos> toCheck =
            new LinkedList<>();

    private final Set<BlockPos> firstCheckedPoses =
            new HashSet<>();

    private boolean firstChecked;

    private final Set<BlockPos> frameBreakBlockPoses =
            new TreeSet<>(
                    Comparator.comparingDouble(
                            pos -> pos.distSqr(worldPosition)
                    )
            );

    private final Set<BlockPos> framePlaceFramePoses =
            new HashSet<>();

    @Nullable
    public Task currentTask;

    @Nullable
    public Vec3 drillPos;

    @Nullable
    public Vec3 clientDrillPos;

    @Nullable
    public Vec3 prevClientDrillPos;

    private int debugPowerRate;

    private double blockPercentSoFar;

    private double moveDistanceSoFar;

    private List<AABB> collisionBoxes = List.of();

    @Nullable
    private Vec3 collisionDrillPos;

    public TileQuarry(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);

        caps.addCapabilityInstance(
                ForgeCapabilities.ENERGY,
                externalEnergy,
                EnumPipePart.VALUES
        );
    }

    // ---------------------------------------------------------------------
    // Power
    // ---------------------------------------------------------------------

    public QuarryPower getQuarryPower() {
        return quarryPower;
    }

    public int getEnergyStored() {
        return quarryPower.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return quarryPower.getMaxEnergyStored();
    }

    public float getPowerFillPercentage() {
        return quarryPower.getPowerFillPercentage();
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction side
    ) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        energyCapability = LazyOptional.of(() -> externalEnergy);
    }

    // ---------------------------------------------------------------------
    // Box and frame setup
    // ---------------------------------------------------------------------

    private BoxIterator createBoxIterator() {
        long x = worldPosition.getX();
        long y = worldPosition.getY();
        long z = worldPosition.getZ();

        long seed = (x & 0xFFFFL)
                | ((y & 0xFFFFL) << 16)
                | ((z & 0xFFFFL) << 32);

        Random random = new Random(seed);

        EnumAxisOrder order = random.nextBoolean()
                ? EnumAxisOrder.XZY
                : EnumAxisOrder.ZXY;

        AxisOrder.Inversion inversion =
                AxisOrder.Inversion.getFor(
                        random.nextBoolean(),
                        random.nextBoolean(),
                        false
                );

        return new BoxIterator(
                miningBox,
                AxisOrder.getFor(order, inversion),
                true
        );
    }

    private List<BlockPos> getFramePositions() {
        Set<BlockPos> visited = new HashSet<>();

        List<BlockPos> result = new ArrayList<>();

        List<BlockPos> open = new ArrayList<>();
        List<BlockPos> next = new ArrayList<>();

        open.add(worldPosition);

        Direction[] directions = Direction.values();

        int maxIterations = Math.max(
                1,
                frameBox.getBlocksOnEdgeCount()
        );

        int iterations = 0;

        do {
            for (BlockPos current : open) {
                for (Direction direction : directions) {
                    BlockPos candidate =
                            current.relative(direction);

                    if (frameBox.isOnEdge(candidate)
                            && visited.add(candidate)) {
                        next.add(candidate);
                        result.add(candidate);
                    }
                }
            }

            open.clear();

            List<BlockPos> swap = open;
            open = next;
            next = swap;

            java.util.Collections.shuffle(open);

            if (++iterations >= maxIterations
                    && !open.isEmpty()) {
                throw new IllegalStateException(
                        "Failed to generate quarry frame positions at "
                                + worldPosition
                );
            }
        } while (!open.isEmpty());

        if (result.isEmpty()) {
            throw new IllegalStateException(
                    "Quarry frame does not surround its block at "
                            + worldPosition
            );
        }

        return result;
    }

    private boolean shouldBeFrame(BlockPos pos) {
        return frameBox.isOnEdge(pos);
    }

    /**
     * Called by the quarry block after placement.
     */
    public void initializeFrame(
            @Nullable BlockPos requestedMin,
            @Nullable BlockPos requestedMax,
            Direction facing
    ) {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockPos min = requestedMin;
        BlockPos max = requestedMax;

        BCLog.logger.info(
                "[quarry.init] initializeFrame at {}: requestedMin={}, requestedMax={}, facing={}.",
                worldPosition,
                requestedMin,
                requestedMax,
                facing
        );

        if (min == null || max == null) {
            switch (facing.getOpposite()) {
                case EAST -> {
                    min = worldPosition.offset(1, 0, -5);
                    max = worldPosition.offset(11, 4, 5);
                }
                case WEST -> {
                    min = worldPosition.offset(-11, 0, -5);
                    max = worldPosition.offset(-1, 4, 5);
                }
                case SOUTH -> {
                    min = worldPosition.offset(-5, 0, 1);
                    max = worldPosition.offset(5, 4, 11);
                }
                case NORTH -> {
                    min = worldPosition.offset(-5, 0, -11);
                    max = worldPosition.offset(5, 4, -1);
                }
                default -> {
                    min = worldPosition.offset(1, 0, -5);
                    max = worldPosition.offset(11, 4, 5);
                }
            }
        }

        if (max.getY() - min.getY() < FRAME_MIN_HEIGHT) {
            max = new BlockPos(
                    max.getX(),
                    min.getY() + FRAME_MIN_HEIGHT,
                    max.getZ()
            );
        }

        if (level.isOutsideBuildHeight(max)) {
            int distance = max.getY() - min.getY();

            min = min.below(distance);
            max = max.below(distance);
        }

        frameBox.reset();
        frameBox.setMin(min);
        frameBox.setMax(max);

        int minY = max.getY() - 1 - 256;

        minY = Math.max(minY, level.getMinBuildHeight());

        miningBox.reset();

        miningBox.setMin(
                new BlockPos(
                        min.getX() + 1,
                        minY,
                        min.getZ() + 1
                )
        );

        miningBox.setMax(
                new BlockPos(
                        max.getX() - 1,
                        max.getY() - 1,
                        max.getZ() - 1
                )
        );

        BCLog.logger.info(
                "[quarry.init] Final bounds at {}: frameMin={}, frameMax={}, miningMin={}, miningMax={}.",
                worldPosition,
                frameBox.min(),
                frameBox.max(),
                miningBox.min(),
                miningBox.max()
        );

        boxIterator = null;
        drillPos = null;

        updatePoses();

        setChanged();
        syncBlock();
    }

    private void updatePoses() {
        if (level == null || level.isClientSide) {
            return;
        }

        framePoses.clear();
        frameBoxPosesCount = 0;

        toCheck.clear();
        firstCheckedPoses.clear();

        firstChecked = false;

        frameBreakBlockPoses.clear();
        framePlaceFramePoses.clear();

        if (!frameBox.isInitialized()
                || !miningBox.isInitialized()) {
            return;
        }

        List<BlockPos> positions =
                frameBox.getBlocksInArea();

        positions.sort(
                Comparator.comparingDouble(
                        pos -> pos.distSqr(worldPosition)
                )
        );

        frameBoxPosesCount = positions.size();

        toCheck.addAll(positions);

        framePoses.addAll(getFramePositions());

        ChunkLoaderManager.loadChunksForTile(this);
    }

    // ---------------------------------------------------------------------
    // Block checks
    // ---------------------------------------------------------------------

    private boolean canMine(BlockPos pos) {
        if (level == null || !level.hasChunkAt(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);

        if (state.isAir()) {
            return false;
        }

        float hardness = state.getDestroySpeed(level, pos);

        return hardness >= 0.0F;
    }

    private boolean canMoveThrough(BlockPos pos) {
        if (level == null || !level.hasChunkAt(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);

        return state.isAir() || !state.getFluidState().isEmpty();
    }

    private boolean canMoveDownTo(BlockPos pos) {
        for (int y = miningBox.max().getY();
                y > pos.getY();
                y--) {
            BlockPos check = new BlockPos(
                    pos.getX(),
                    y,
                    pos.getZ()
            );

            if (!canMoveThrough(check)) {
                return false;
            }
        }

        return true;
    }

    private boolean canIgnoreInFrameBox(BlockPos pos) {
        if (level == null || !level.hasChunkAt(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);

        return !state.isAir()
                && state.getFluidState().isEmpty();
    }

    private void check(BlockPos pos) {
        frameBreakBlockPoses.remove(pos);
        framePlaceFramePoses.remove(pos);

        if (shouldBeFrame(pos)) {
            if (!isFrameBlock(level.getBlockState(pos))) {
                if (canIgnoreInFrameBox(pos)) {
                    frameBreakBlockPoses.add(pos);
                } else {
                    framePlaceFramePoses.add(pos);
                }
            }
        } else if (canIgnoreInFrameBox(pos)) {
            frameBreakBlockPoses.add(pos);
        }

        if (!firstChecked) {
            firstCheckedPoses.add(pos);

            if (firstCheckedPoses.size() >= frameBoxPosesCount) {
                firstChecked = true;
            }
        }
    }

    private boolean isFrameBlock(BlockState state) {
        return state.is(BlockReg.QUARRY_FRAME.get());
    }

    // ---------------------------------------------------------------------
    // Chunk loading
    // ---------------------------------------------------------------------

    @Override
    public IChunkLoadingTile.LoadType getLoadType() {
        return IChunkLoadingTile.LoadType.HARD;
    }

    @Override
    public Set<ChunkPos> getChunksToLoad() {
        Set<ChunkPos> chunks = new HashSet<>();

        if (!frameBox.isInitialized()) {
            return chunks;
        }

        ChunkPos min = new ChunkPos(frameBox.min());
        ChunkPos max = new ChunkPos(frameBox.max());

        for (int x = min.x; x <= max.x; x++) {
            for (int z = min.z; z <= max.z; z++) {
                chunks.add(new ChunkPos(x, z));
            }
        }

        return chunks;
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level != null && !level.isClientSide) {
            updatePoses();
        }
    }

    @Override
    public void onRemove() {
        if (level != null && !level.isClientSide) {
            ChunkLoaderManager.releaseChunksFor(this);
            removeFrameBlocks();
        }

        super.onRemove();
    }

    private void removeFrameBlocks() {
        if (level == null || level.isClientSide) {
            return;
        }

        for (BlockPos pos : framePoses) {
            if (isFrameBlock(level.getBlockState(pos))) {
                level.removeBlock(pos, false);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Main tick
    // ---------------------------------------------------------------------

    public void tick() {
        if (level == null) {
            return;
        }

        if (drillPos == null) {
            collisionBoxes = List.of();
            collisionDrillPos = null;
        }

        if (level.isClientSide) {
            prevClientDrillPos = clientDrillPos;
            clientDrillPos = drillPos;

            if (currentTask != null) {
                currentTask.clientTick();
            }

            return;
        }

        if (!frameBox.isInitialized()
                || !miningBox.isInitialized()) {
            return;
        }

        if (!toCheck.isEmpty()) {
            int scanCount = firstChecked
                    ? FRAME_SCAN_PER_TICK
                    : FRAME_SCAN_INITIAL_PER_TICK;

            for (int i = 0; i < scanCount; i++) {
                BlockPos pos = toCheck.pollFirst();

                if (pos == null) {
                    break;
                }

                check(pos);
                toCheck.addLast(pos);
            }
        }

        if (!firstChecked) {
            return;
        }

        quarryPower.beginTick();

        blockPercentSoFar = 0;
        moveDistanceSoFar = 0;
        debugPowerRate = 0;

        int chunkCost = quarryPower.getChunkLoadingCost(
                getChunksToLoad().size()
        );

        if (!quarryPower.payChunkLoadingUpkeep(
                getChunksToLoad().size()
        )) {
            debugPowerRate = chunkCost;
            return;
        }

        boolean sendUpdate = false;

        for (int i = 0; i < TASKS_PER_TICK; i++) {
            if (currentTask != null) {
                int required =
                        currentTask.getRequiredPowerThisTick();

                if (required > 0) {
                    int supplied =
                            quarryPower.consumeWork(required);

                    debugPowerRate += supplied;

                    if (supplied > 0) {
                        boolean finished =
                                currentTask.addPower(supplied);

                        sendUpdate = true;

                        if (finished) {
                            currentTask = null;
                        } else {
                            break;
                        }
                    } else {
                        break;
                    }
                } else if (currentTask.getTarget()
                        <= currentTask.power) {
                    currentTask = null;
                } else {
                    break;
                }
            }

            if (!frameBreakBlockPoses.isEmpty()) {
                BlockPos pos =
                        frameBreakBlockPoses.iterator().next();

                if (canMine(pos)) {
                    drillPos = null;
                    currentTask = new TaskBreakBlock(pos);
                    sendUpdate = true;
                }

                check(pos);
                continue;
            }

            if (!framePlaceFramePoses.isEmpty()) {
                for (BlockPos pos : framePoses) {
                    if (!framePlaceFramePoses.contains(pos)) {
                        continue;
                    }

                    check(pos);

                    if (!framePlaceFramePoses.contains(pos)) {
                        continue;
                    }

                    drillPos = null;
                    currentTask = new TaskAddFrame(pos);
                    sendUpdate = true;
                    break;
                }

                if (currentTask != null) {
                    continue;
                }
            }

            if (boxIterator == null || drillPos == null) {
                boxIterator = createBoxIterator();

                while (boxIterator.hasNext()) {
                    BlockPos candidate = boxIterator.getCurrent();

                    if (!canMoveThrough(candidate)
                            && canMine(candidate)
                            && canMoveDownTo(candidate)) {
                        break;
                    }

                    boxIterator.advance();
                }

                drillPos = Vec3.atCenterOf(
                        miningBox.closestInsideTo(worldPosition)
                );
            }

            if (boxIterator == null || !boxIterator.hasNext()) {
                continue;
            }

            while (boxIterator.hasNext()) {
                BlockPos candidate = boxIterator.getCurrent();

                if (!canMoveThrough(candidate)
                        && canMine(candidate)
                        && canMoveDownTo(candidate)) {
                    break;
                }

                boxIterator.advance();
            }

            if (!boxIterator.hasNext()) {
                continue;
            }

            BlockPos target = boxIterator.getCurrent();
            Vec3 targetVector = Vec3.atCenterOf(target);

            if (drillPos.distanceToSqr(targetVector) >= 1.0D) {
                currentTask = new TaskMoveDrill(
                        drillPos,
                        targetVector
                );

                sendUpdate = true;
            } else if (canMine(target)) {
                currentTask = new TaskBreakBlock(target);
                sendUpdate = true;
            }
        }

        if (sendUpdate) {
            setChanged();
            syncBlock();
        }
    }

    // ---------------------------------------------------------------------
    // Collision boxes
    // ---------------------------------------------------------------------

    public List<AABB> getCollisionBoxes() {
        if (drillPos == null
                || drillPos.equals(collisionDrillPos)
                || !frameBox.isInitialized()) {
            return collisionBoxes;
        }

        Vec3 max = Vec3.atCenterOf(frameBox.max());

        Vec3 min = new Vec3(
                frameBox.min().getX() + 0.5D,
                max.y,
                frameBox.min().getZ() + 0.5D
        );

        double x = drillPos.x + 0.5D;
        double z = drillPos.z + 0.5D;

        collisionBoxes = List.of(
                makeBeam(
                        new Vec3(x, min.y, min.z),
                        new Vec3(x, max.y, max.z)
                ),
                makeBeam(
                        new Vec3(min.x, min.y, z),
                        new Vec3(max.x, max.y, z)
                ),
                makeBeam(
                        new Vec3(x, drillPos.y, z),
                        new Vec3(x, max.y, z)
                )
        );

        collisionDrillPos = drillPos;

        return collisionBoxes;
    }

    private AABB makeBeam(Vec3 start, Vec3 end) {
        return new AABB(
                Math.min(start.x, end.x) - 0.125D,
                Math.min(start.y, end.y) - 0.125D,
                Math.min(start.z, end.z) - 0.125D,
                Math.max(start.x, end.x) + 0.125D,
                Math.max(start.y, end.y) + 0.125D,
                Math.max(start.z, end.z) + 0.125D
        );
    }

    // ---------------------------------------------------------------------
    // Persistence and synchronization
    // ---------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put(NBT_MINING_BOX, miningBox.writeToNBT());
        tag.put(NBT_FRAME_BOX, frameBox.writeToNBT());

        if (boxIterator != null) {
            tag.put(NBT_ITERATOR, boxIterator.writeToNbt());
        }

        quarryPower.save(tag, NBT_POWER);

        if (currentTask != null) {
            tag.putByte(
                    NBT_TASK_ID,
                    (byte) getTaskType(currentTask).ordinal()
            );

            tag.put(NBT_TASK_DATA, currentTask.serializeNBT());
        }

        if (drillPos != null) {
            tag.putDouble("drillX", drillPos.x);
            tag.putDouble("drillY", drillPos.y);
            tag.putDouble("drillZ", drillPos.z);
        }

        tag.putBoolean("firstChecked", firstChecked);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        miningBox.initialize(tag.getCompound(NBT_MINING_BOX));
        frameBox.initialize(tag.getCompound(NBT_FRAME_BOX));

        if (tag.contains(NBT_ITERATOR)) {
            boxIterator = BoxIterator.readFromNbt(
                    tag.getCompound(NBT_ITERATOR)
            );
        } else {
            boxIterator = null;
        }

        quarryPower.load(tag, NBT_POWER);

        if (tag.contains(NBT_TASK_ID)
                && tag.contains(NBT_TASK_DATA)) {
            int taskId = tag.getByte(NBT_TASK_ID);

            if (taskId >= 0 && taskId < EnumTaskType.values().length) {
                currentTask = EnumTaskType.values()[taskId]
                        .supplier.apply(this);

                currentTask.readFromNBT(
                        tag.getCompound(NBT_TASK_DATA)
                );
            }
        } else {
            currentTask = null;
        }

        if (tag.contains("drillX")) {
            drillPos = new Vec3(
                    tag.getDouble("drillX"),
                    tag.getDouble("drillY"),
                    tag.getDouble("drillZ")
            );
        } else {
            drillPos = null;
        }

        firstChecked = tag.getBoolean("firstChecked");

        if (drillPos != null
                && drillPos.distanceToSqr(
                        Vec3.atCenterOf(worldPosition)
                ) > 1024.0D * 1024.0D) {
            drillPos = null;
        }

        validateBoxes();
    }

    private void validateBoxes() {
        if (!frameBox.isInitialized()
                || !miningBox.isInitialized()) {
            frameBox.reset();
            miningBox.reset();
            drillPos = null;
            return;
        }

        BlockPos frameMin = frameBox.min();
        BlockPos frameMax = frameBox.max();

        BlockPos mineMin = miningBox.min();
        BlockPos mineMax = miningBox.max();

        boolean valid =
                frameMin.getX() + 1 == mineMin.getX()
                && frameMax.getX() - 1 == mineMax.getX()
                && frameMin.getZ() + 1 == mineMin.getZ()
                && frameMax.getZ() - 1 == mineMax.getZ()
                && frameMax.getY() - 1 == mineMax.getY()
                && frameMin.getY() >= mineMin.getY();

        if (!valid) {
            frameBox.reset();
            miningBox.reset();
            drillPos = null;
            boxIterator = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();

        tag.put(NBT_MINING_BOX, miningBox.writeToNBT());
        tag.put(NBT_FRAME_BOX, frameBox.writeToNBT());

        if (drillPos != null) {
            tag.putDouble("drillX", drillPos.x);
            tag.putDouble("drillY", drillPos.y);
            tag.putDouble("drillZ", drillPos.z);
        }

        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);

        miningBox.initialize(tag.getCompound(NBT_MINING_BOX));
        frameBox.initialize(tag.getCompound(NBT_FRAME_BOX));

        if (tag.contains("drillX")) {
            drillPos = new Vec3(
                    tag.getDouble("drillX"),
                    tag.getDouble("drillY"),
                    tag.getDouble("drillZ")
            );
        } else {
            drillPos = null;
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void syncBlock() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockState state = getBlockState();

        level.sendBlockUpdated(
                worldPosition,
                state,
                state,
                3
        );
    }

    // ---------------------------------------------------------------------
    // Debugging
    // ---------------------------------------------------------------------

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        left.add("energy = " + quarryPower.getEnergyStored()
                + " / " + quarryPower.getMaxEnergyStored());

        left.add("work this tick = "
                + quarryPower.getWorkUsedThisTick());

        left.add("power rate = " + debugPowerRate);

        left.add("frameBox:");
        left.add(" - min = " + frameBox.min());
        left.add(" - max = " + frameBox.max());

        left.add("miningBox:");
        left.add(" - min = " + miningBox.min());
        left.add(" - max = " + miningBox.max());

        left.add("firstCheckedPoses = "
                + firstCheckedPoses.size());

        left.add("frameBoxPosesCount = "
                + frameBoxPosesCount);

        left.add("firstChecked = " + firstChecked);

        left.add("iterator = "
                + (boxIterator == null
                        ? "null"
                        : boxIterator.getCurrent()));

        if (currentTask != null) {
            left.add("task = "
                    + currentTask.getClass().getSimpleName());

            left.add("task power = " + currentTask.power);

            left.add("task target = "
                    + currentTask.getTarget());
        } else {
            left.add("task = null");
        }

        left.add("drill = " + drillPos);
    }

    // ---------------------------------------------------------------------
    // Task management
    // ---------------------------------------------------------------------

    private enum EnumTaskType {
        BREAK_BLOCK(
                TaskBreakBlock.class,
                quarry -> quarry.new TaskBreakBlock()
        ),
        ADD_FRAME(
                TaskAddFrame.class,
                quarry -> quarry.new TaskAddFrame()
        ),
        MOVE_DRILL(
                TaskMoveDrill.class,
                quarry -> quarry.new TaskMoveDrill()
        );

        private final Class<? extends Task> clazz;

        private final Function<TileQuarry, Task> supplier;

        EnumTaskType(
                Class<? extends Task> clazz,
                Function<TileQuarry, Task> supplier
        ) {
            this.clazz = clazz;
            this.supplier = supplier;
        }
    }

    private EnumTaskType getTaskType(Task task) {
        return Arrays.stream(EnumTaskType.values())
                .filter(type -> type.clazz.isInstance(task))
                .findFirst()
                .orElseThrow();
    }

    public abstract class Task {
        public int power;

        public int clientPower;

        public int prevClientPower;

        CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("power", power);
            return tag;
        }

        void readFromNBT(CompoundTag tag) {
            power = Math.max(0, tag.getInt("power"));
        }

        void clientTick() {
            prevClientPower = clientPower;
            clientPower = power;
        }

        public abstract int getTarget();

        public int getRequiredPowerThisTick() {
            return Math.max(0, getTarget() - power);
        }

        protected abstract boolean onReceivePower(
                int added,
                int target
        );

        protected abstract boolean finish(
                int added,
                int target
        );

        final boolean addPower(int added) {
            if (added <= 0) {
                return false;
            }

            power = Math.min(
                    Integer.MAX_VALUE,
                    power + added
            );

            int target = getTarget();

            if (power >= target) {
                return finish(added, target);
            }

            return onReceivePower(added, target);
        }
    }

    // ---------------------------------------------------------------------
    // Block breaking task
    // ---------------------------------------------------------------------

    public class TaskBreakBlock extends Task {
        public BlockPos breakPos = BlockPos.ZERO;

        TaskBreakBlock() {
        }

        TaskBreakBlock(BlockPos pos) {
            breakPos = pos;
        }

        @Override
        CompoundTag serializeNBT() {
            CompoundTag tag = super.serializeNBT();
            tag.putLong("breakPos", breakPos.asLong());
            return tag;
        }

        @Override
        void readFromNBT(CompoundTag tag) {
            super.readFromNBT(tag);

            if (tag.contains("breakPos")) {
                breakPos = BlockPos.of(tag.getLong("breakPos"));
            } else {
                currentTask = null;
            }
        }

        @Override
        public int getTarget() {
            if (level == null || !level.hasChunkAt(breakPos)) {
                return 0;
            }

            float hardness = level.getBlockState(breakPos)
                    .getDestroySpeed(level, breakPos);

            return quarryPower.getBlockBreakCost(hardness);
        }

        @Override
        public int getRequiredPowerThisTick() {
            int required = super.getRequiredPowerThisTick();

            if (required <= 0) {
                return 0;
            }

            return required;
        }

        @Override
        protected boolean onReceivePower(
                int added,
                int target
        ) {
            blockPercentSoFar += added / (double) Math.max(1, target);

            if (level == null || level.isClientSide) {
                return false;
            }

            if (!level.getBlockState(breakPos).isAir()) {
                int progress = (int) (
                        power * 9.0D / Math.max(1, target)
                );

                level.destroyBlockProgress(
                        breakPos.hashCode(),
                        breakPos,
                        Math.min(9, progress)
                );

                return false;
            }

            return true;
        }

        @Override
        protected boolean finish(
                int added,
                int target
        ) {
            blockPercentSoFar += added / (double) Math.max(1, target);

            if (!(level instanceof ServerLevel serverLevel)) {
                return true;
            }

            if (!canMine(breakPos)) {
                return true;
            }

            serverLevel.destroyBlockProgress(
                    breakPos.hashCode(),
                    breakPos,
                    -1
            );

            Optional<List<ItemStack>> drops =
                    BlockUtil.breakBlockAndGetDrops(
                            serverLevel,
                            breakPos,
                            new ItemStack(Items.DIAMOND_PICKAXE),
                            getOwner(),
                            true
                    );

            if (drops.isPresent() && drillPos != null) {
                for (ItemStack stack : drops.get()) {
                    InventoryUtil.addToBestAcceptor(
                            serverLevel,
                            worldPosition,
                            null,
                            stack
                    );
                }
            }

            check(breakPos);

            return drops.isPresent();
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof TileQuarry.TaskBreakBlock other
                    && breakPos.equals(other.breakPos);
        }
    }

    // ---------------------------------------------------------------------
    // Frame placement task
    // ---------------------------------------------------------------------

    public class TaskAddFrame extends Task {
        public BlockPos framePos = BlockPos.ZERO;

        TaskAddFrame() {
        }

        TaskAddFrame(BlockPos pos) {
            framePos = pos;
        }

        @Override
        CompoundTag serializeNBT() {
            CompoundTag tag = super.serializeNBT();
            tag.putLong("framePos", framePos.asLong());
            return tag;
        }

        @Override
        void readFromNBT(CompoundTag tag) {
            super.readFromNBT(tag);

            if (tag.contains("framePos")) {
                framePos = BlockPos.of(tag.getLong("framePos"));
            } else {
                currentTask = null;
            }
        }

        @Override
        public int getTarget() {
            return quarryPower.getFrameBlockCost();
        }

        @Override
        protected boolean onReceivePower(
                int added,
                int target
        ) {
            return canIgnoreInFrameBox(framePos);
        }

        @Override
        protected boolean finish(
                int added,
                int target
        ) {
            if (level == null || level.isClientSide) {
                return true;
            }

            if (canIgnoreInFrameBox(framePos)) {
                return false;
            }

            level.setBlock(
                    framePos,
                    BlockReg.QUARRY_FRAME.get().defaultBlockState(),
                    3
            );

            return true;
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof TileQuarry.TaskAddFrame other
                    && framePos.equals(other.framePos);
        }
    }

    // ---------------------------------------------------------------------
    // Drill movement task
    // ---------------------------------------------------------------------

    private class TaskMoveDrill extends Task {
        public Vec3 from = Vec3.ZERO;

        public Vec3 to = Vec3.ZERO;

        TaskMoveDrill() {
        }

        TaskMoveDrill(Vec3 from, Vec3 to) {
            this.from = from;
            this.to = to;
        }

        @Override
        CompoundTag serializeNBT() {
            CompoundTag tag = super.serializeNBT();

            tag.putDouble("fromX", from.x);
            tag.putDouble("fromY", from.y);
            tag.putDouble("fromZ", from.z);

            tag.putDouble("toX", to.x);
            tag.putDouble("toY", to.y);
            tag.putDouble("toZ", to.z);

            return tag;
        }

        @Override
        void readFromNBT(CompoundTag tag) {
            super.readFromNBT(tag);

            if (!tag.contains("fromX") || !tag.contains("toX")) {
                currentTask = null;
                return;
            }

            from = new Vec3(
                    tag.getDouble("fromX"),
                    tag.getDouble("fromY"),
                    tag.getDouble("fromZ")
            );

            to = new Vec3(
                    tag.getDouble("toX"),
                    tag.getDouble("toY"),
                    tag.getDouble("toZ")
            );
        }

        @Override
        public int getTarget() {
            return quarryPower.getDrillMoveCost(
                    from.distanceTo(to)
            );
        }

        @Override
        protected boolean onReceivePower(
                int added,
                int target
        ) {
            moveDistanceSoFar += added
                    / (double) Math.max(1, target);

            double progress = Math.min(
                    1.0D,
                    power / (double) Math.max(1, target)
            );

            drillPos = from.lerp(to, progress);

            return false;
        }

        @Override
        protected boolean finish(
                int added,
                int target
        ) {
            drillPos = to;
            return true;
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof TileQuarry.TaskMoveDrill other
                    && from.equals(other.from)
                    && to.equals(other.to);
        }
    }
}