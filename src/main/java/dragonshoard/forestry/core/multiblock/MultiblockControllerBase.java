package dragonshoard.forestry.core.multiblock;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLPaths;
import dragonshoard.core.util.Log;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.utils.Translator;

/**
 * This class contains the base logic for "multiblock controllers". Conceptually, they are
 * meta-BlockEntities. They govern the logic for an associated group of BlockEntities.
 * <p>
 * Subordinate BlockEntities implement the IMultiblockComponent interface and, generally,
 * should not have an update loop.
 */
public abstract class MultiblockControllerBase implements IMultiblockControllerInternal {

    // Multiblock stuff - do not mess with
    protected final Level world;

    // Ticks
    private static final RandomSource rand = RandomSource.create();

    // TODO: Use TickHelper
    private int tickCount = rand.nextInt(256);

    // Disassembled -> Assembled; Assembled -> Disassembled OR Paused; Paused -> Assembled
    protected enum AssemblyState {
        Disassembled,
        Assembled,
        Paused
    }

    protected AssemblyState assemblyState;

    protected HashSet<IMultiblockComponent> connectedParts;

    /**
     * This is a deterministically-picked coordinate that identifies this
     * multiblock uniquely in its dimension.
     * Currently, this is the coord with the lowest X, Y and Z coordinates,
     * in that order of evaluation.
     */
    @Nullable
    private BlockPos referenceCoord;

    /**
     * Minimum bounding box coordinate. Blocks do not necessarily exist at
     * this coord if your machine is not a cube/rectangular prism.
     */
    @Nullable
    private BlockPos minimumCoord;

    /**
     * Maximum bounding box coordinate. Blocks do not necessarily exist at
     * this coord if your machine is not a cube/rectangular prism.
     */
    @Nullable
    private BlockPos maximumCoord;

    /**
     * Set to true whenever a part is removed from this controller.
     */
    private boolean shouldCheckForDisconnections;

    /**
     * Set whenever we validate the multiblock.
     */
    @Nullable
    private MultiblockValidationException lastValidationException;

    protected MultiblockControllerBase(Level world) {
        this.world = world;
        this.connectedParts = new HashSet<>();

        this.referenceCoord = null;
        this.assemblyState = AssemblyState.Disassembled;

        this.minimumCoord = null;
        this.maximumCoord = null;

        this.shouldCheckForDisconnections = true;
        this.lastValidationException = null;
    }

    @Override
    public Collection<IMultiblockComponent> getComponents() {
        return Collections.unmodifiableCollection(connectedParts);
    }

    /**
     * Call when a block with cached save-delegate data is added to the multiblock.
     * The part will be notified that the data has been used after this call completes.
     *
     * @param part The part containing this controller's data.
     */
    protected abstract void onAttachedPartWithMultiblockData(
            IMultiblockComponent part,
            CompoundTag data);

