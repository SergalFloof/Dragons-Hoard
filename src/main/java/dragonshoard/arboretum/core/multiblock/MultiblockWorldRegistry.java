package dragonshoard.arboretum.core.multiblock;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import net.minecraftforge.fml.loading.FMLPaths;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockLogic;
import dragonshoard.arboretum.core.tiles.TileUtil;
import dragonshoard.core.util.Log;
import dragonshoard.core.world.CoreBlockEntityUtil;

/**
 * Manages all multiblock controllers that exist in a given level,
 * either client-side or server-side.
 *
 * Separate registries must be created for client and server levels.
 *
 */
public class MultiblockWorldRegistry {
    private final Level level;

    private final Set<IMultiblockControllerInternal> controllers;
    private final Set<IMultiblockControllerInternal> dirtyControllers;
    private final Set<IMultiblockControllerInternal> deadControllers;

    // Parts without a master controller, indexed by chunk.
    // Chunk loads may add to this set asynchronously.
    private Set<IMultiblockComponent> orphanedParts;

    // Parts detached during internal multiblock operations.
    private final Set<IMultiblockComponent> detachedParts;

    // Parts waiting for their chunks to finish loading.
    private final Map<Long, Set<IMultiblockComponent>> partsAwaitingChunkLoad;

    private final Object partsAwaitingChunkLoadMutex;
    private final Object orphanedPartsMutex;

    public MultiblockWorldRegistry(Level level) {
        this.level = level;

        this.controllers = new HashSet<>();
        this.deadControllers = new HashSet<>();
        this.dirtyControllers = new HashSet<>();

        this.detachedParts = new HashSet<>();
        this.orphanedParts = new HashSet<>();

        this.partsAwaitingChunkLoad = new HashMap<>();
        this.partsAwaitingChunkLoadMutex = new Object();
        this.orphanedPartsMutex = new Object();
    }

    /**
     * Called before block entities are ticked in the level.
     */
    public void tickStart() {
        if (controllers.isEmpty()) {
            return;
        }

        for (IMultiblockControllerInternal controller : controllers) {
            Level controllerLevel = controller.getWorldObj();

            if (controllerLevel == level
                    && controllerLevel.isClientSide == level.isClientSide) {
                if (controller.isEmpty()) {
                    // The last block may have been removed.
                    deadControllers.add(controller);
                } else {
                    controller.updateMultiblockEntity();
                }
            }
        }
    }

