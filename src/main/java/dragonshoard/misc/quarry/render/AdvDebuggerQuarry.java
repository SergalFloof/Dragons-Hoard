
package dragonshoard.misc.quarry.render;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.render.DetachedRenderer;
import dragonshoard.core.debug.DebugRenderHelper;
import dragonshoard.misc.quarry.tile.TileQuarry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AdvDebuggerQuarry
        implements DetachedRenderer.IDetachedRenderer {

    private static final int COLOUR_CHUNK = 0x5599FF99;

    private final WeakReference<TileQuarry> tileReference;

    public AdvDebuggerQuarry(TileQuarry tile) {
        tileReference = new WeakReference<>(tile);
    }

    @Override
    public void render(
            Player player,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        TileQuarry tile = tileReference.get();

        if (tile == null
                || !tile.frameBox.isInitialized()
                || tile.getLevel() == null
                || tile.getLevel() != Minecraft.getInstance().level) {
            return;
        }

        Vec3 eyePosition = player.getEyePosition(partialTicks);

        List<ChunkPos> chunks = new ArrayList<>(
                dragonshoard.core.chunkload.ChunkLoaderManager
                        .getChunksToLoad(tile)
        );

        chunks.sort(
                Comparator.comparingDouble(
                        chunk -> -getChunkCenter(chunk, eyePosition)
                                .distanceToSqr(eyePosition)
                )
        );

        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.translucent()
        );

        for (ChunkPos chunk : chunks) {
            AABB bounds = new AABB(
                    chunk.getMinBlockX() + 0.5D,
                    tile.frameBox.min().getY() + 0.5D,
                    chunk.getMinBlockZ() + 0.5D,
                    chunk.getMaxBlockX() + 0.5D,
                    tile.frameBox.max().getY() + 0.5D,
                    chunk.getMaxBlockZ() + 0.5D
            );

            DebugRenderHelper.renderAABB(
                    poseStack,
                    consumer,
                    bounds,
                    COLOUR_CHUNK
            );
        }
    }

    private static Vec3 getChunkCenter(
            ChunkPos chunk,
            Vec3 eyePosition
    ) {
        return new Vec3(
                chunk.getMinBlockX()
                        + 0.5D
                        + (chunk.getMaxBlockX()
                        - chunk.getMinBlockX()) / 2.0D,
                eyePosition.y,
                chunk.getMinBlockZ()
                        + 0.5D
                        + (chunk.getMaxBlockZ()
                        - chunk.getMinBlockZ()) / 2.0D
        );
    }
}