    @Override
    public void attachBlock(IMultiblockComponent part) {
        BlockPos coord = part.getCoordinates();

        if (!connectedParts.add(part)) {
            Log.warning(
                    "[%s] Controller %s is double-adding part %d @ %s. This is unusual. "
                            + "If you encounter odd behavior, please tear down the machine and rebuild it.",
                    world.isClientSide ? "CLIENT" : "SERVER",
                    hashCode(),
                    part.hashCode(),
                    coord
            );
        }

        MultiblockLogic logic = (MultiblockLogic) part.getMultiblockLogic();

        logic.setController(this);
        this.onBlockAdded(part);

        if (logic.hasMultiblockSaveData()) {
            CompoundTag savedData = logic.getMultiblockSaveData();
            onAttachedPartWithMultiblockData(part, savedData);
            logic.onMultiblockDataAssimilated();
        }

        if (this.referenceCoord == null) {
            referenceCoord = coord;
            logic.becomeMultiblockSaveDelegate();
        } else if (coord.compareTo(referenceCoord) < 0) {
        	CoreBlockEntityUtil.actOnTile(
                    world,
                    referenceCoord,
                    IMultiblockComponent.class,
                    tile -> {
                        MultiblockLogic tileLogic =
                                (MultiblockLogic) tile.getMultiblockLogic();
                        tileLogic.forfeitMultiblockSaveDelegate();
                    }
            );

            referenceCoord = coord;
            logic.becomeMultiblockSaveDelegate();
        } else {
            logic.forfeitMultiblockSaveDelegate();
        }

        if (minimumCoord != null) {
            if (coord.getX() < minimumCoord.getX()) {
                minimumCoord = new BlockPos(
                        coord.getX(),
                        minimumCoord.getY(),
                        minimumCoord.getZ()
                );
            }

            if (coord.getY() < minimumCoord.getY()) {
                minimumCoord = new BlockPos(
                        minimumCoord.getX(),
                        coord.getY(),
                        minimumCoord.getZ()
                );
            }

            if (coord.getZ() < minimumCoord.getZ()) {
                minimumCoord = new BlockPos(
                        minimumCoord.getX(),
                        minimumCoord.getY(),
                        coord.getZ()
                );
            }
        }

        if (maximumCoord != null) {
            if (coord.getX() > maximumCoord.getX()) {
                maximumCoord = new BlockPos(
                        coord.getX(),
                        maximumCoord.getY(),
                        maximumCoord.getZ()
                );
            }

            if (coord.getY() > maximumCoord.getY()) {
                maximumCoord = new BlockPos(
                        maximumCoord.getX(),
                        coord.getY(),
                        maximumCoord.getZ()
                );
            }

            if (coord.getZ() > maximumCoord.getZ()) {
                maximumCoord = new BlockPos(
                        maximumCoord.getX(),
                        maximumCoord.getY(),
                        coord.getZ()
                );
            }
        }

        MultiblockRegistry.addDirtyController(world, this);
    }

    /**
     * Called when a new part is added to the machine.
     * Good time to register things into lists.
     */
    protected abstract void onBlockAdded(IMultiblockComponent newPart);

    /**
     * Called when a part is removed from the machine.
     * Good time to clean up lists.
     */
    protected abstract void onBlockRemoved(IMultiblockComponent oldPart);

    /**
     * Called when a machine is assembled from a disassembled state.
     */
    protected void onMachineAssembled() {
    }

    /**
     * Called when a machine is restored to the assembled state from a paused state.
     */
    protected void onMachineRestored() {
    }

    /**
     * Called when a machine is paused from an assembled state.
     * This generally only happens due to chunk-loads and other system events.
     */
    protected void onMachinePaused() {
    }

    /**
     * Called when a machine is disassembled from an assembled state.
     * This happens due to user or in-game actions, such as explosions.
     */
    protected void onMachineDisassembled() {
    }

    /**
     * Callback whenever a part is removed (or will very shortly be removed)
     * from a controller.
     */
    private void onDetachBlock(IMultiblockComponent part) {
        MultiblockLogic logic = (MultiblockLogic) part.getMultiblockLogic();

        logic.setController(null);
        this.onBlockRemoved(part);
        logic.forfeitMultiblockSaveDelegate();

        minimumCoord = null;
        maximumCoord = null;

        if (referenceCoord != null
                && referenceCoord.equals(part.getCoordinates())) {
            referenceCoord = null;
        }

        shouldCheckForDisconnections = true;
    }

    @Override
    public void detachBlock(IMultiblockComponent part, boolean chunkUnloading) {
        logAlvearyDetach(
                "event=detach_block part=" + part.getCoordinates()
                        + " chunk_unloading=" + chunkUnloading
                        + " parts_before=" + connectedParts.size()
                        + " assembled_before=" + isAssembled()
        );
        if (chunkUnloading && this.assemblyState == AssemblyState.Assembled) {
            this.assemblyState = AssemblyState.Paused;
            this.onMachinePaused();
        }

        onDetachBlock(part);

        if (!connectedParts.remove(part)) {
            BlockPos partCoords = part.getCoordinates();

            Log.warning(
                    "[%s] Double-removing part (%d) @ %d, %d, %d, "
                            + "this is unexpected and may cause problems. "
                            + "If you encounter anomalies, please tear down the reactor and rebuild it.",
                    world.isClientSide ? "CLIENT" : "SERVER",
                    part.hashCode(),
                    partCoords.getX(),
                    partCoords.getY(),
                    partCoords.getZ()
            );
        }

        if (connectedParts.isEmpty()) {
            MultiblockRegistry.addDeadController(this.world, this);
            return;
        }

        MultiblockRegistry.addDirtyController(world, this);

        if (referenceCoord == null) {
            selectNewReferenceCoord();
        }
    }