    /**
     * Processes pending multiblock changes.
     */
    public void processMultiblockChanges() {
        List<Set<IMultiblockControllerInternal>> mergePools = null;

        if (!orphanedParts.isEmpty()) {
            Set<IMultiblockComponent> orphansToProcess = null;

            // Swap the set while holding the lock briefly. Attaching parts may
            // inspect neighboring chunks, so only process parts in loaded chunks.
            synchronized (orphanedPartsMutex) {
                if (!orphanedParts.isEmpty()) {
                    orphansToProcess = orphanedParts;
                    orphanedParts = new HashSet<>();
                }
            }

            if (orphansToProcess != null && !orphansToProcess.isEmpty()) {
                for (IMultiblockComponent orphan : orphansToProcess) {
                    BlockPos pos = orphan.getCoordinates();

                    if (!isChunkLoaded(pos)) {
                        continue;
                    }

                    if (orphan instanceof BlockEntity blockEntity
                            && blockEntity.isRemoved()) {
                        continue;
                    }

                    if (CoreBlockEntityUtil.getTile(level, pos) != orphan) {
                        // This block has been replaced.
                        continue;
                    }

                    Set<IMultiblockControllerInternal> compatibleControllers =
                            attachToNeighbors(orphan);

                    if (compatibleControllers.isEmpty()) {
                        // This is the only place where new controllers are created.
                        MultiblockLogic logic =
                                (MultiblockLogic) orphan.getMultiblockLogic();

                        IMultiblockControllerInternal newController =
                                logic.createNewController(level);

                        newController.attachBlock(orphan);
                        controllers.add(newController);
                    } else if (compatibleControllers.size() > 1) {
                        if (mergePools == null) {
                            mergePools = new ArrayList<>();
                        }

                        // Find all existing merge pools that intersect the
                        // compatible controllers. Gather them before modifying
                        // mergePools to avoid concurrent modification.
                        List<Set<IMultiblockControllerInternal>> candidatePools =
                                new ArrayList<>();

                        for (Set<IMultiblockControllerInternal> candidatePool : mergePools) {
                            if (!Collections.disjoint(candidatePool, compatibleControllers)) {
                                candidatePools.add(candidatePool);
                            }
                        }

                        if (candidatePools.isEmpty()) {
                            mergePools.add(new HashSet<>(compatibleControllers));
                        } else {
                            Set<IMultiblockControllerInternal> masterPool =
                                    candidatePools.get(0);

                            masterPool.addAll(compatibleControllers);

                            for (int i = 1; i < candidatePools.size(); i++) {
                                Set<IMultiblockControllerInternal> consumedPool =
                                        candidatePools.get(i);

                                masterPool.addAll(consumedPool);
                                mergePools.remove(consumedPool);
                            }
                        }
                    }
                }
            }
        }

        // Merge connected controllers into a single master controller.
        if (mergePools != null && !mergePools.isEmpty()) {
            for (Set<IMultiblockControllerInternal> mergePool : mergePools) {
                IMultiblockControllerInternal newMaster = null;

                for (IMultiblockControllerInternal controller : mergePool) {
                    if (newMaster == null || controller.shouldConsume(newMaster)) {
                        newMaster = controller;
                    }
                }

                if (newMaster == null) {
                    Log.error(
                            "Multiblock system checked a merge pool of size %d, "
                                    + "found no master candidates. This should never happen.",
                            mergePool.size());
                } else {
                    addDirtyController(newMaster);

                    for (IMultiblockControllerInternal controller : mergePool) {
                        if (controller != newMaster) {
                            newMaster.assimilate(controller);
                            addDeadController(controller);
                            addDirtyController(newMaster);
                        }
                    }
                }
            }
        }

        // Recalculate controllers whose attached parts have changed.
        if (!dirtyControllers.isEmpty()) {
            for (IMultiblockControllerInternal controller : dirtyControllers) {
                if (controller == null) {
                    continue;
                }

                boolean alvearyController =
                        controller.getClass().getName().equals(
                                "dragonshoard.forestry.apiculture.multiblock.AlvearyController");
                if (alvearyController) {
                    logAlvearyRegistryEvent(
                            "processing_dirty controller=" + controller.hashCode()
                                    + " parts=" + controller.getComponents().size()
                                    + " assembled_before=" + controller.isAssembled());
                }

                Set<IMultiblockComponent> newlyDetachedParts =
                        controller.checkForDisconnections();

                if (!controller.isEmpty()) {
                    controller.recalculateMinMaxCoords();
                    controller.checkIfMachineIsWhole();
                    if (alvearyController) {
                        logAlvearyRegistryEvent(
                                "validation_finished controller=" + controller.hashCode()
                                        + " parts=" + controller.getComponents().size()
                                        + " assembled_after=" + controller.isAssembled());
                    }
                } else {
                    if (alvearyController) {
                        logAlvearyRegistryEvent(
                                "controller_empty controller=" + controller.hashCode());
                    }
                    addDeadController(controller);
                }

                if (!newlyDetachedParts.isEmpty()) {
                    detachedParts.addAll(newlyDetachedParts);
                }
            }

            dirtyControllers.clear();
        }

        // Unregister dead controllers.
        if (!deadControllers.isEmpty()) {
            for (IMultiblockControllerInternal controller : deadControllers) {
                if (!controller.isEmpty()) {
                    Log.error(
                            "Found a non-empty controller. Forcing it to shed "
                                    + "its blocks and die. This should never happen!");

                    detachedParts.addAll(controller.detachAllBlocks());
                }

                controllers.remove(controller);
            }

            deadControllers.clear();
        }

        // Ensure detached parts know they are no longer attached, then queue
        // them for processing on the next tick.
        for (IMultiblockComponent part : detachedParts) {
            MultiblockLogic logic =
                    (MultiblockLogic) part.getMultiblockLogic();

            logic.assertDetached(part);
        }

        addAllOrphanedPartsThreadsafe(detachedParts);
        detachedParts.clear();
    }

    /**
     * Finds neighboring compatible controllers and attaches the part to the
     * best candidate, if one exists.
     */
    private Set<IMultiblockControllerInternal> attachToNeighbors(
            IMultiblockComponent part) {
        Set<IMultiblockControllerInternal> neighboringControllers = new HashSet<>();
        IMultiblockControllerInternal bestController = null;

        MultiblockLogic logic =
                (MultiblockLogic) part.getMultiblockLogic();

        Class<?> controllerClass = logic.getControllerClass();

        for (IMultiblockComponent neighborPart
                : MultiblockUtil.getNeighboringParts(level, part)) {
            IMultiblockLogic neighborLogic = neighborPart.getMultiblockLogic();

            if (!neighborLogic.isConnected()) {
                continue;
            }

            IMultiblockControllerInternal candidate =
                    (IMultiblockControllerInternal) neighborLogic.getController();

            if (!controllerClass.isAssignableFrom(candidate.getClass())) {
                continue;
            }

            if (!neighboringControllers.contains(candidate)
                    && (bestController == null
                    || candidate.shouldConsume(bestController))) {
                bestController = candidate;
            }

            neighboringControllers.add(candidate);
        }

        if (bestController != null) {
            bestController.attachBlock(part);
        }

        return neighboringControllers;
    }

