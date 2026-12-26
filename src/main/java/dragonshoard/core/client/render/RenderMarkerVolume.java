package dragonshoard.core.client.render;

import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.DetachedRenderer.IDetachedRenderer;
import dragonshoard.core.client.render.laser.LaserData_BC8;
import dragonshoard.core.client.render.laser.LaserData_BC8.LaserType;
import dragonshoard.core.client.render.laser.LaserRenderer_BC8;
import dragonshoard.core.tile.TileMarkerVolume;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class RenderMarkerVolume implements IDetachedRenderer {

    private static final double SCALE = 1.0D / 16.2D;
    private static final double OFFSET = 1.0D / 16.0D;

    public static final RenderMarkerVolume INSTANCE =
            new RenderMarkerVolume();

    private static final LaserType LASER_TYPE =
            BuildCraftLaserManager.MARKER_VOLUME_SIGNAL;

    private RenderMarkerVolume() {
    }

    @Override
    public void render(
            Player player,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        var level = minecraft.level;

        var consumer = bufferSource.getBuffer(RenderType.translucent());

        BlockPos playerPos = player.blockPosition();
        int chunkRadius = 8;

        for (int x = -chunkRadius; x <= chunkRadius; x++) {
            for (int z = -chunkRadius; z <= chunkRadius; z++) {
                var chunk = level.getChunkSource().getChunk(
                    (playerPos.getX() >> 4) + x,
                    (playerPos.getZ() >> 4) + z,
                    net.minecraft.world.level.chunk.ChunkStatus.FULL,
                    false
                );

                if (chunk == null) {
                    continue;
                }

                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof TileMarkerVolume marker)) {
                        continue;
                    }

                    if (!marker.isShowingSignals()) {
                        continue;
                    }

                    renderMarker(marker, consumer, poseStack.last());
                }
            }
        }
    }

    private static void renderMarker(
            TileMarkerVolume marker,
            com.mojang.blaze3d.vertex.VertexConsumer consumer,
            PoseStack.Pose pose
    ) {
        var volume = marker.getCurrentConnection();

        Set<?> taken = volume == null
                ? Set.of()
                : volume.getConnectedAxis();

        Vec3 start = Vec3.atCenterOf(marker.getBlockPos());

        for (Direction face : Direction.values()) {
            if (taken.contains(face.getAxis())) {
                continue;
            }

            Vec3 end = start.add(
                    face.getStepX() * dragonshoard.core.config.BCCoreConfig.markerMaxDistance,
                    face.getStepY() * dragonshoard.core.config.BCCoreConfig.markerMaxDistance,
                    face.getStepZ() * dragonshoard.core.config.BCCoreConfig.markerMaxDistance
            );

            renderLaser(start, end, face, consumer, pose);
        }
    }

    private static void renderLaser(
            Vec3 start,
            Vec3 end,
            Direction face,
            com.mojang.blaze3d.vertex.VertexConsumer consumer,
            PoseStack.Pose pose
    ) {
        Direction positive = switch (face.getAxis()) {
            case X -> Direction.EAST;
            case Y -> Direction.UP;
            case Z -> Direction.SOUTH;
        };

        Direction negative = positive.getOpposite();

        Vec3 one;
        Vec3 two;

        if (face == positive) {
            one = offset(start, negative);
            two = offset(end, positive);
        } else {
            one = offset(start, positive);
            two = offset(end, negative);
        }

        LaserData_BC8 data = new LaserData_BC8(
                LASER_TYPE,
                one,
                two,
                SCALE
        );

        LaserRenderer_BC8.renderLaserDynamic(data, consumer, pose);
    }

    private static Vec3 offset(Vec3 vec, Direction face) {
        return vec.add(
                face.getStepX() * OFFSET,
                face.getStepY() * OFFSET,
                face.getStepZ() * OFFSET
        );
    }
}