    @Override
    public String getLastValidationError() {
        if (lastValidationException == null) {
            return null;
        }

        return lastValidationException.getMessage();
    }

    @Override
    public BlockPos getLastValidationErrorPosition() {
        if (lastValidationException == null) {
            return null;
        }

        return lastValidationException.getPosition();
    }

    @Override
    public void reassemble() {
        MultiblockRegistry.addDirtyController(world, this);
    }

    /**
     * Checks if a machine is whole. If not, throws an exception with the reason why.
     */
    protected abstract void isMachineWhole() throws MultiblockValidationException;

    @Override
    public void checkIfMachineIsWhole() {
        AssemblyState oldState = this.assemblyState;
        boolean isWhole;

        lastValidationException = null;

        try {
            isMachineWhole();
            isWhole = true;
        } catch (MultiblockValidationException e) {
            lastValidationException = e;
            isWhole = false;
        }

        if (isWhole) {
            assembleMachine(oldState);
        } else if (oldState == AssemblyState.Assembled) {
            disassembleMachine();
        }
    }

    /**
     * Called when a machine becomes whole and should begin functioning.
     */
    private void assembleMachine(AssemblyState oldState) {
        this.assemblyState = AssemblyState.Assembled;

        for (IMultiblockComponent part : connectedParts) {
            part.onMachineAssembled(
                    this,
                    getMinimumCoord(),
                    getMaximumCoord()
            );
        }

        if (oldState == AssemblyState.Paused) {
            onMachineRestored();
        } else {
            onMachineAssembled();
        }
    }

    /**
     * Called when the machine needs to be disassembled.
     */
    private void disassembleMachine() {
        this.assemblyState = AssemblyState.Disassembled;

        for (IMultiblockComponent part : connectedParts) {
            part.onMachineBroken();
        }

        onMachineDisassembled();
    }

    @Override
    public void assimilate(IMultiblockControllerInternal other) {
        BlockPos otherReferenceCoord = other.getReferenceCoord();
        BlockPos referenceCoord = getReferenceCoord();

        if (otherReferenceCoord != null
                && referenceCoord != null
                && referenceCoord.compareTo(otherReferenceCoord) >= 0) {
            throw new IllegalArgumentException(
                    "The controller with the lowest minimum-coord value "
                            + "must consume the one with the higher coords"
            );
        }

        Set<IMultiblockComponent> partsToAcquire =
                new HashSet<>(other.getComponents());

        other._onAssimilated(this);

        for (IMultiblockComponent acquiredPart : partsToAcquire) {
            if (isInvalid(acquiredPart)) {
                continue;
            }

            connectedParts.add(acquiredPart);

            MultiblockLogic logic =
                    (MultiblockLogic) acquiredPart.getMultiblockLogic();

            logic.setController(this);
            this.onBlockAdded(acquiredPart);
        }

        this.onAssimilate(other);
        other.onAssimilated(this);
    }

    /**
     * Called when this machine is consumed by another controller.
     */
    @Override
    public void _onAssimilated(
            IMultiblockControllerInternal otherController) {
        if (referenceCoord != null) {
            if (world.hasChunkAt(referenceCoord)) {
            	CoreBlockEntityUtil.actOnTile(
                        world,
                        referenceCoord,
                        IMultiblockComponent.class,
                        part -> {
                            MultiblockLogic logic =
                                    (MultiblockLogic) part.getMultiblockLogic();
                            logic.forfeitMultiblockSaveDelegate();
                        }
                );
            }

            this.referenceCoord = null;
        }

        connectedParts.clear();
    }

