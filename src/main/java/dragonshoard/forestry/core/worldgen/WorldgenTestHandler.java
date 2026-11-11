package dragonshoard.forestry.core.worldgen;

import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.apiculture.worldgen.HiveDecorator;
import dragonshoard.forestry.arboriculture.worldgen.TreeDecorator;
import dragonshoard.forestry.lepidopterology.worldgen.CocoonDecorator;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;

/**
 * Runs Forestry's decorators once for each newly generated chunk.
 *
 * ChunkEvent.Load fires before a chunk is fully promoted, so work is deferred
 * until the following level tick.
 */
public final class WorldgenTestHandler {

    private static final ConcurrentLinkedQueue<PendingChunk> PENDING =
            new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (!WorldGenerator.TEST_MODE || !event.isNewChunk()) {
            return;
        }

        if (!(event.getChunk() instanceof LevelChunk chunk)
                || !(chunk.getLevel() instanceof ServerLevel level)) {
            return;
        }

        ChunkPos pos = chunk.getPos();
        PENDING.add(new PendingChunk(level.dimension(), pos.x, pos.z));
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (!WorldGenerator.TEST_MODE
                || event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)) {
            return;
        }

        int pendingCount = PENDING.size();

        for (int i = 0; i < pendingCount; i++) {
            PendingChunk pending = PENDING.poll();

            if (pending == null) {
                return;
            }

            if (!pending.dimension().equals(level.dimension())) {
                PENDING.add(pending);
                continue;
            }

            BlockPos chunkCenter = new BlockPos(
                    (pending.chunkX() << 4) + 8,
                    level.getMinBuildHeight(),
                    (pending.chunkZ() << 4) + 8
            );

            if (!level.hasChunkAt(chunkCenter)) {
                continue;
            }

            long seed = level.getSeed()
                    ^ (((long) pending.chunkX()) << 32)
                    ^ (pending.chunkZ() & 0xffffffffL);

            if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
                HiveDecorator.decorateHives(
                        level,
                        new Random(seed),
                        pending.chunkX(),
                        pending.chunkZ()
                );
            }

            if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
                TreeDecorator.decorateTrees(
                        level,
                        RandomSource.create(seed + 1),
                        pending.chunkX() << 4,
                        pending.chunkZ() << 4
                );
            }

            if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
                CocoonDecorator.decorateCocoons(
                        level,
                        RandomSource.create(seed + 2),
                        pending.chunkX(),
                        pending.chunkZ()
                );
            }
        }
    }

    private record PendingChunk(
            net.minecraft.resources.ResourceKey<Level> dimension,
            int chunkX,
            int chunkZ
    ) {
    }
}