    /**
     * Called when a part is added to the level.
     */
    public void onPartAdded(IMultiblockComponent part) {
        BlockPos pos = part.getCoordinates();
        long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);

        if (!isChunkLoaded(pos)) {
            synchronized (partsAwaitingChunkLoadMutex) {
                partsAwaitingChunkLoad
                        .computeIfAbsent(chunkKey, ignored -> new HashSet<>())
                        .add(part);
            }
        } else {
            addOrphanedPartThreadsafe(part);
        }
    }

    /**
     * Called when a part is removed from the level.
     */
    public void onPartRemovedFromWorld(IMultiblockComponent part) {
        BlockPos pos = part.getCoordinates();
        long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);

        synchronized (partsAwaitingChunkLoadMutex) {
            Set<IMultiblockComponent> waitingParts =
                    partsAwaitingChunkLoad.get(chunkKey);

            if (waitingParts != null) {
                waitingParts.remove(part);

                if (waitingParts.isEmpty()) {
                    partsAwaitingChunkLoad.remove(chunkKey);
                }
            }
        }

        detachedParts.remove(part);

        synchronized (orphanedPartsMutex) {
            orphanedParts.remove(part);
        }

        MultiblockLogic logic =
                (MultiblockLogic) part.getMultiblockLogic();

        logic.assertDetached(part);
    }

    /**
     * Called when this level is unloaded.
     */
    public void onWorldUnloaded() {
        controllers.clear();
        deadControllers.clear();
        dirtyControllers.clear();
        detachedParts.clear();

        synchronized (partsAwaitingChunkLoadMutex) {
            partsAwaitingChunkLoad.clear();
        }

        synchronized (orphanedPartsMutex) {
            orphanedParts.clear();
        }
    }

    /**
     * Called when a chunk has finished loading.
     */
    public void onChunkLoaded(int chunkX, int chunkZ) {
        long chunkKey = ChunkPos.asLong(chunkX, chunkZ);

        synchronized (partsAwaitingChunkLoadMutex) {
            Set<IMultiblockComponent> waitingParts =
                    partsAwaitingChunkLoad.remove(chunkKey);

            if (waitingParts != null && !waitingParts.isEmpty()) {
                addAllOrphanedPartsThreadsafe(waitingParts);
            }
        }
    }

    /**
     * Marks a controller for removal at the end of the next processing cycle.
     */
    public void addDeadController(
            IMultiblockControllerInternal deadController) {
        deadControllers.add(deadController);
    }

    /**
     * Marks a controller for recalculation.
     */
    public void addDirtyController(
            IMultiblockControllerInternal dirtyController) {
        dirtyControllers.add(dirtyController);
        if (dirtyController != null
                && dirtyController.getClass().getName().equals(
                        "dragonshoard.forestry.apiculture.multiblock.AlvearyController")) {
            logAlvearyRegistryEvent(
                    "queued_dirty controller=" + dirtyController.hashCode()
                            + " parts=" + dirtyController.getComponents().size()
                            + " assembled=" + dirtyController.isAssembled()
                            + " queue_size=" + dirtyControllers.size());
        }
    }

    private void logAlvearyRegistryEvent(String event) {
        String message = String.format(
                "%s | event=registry | thread=%s | dimension=%s | %s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                level.dimension().location(),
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
            Log.error("Could not write Alveary registry diagnostics to " + logFile);
        }
    }

    /**
     * Returns an unmodifiable set of active controllers.
     */
    public Set<IMultiblockControllerInternal> getControllers() {
        return Collections.unmodifiableSet(controllers);
    }

    private boolean isChunkLoaded(BlockPos pos) {
        return level.hasChunkAt(pos);
    }

    private void addOrphanedPartThreadsafe(IMultiblockComponent part) {
        synchronized (orphanedPartsMutex) {
            orphanedParts.add(part);
        }
    }

    private void addAllOrphanedPartsThreadsafe(
            Collection<? extends IMultiblockComponent> parts) {
        synchronized (orphanedPartsMutex) {
            orphanedParts.addAll(parts);
        }
    }
}