    /**
     * Callback called after this controller assimilates all the blocks
     * from another controller.
     */
    protected abstract void onAssimilate(
            IMultiblockControllerInternal assimilated);

    /**
     * Callback called after this controller is assimilated into another controller.
     */
    @Override
    public abstract void onAssimilated(
            IMultiblockControllerInternal assimilator);

    @Override
    public final void updateMultiblockEntity() {
        tickCount++;

        if (connectedParts.isEmpty()) {
            MultiblockRegistry.addDeadController(this.world, this);
            return;
        }

        if (this.assemblyState != AssemblyState.Assembled) {
            return;
        }

        if (world.isClientSide) {
            updateClient(tickCount);
        } else if (updateServer(tickCount)) {
            if (minimumCoord != null
                    && maximumCoord != null
                    && world.hasChunksAt(minimumCoord, maximumCoord)) {

                int minChunkX = minimumCoord.getX() >> 4;
                int minChunkZ = minimumCoord.getZ() >> 4;
                int maxChunkX = maximumCoord.getX() >> 4;
                int maxChunkZ = maximumCoord.getZ() >> 4;

                for (int x = minChunkX; x <= maxChunkX; x++) {
                    for (int z = minChunkZ; z <= maxChunkZ; z++) {
                        // Ensure that our data is saved even if the save delegate
                        // is in a chunk with no block entities.
                        world.getChunk(x, z).setUnsaved(true);
                    }
                }
            }
        }
    }

    /**
     * The server-side update loop.
     *
     * @return True if the multiblock should save data because its internal
     * game state has changed.
     */
    protected abstract boolean updateServer(int tickCount);

    protected int getTickCount() {
        return tickCount;
    }

    /**
     * Client-side update loop.
     */
    @OnlyIn(Dist.CLIENT)
    protected abstract void updateClient(int tickCount);

    protected final boolean updateOnInterval(int tickInterval) {
        return tickCount % tickInterval == 0;
    }

    // Validation helpers

    /**
     * @param level the level of the block on the multiblock, starting at 0 for the bottom.
     * @param world Level object for the world in which this controller is located.
     * @param pos coordinate of the block being tested.
     */
    protected void isBlockGoodForExteriorLevel(
            int level,
            Level world,
            BlockPos pos) throws MultiblockValidationException {

        Block block = world.getBlockState(pos).getBlock();

        throw new MultiblockValidationException(
                Translator.translateToLocalFormatted(
                        "for.multiblock.error.invalid.interior",
                        block.getName().getString()
                ),
                pos
        );
    }

    /**
     * The interior is any block that does not touch blocks outside the machine.
     *
     * @param world Level object for the world in which this controller is located.
     * @param pos coordinate of the block being tested.
     */
    protected void isBlockGoodForInterior(
            Level world,
            BlockPos pos) throws MultiblockValidationException {

        Block block = world.getBlockState(pos).getBlock();

        throw new MultiblockValidationException(
                Translator.translateToLocalFormatted(
                        "for.multiblock.error.invalid.interior",
                        block.getName().getString()
                ),
                pos
        );
    }

    @Override
    @Nullable
    public BlockPos getReferenceCoord() {
        if (referenceCoord == null) {
            return selectNewReferenceCoord();
        }

        return referenceCoord;
    }

    /**
     * @return The number of blocks connected to this controller.
     */
    public int getNumConnectedBlocks() {
        return connectedParts.size();
    }

