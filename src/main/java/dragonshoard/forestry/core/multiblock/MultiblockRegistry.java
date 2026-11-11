package dragonshoard.forestry.core.multiblock;

import com.google.common.collect.ImmutableSet;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.utils.Log;

/**
 * A static registry that directs incoming events to the objects managing
 * each individual world's multiblocks.
 *
 */
public class MultiblockRegistry {
    // Level -> WorldRegistry map
    private static final Map<Level, MultiblockWorldRegistry> registries = new HashMap<>();

    /**
     * Called before block entities are ticked in the world.
     */
    public static void tickStart(Level level) {
        if (registries.containsKey(level)) {
            MultiblockWorldRegistry registry = registries.get(level);
            registry.processMultiblockChanges();
            registry.tickStart();
        }
    }

    /**
     * Called when a world has finished loading a chunk.
     */
    public static void onChunkLoaded(Level level, int chunkX, int chunkZ) {
        if (registries.containsKey(level)) {
            registries.get(level).onChunkLoaded(chunkX, chunkZ);
        }
    }

    /**
     * Registers a new multiblock component.
     */
    public static void onPartAdded(Level level, IMultiblockComponent part) {
        MultiblockWorldRegistry registry = getOrCreateRegistry(level);
        registry.onPartAdded(part);
    }

    /**
     * Removes a multiblock component from the world's registry.
     */
    public static void onPartRemovedFromWorld(Level level, IMultiblockComponent part) {
        if (registries.containsKey(level)) {
            registries.get(level).onPartRemovedFromWorld(part);
        }
    }

    /**
     * Called when a world is unloaded.
     */
    public static void onWorldUnloaded(Level level) {
        if (registries.containsKey(level)) {
            registries.get(level).onWorldUnloaded();
            registries.remove(level);
        }
    }

    /**
     * Marks a controller as dirty because parts were added or removed.
     */
    public static void addDirtyController(Level level, IMultiblockControllerInternal controller) {
        if (registries.containsKey(level)) {
            registries.get(level).addDirtyController(controller);
        } else {
            throw new IllegalArgumentException(
                "Adding a dirty controller to a world that has no registered controllers!"
            );
        }
    }

    /**
     * Marks an empty controller for removal after the next world tick.
     */
    public static void addDeadController(Level level, IMultiblockControllerInternal controller) {
        if (registries.containsKey(level)) {
            registries.get(level).addDeadController(controller);
        } else {
            Log.warning(
                "Controller {} in world {} marked as dead, but that world is not tracked! Controller is being ignored.",
                controller.hashCode(), level
            );
        }
    }

    /**
     * Returns the controllers active in the given world.
     */
    public static Set<IMultiblockControllerInternal> getControllersFromWorld(Level level) {
        if (registries.containsKey(level)) {
            return registries.get(level).getControllers();
        }
        return ImmutableSet.of();
    }

    /**
     * Returns the registry for this world, creating it if necessary.
     */
    private static MultiblockWorldRegistry getOrCreateRegistry(Level level) {
        if (registries.containsKey(level)) {
            return registries.get(level);
        }

        MultiblockWorldRegistry newRegistry = new MultiblockWorldRegistry(level);
        registries.put(level, newRegistry);
        return newRegistry;
    }
}
