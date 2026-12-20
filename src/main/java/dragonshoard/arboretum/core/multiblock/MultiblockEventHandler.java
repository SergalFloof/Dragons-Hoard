
package dragonshoard.arboretum.core.multiblock;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.ChunkPos;

import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Subscribe this handler on both the client and server sides to handle chunk
 * load events for multiblock machines.
 *
 * Chunks can load asynchronously in some environments, so we cannot process
 * blocks in chunks which are still loading.
 */
public class MultiblockEventHandler {


	@SubscribeEvent
	public void onChunkLoad(ChunkEvent.Load loadEvent) {
		if (!(loadEvent.getLevel() instanceof Level level)) {
			return;
		}

		ChunkAccess chunk = loadEvent.getChunk();
		ChunkPos chunkPos = chunk.getPos();

		MultiblockRegistry.onChunkLoaded(
				level,
				chunkPos.x,
				chunkPos.z
				);
	}


	// Cleanup to prevent unnecessary memory usage.

	@SubscribeEvent
	public void onWorldUnload(LevelEvent.Unload unloadEvent) {
		if (unloadEvent.getLevel() instanceof Level level) {
			MultiblockRegistry.onWorldUnloaded(level);
		}
	}

}