    @Override
    public void recalculateMinMaxCoords() {
        minimumCoord = new BlockPos(
                Integer.MAX_VALUE,
                Integer.MAX_VALUE,
                Integer.MAX_VALUE
        );

        maximumCoord = new BlockPos(
                Integer.MIN_VALUE,
                Integer.MIN_VALUE,
                Integer.MIN_VALUE
        );

        for (IMultiblockComponent part : connectedParts) {
            BlockPos partCoords = part.getCoordinates();

            int minX = minimumCoord.getX();
            int minY = minimumCoord.getY();
            int minZ = minimumCoord.getZ();

            int maxX = maximumCoord.getX();
            int maxY = maximumCoord.getY();
            int maxZ = maximumCoord.getZ();

            if (partCoords.getX() < minimumCoord.getX()) {
                minX = partCoords.getX();
            }

            if (partCoords.getX() > maximumCoord.getX()) {
                maxX = partCoords.getX();
            }

            if (partCoords.getY() < minimumCoord.getY()) {
                minY = partCoords.getY();
            }

            if (partCoords.getY() > maximumCoord.getY()) {
                maxY = partCoords.getY();
            }

            if (partCoords.getZ() < minimumCoord.getZ()) {
                minZ = partCoords.getZ();
            }

            if (partCoords.getZ() > maximumCoord.getZ()) {
                maxZ = partCoords.getZ();
            }

            minimumCoord = new BlockPos(minX, minY, minZ);
            maximumCoord = new BlockPos(maxX, maxY, maxZ);
        }
    }

    /**
     * @return The minimum bounding-box coordinate containing this machine's blocks.
     */
    protected BlockPos getMinimumCoord() {
        if (minimumCoord == null) {
            recalculateMinMaxCoords();
        }

        return new BlockPos(minimumCoord.getX(), minimumCoord.getY(), minimumCoord.getZ());
    }

    /**
     * @return The maximum bounding-box coordinate containing this machine's blocks.
     */
    protected BlockPos getMaximumCoord() {
        if (maximumCoord == null) {
            recalculateMinMaxCoords();
        }

        return new BlockPos(maximumCoord.getX(), maximumCoord.getY(), maximumCoord.getZ());
    }

    protected final BlockPos getCenterCoord() {
        BlockPos minCoord = getMinimumCoord();
        BlockPos maxCoord = getMaximumCoord();

        return new BlockPos(
                (minCoord.getX() + maxCoord.getX()) / 2,
                (minCoord.getY() + maxCoord.getY()) / 2,
                (minCoord.getZ() + maxCoord.getZ()) / 2
        );
    }

    protected final BlockPos getTopCenterCoord() {
        BlockPos minCoord = getMinimumCoord();
        BlockPos maxCoord = getMaximumCoord();

        return new BlockPos(
                (minCoord.getX() + maxCoord.getX()) / 2,
                maxCoord.getY(),
                (minCoord.getZ() + maxCoord.getZ()) / 2
        );
    }

    protected final boolean isCoordInMultiblock(int x, int y, int z) {
        if (minimumCoord == null || maximumCoord == null) {
            return false;
        }

        return x >= minimumCoord.getX()
                && x <= maximumCoord.getX()
                && y >= minimumCoord.getY()
                && y <= maximumCoord.getY()
                && z >= minimumCoord.getZ()
                && z <= maximumCoord.getZ();
    }

    @Override
    public boolean isEmpty() {
        return connectedParts.isEmpty();
    }

    @Override
    public boolean shouldConsume(
            IMultiblockControllerInternal otherController) {

        if (!otherController.getClass().equals(getClass())) {
            throw new IllegalArgumentException(
                    "Attempting to merge two multiblocks with different "
                            + "master classes - this should never happen!"
            );
        }

        if (otherController == this) {
            return false;
        }

        int res = _shouldConsume(otherController);

        if (res < 0) {
            return true;
        } else if (res > 0) {
            return false;
        } else {
            Log.warning(
                    "[%s] Encountered two controllers with the same reference "
                            + "coordinate. Auditing connected parts and retrying.",
                    world.isClientSide ? "CLIENT" : "SERVER"
            );

            auditParts();
            otherController.auditParts();

            res = _shouldConsume(otherController);

            if (res < 0) {
                return true;
            } else if (res > 0) {
                return false;
            } else {
                Log.error(
                        "My Controller (%d): size (%d), parts: %s",
                        hashCode(),
                        connectedParts.size(),
                        getPartsListString()
                );

                Log.error(
                        "Other Controller (%d): size (%d), coords: %s",
                        otherController.hashCode(),
                        otherController.getComponents().size(),
                        otherController.getPartsListString()
                );

                throw new IllegalArgumentException(
                        "[" + (world.isClientSide ? "CLIENT" : "SERVER") + "] "
                                + "Two controllers with the same reference coord "
                                + "that somehow both have valid parts - this should never happen!"
                );
            }
        }
    }

    private int _shouldConsume(
            IMultiblockControllerInternal otherController) {

        BlockPos myCoord = getReferenceCoord();
        BlockPos theirCoord = otherController.getReferenceCoord();

        if (theirCoord == null || myCoord == null) {
            return -1;
        }

        return myCoord.compareTo(theirCoord);
    }

    @Override
    public String getPartsListString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;

        for (IMultiblockComponent part : connectedParts) {
            if (!first) {
                sb.append(", ");
            }

            BlockPos partCoord = part.getCoordinates();

            sb.append(String.format(
                    "(%d: %d, %d, %d)",
                    part.hashCode(),
                    partCoord.getX(),
                    partCoord.getY(),
                    partCoord.getZ()
            ));

            first = false;
        }

        return sb.toString();
    }

    @Override
    public void auditParts() {
        HashSet<IMultiblockComponent> deadParts = new HashSet<>();

        for (IMultiblockComponent part : connectedParts) {
            BlockPos partCoord = part.getCoordinates();

            if (isInvalid(part) || CoreBlockEntityUtil.getTile(world, partCoord) != part) {
                onDetachBlock(part);
                deadParts.add(part);
            }
        }

        connectedParts.removeAll(deadParts);

        Log.warning(
                "[%s] Controller found %d dead parts during an audit, "
                        + "%d parts remain attached",
                world.isClientSide ? "CLIENT" : "SERVER",
                deadParts.size(),
                connectedParts.size()
        );
    }

    @Override
    public Set<IMultiblockComponent> checkForDisconnections() {
        if (!this.shouldCheckForDisconnections) {
            return Collections.emptySet();
        }

        if (this.isEmpty()) {
            MultiblockRegistry.addDeadController(world, this);
            return Collections.emptySet();
        }

        referenceCoord = null;

        Set<IMultiblockComponent> deadParts = new HashSet<>();
        IMultiblockComponent referencePart = null;

        for (IMultiblockComponent part : connectedParts) {
            BlockPos partCoord = part.getCoordinates();

            if (!world.hasChunkAt(partCoord)) {
                logAlvearyDetach("event=disconnect_check reason=chunk_not_loaded part=" + partCoord);
                deadParts.add(part);
                onDetachBlock(part);
                continue;
            }

            if (isInvalid(part)) {
                logAlvearyDetach("event=disconnect_check reason=block_entity_removed part=" + partCoord);
                deadParts.add(part);
                onDetachBlock(part);
                continue;
            }

            if (CoreBlockEntityUtil.getTile(world, partCoord) != part) {
                logAlvearyDetach("event=disconnect_check reason=world_tile_mismatch part=" + partCoord);
                deadParts.add(part);
                onDetachBlock(part);
                continue;
            }

            MultiblockLogic logic =
                    (MultiblockLogic) part.getMultiblockLogic();

            logic.setUnvisited();
            logic.forfeitMultiblockSaveDelegate();

            if (referenceCoord == null
                    || partCoord.compareTo(referenceCoord) < 0) {
                referenceCoord = partCoord;
                referencePart = part;
            }
        }

        connectedParts.removeAll(deadParts);
        deadParts.clear();

        if (referencePart == null || isEmpty()) {
            shouldCheckForDisconnections = false;
            MultiblockRegistry.addDeadController(world, this);
            return Collections.emptySet();
        } else {
            MultiblockLogic logic =
                    (MultiblockLogic) referencePart.getMultiblockLogic();

            logic.becomeMultiblockSaveDelegate();
        }

        // Visit all connected parts, breadth-first, starting from the reference part.
        LinkedList<IMultiblockComponent> partsToCheck = new LinkedList<>();
        partsToCheck.add(referencePart);

        while (!partsToCheck.isEmpty()) {
            IMultiblockComponent part = partsToCheck.removeFirst();

            MultiblockLogic partLogic =
                    (MultiblockLogic) part.getMultiblockLogic();

            partLogic.setVisited();

            List<IMultiblockComponent> nearbyParts =
                    MultiblockUtil.getNeighboringParts(world, part);

            for (IMultiblockComponent nearbyPart : nearbyParts) {
                MultiblockLogic nearbyPartLogic =
                        (MultiblockLogic) nearbyPart.getMultiblockLogic();

                if (nearbyPartLogic.getController() != this) {
                    continue;
                }

                if (!nearbyPartLogic.isVisited()) {
                    nearbyPartLogic.setVisited();
                    partsToCheck.add(nearbyPart);
                }
            }
        }

        // Remove all parts that remain disconnected.
        Set<IMultiblockComponent> removedParts = new HashSet<>();

        for (IMultiblockComponent orphanCandidate : connectedParts) {
            MultiblockLogic logic =
                    (MultiblockLogic) orphanCandidate.getMultiblockLogic();

            if (!logic.isVisited()) {
                logAlvearyDetach(
                        "event=disconnect_check reason=not_connected_to_reference part="
                                + orphanCandidate.getCoordinates()
                );
                deadParts.add(orphanCandidate);
                onDetachBlock(orphanCandidate);
                removedParts.add(orphanCandidate);
            }
        }

        connectedParts.removeAll(deadParts);
        deadParts.clear();

        if (referenceCoord == null) {
            selectNewReferenceCoord();
        }

        shouldCheckForDisconnections = false;

        return removedParts;
    }

    @Override
    public Set<IMultiblockComponent> detachAllBlocks() {
        for (IMultiblockComponent part : connectedParts) {
            BlockPos partCoord = part.getCoordinates();

            if (world.hasChunkAt(partCoord)) {
                onDetachBlock(part);
            }
        }

        Set<IMultiblockComponent> detachedParts = connectedParts;
        connectedParts = new HashSet<>();

        return detachedParts;
    }

    /**
     * @return True if this multiblock machine is considered assembled and ready to go.
     */
    @Override
    public boolean isAssembled() {
        return this.assemblyState == AssemblyState.Assembled;
    }

    @Nullable
    private BlockPos selectNewReferenceCoord() {
        IMultiblockComponent chosenPart = null;
        referenceCoord = null;

        for (IMultiblockComponent part : connectedParts) {
            BlockPos partCoord = part.getCoordinates();

            if (isInvalid(part) || !world.hasChunkAt(partCoord)) {
                continue;
            }

            if (referenceCoord == null
                    || referenceCoord.compareTo(partCoord) > 0) {
                referenceCoord = partCoord;
                chosenPart = part;
            }
        }

        if (chosenPart != null) {
            MultiblockLogic logic =
                    (MultiblockLogic) chosenPart.getMultiblockLogic();

            logic.becomeMultiblockSaveDelegate();
        }

        return referenceCoord;
    }


    private void logAlvearyDetach(String event) {
        if (!getClass().getName().equals(
                "dragonshoard.forestry.apiculture.multiblock.AlvearyController")) {
            return;
        }

        String message = String.format(
                "%s | event=controller_detach | thread=%s | dimension=%s | controller=%d | %s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                world.dimension().location(),
                hashCode(),
                event
        );

        Path logFile = FMLPaths.GAMEDIR.get()
                .resolve("logs")
                .resolve("forestry-alveary-debug.log");

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            Log.error("Could not write Alveary detach diagnostics to " + logFile);
        }
    }

    private static boolean isInvalid(IMultiblockComponent part) {
        return part instanceof BlockEntity blockEntity
                && blockEntity.isRemoved();
    }
}
