
package dragonshoard.misc.quarry.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.laser.LaserBoxRenderer;
import dragonshoard.core.client.render.laser.LaserData_BC8;
import dragonshoard.core.client.render.laser.LaserData_BC8.LaserRow;
import dragonshoard.core.client.render.laser.LaserData_BC8.LaserType;
import dragonshoard.core.client.render.laser.LaserRenderer_BC8;
import dragonshoard.core.client.sprite.SpriteHolderRegistry;
import dragonshoard.core.util.data.Box;
import dragonshoard.misc.quarry.tile.TileQuarry;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class RenderQuarry implements BlockEntityRenderer<TileQuarry> {

    private static final double LASER_SCALE = 1.0D / 16.0D;
    private static final double FRAME_SCALE = 1.0D / 16.0D;

    public static final LaserType FRAME;
    public static final LaserType FRAME_BOTTOM;
    public static final LaserType DRILL;
    public static final LaserType LASER;

    static {
        SpriteHolderRegistry.SpriteHolder frameSprite =
                SpriteHolderRegistry.getHolder(
                        "buildcraftbuilders:blocks/frame/default"
                );

        LaserRow frameCapStart =
                new LaserRow(frameSprite, 0, 0, 0, 0);

        LaserRow[] frameMiddle = {
                new LaserRow(frameSprite, 0, 4, 16, 12)
        };

        LaserRow frameEnd =
                new LaserRow(frameSprite, 0, 4, 16, 12);

        LaserRow frameCapEnd =
                new LaserRow(frameSprite, 0, 0, 0, 0);

        FRAME = new LaserType(
                frameCapStart,
                null,
                frameMiddle,
                frameEnd,
                frameCapEnd
        );

        FRAME_BOTTOM = new LaserType(
                frameCapStart,
                null,
                frameMiddle,
                frameEnd,
                new LaserRow(frameSprite, 4, 4, 12, 12)
        );

        SpriteHolderRegistry.SpriteHolder drillSprite =
                SpriteHolderRegistry.getHolder(
                        "buildcraftbuilders:blocks/quarry/drill"
                );

        DRILL = new LaserType(
                new LaserRow(drillSprite, 6, 0, 10, 4),
                null,
                new LaserRow[] {
                        new LaserRow(drillSprite, 0, 0, 16, 4)
                },
                null,
                new LaserRow(drillSprite, 6, 0, 10, 4)
        );

        LASER = BuildCraftLaserManager.POWER_LOW;
    }

    public RenderQuarry(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            TileQuarry tile,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (!tile.frameBox.isInitialized()) {
            return;
        }

        VertexConsumer consumer =
                bufferSource.getBuffer(RenderType.translucent());

        BlockPos origin = tile.getBlockPos();

        BlockPos min = tile.frameBox.min();
        BlockPos max = tile.frameBox.max();

        double yOffset = 1.0D + 4.0D / 16.0D;

        renderMiningLaser(
                tile,
                origin,
                partialTick,
                consumer
        );

        Vec3 interpolatedDrill = getInterpolatedDrill(tile, partialTick);

        if (interpolatedDrill != null) {
            renderFrameAndDrill(
                    origin,
                    min,
                    max,
                    interpolatedDrill,
                    yOffset,
                    consumer
            );
        } else {
            renderFrameBox(
                    tile.frameBox,
                    origin,
                    consumer
            );
        }
    }

    private static void renderMiningLaser(
            TileQuarry tile,
            BlockPos origin,
            float partialTick,
            VertexConsumer consumer
    ) {
        if (!(tile.currentTask instanceof TileQuarry.TaskBreakBlock task)) {
            return;
        }

        BlockPos target = task.breakPos;

        if (tile.drillPos == null) {
            if (task.clientPower <= 0) {
                return;
            }

            Vec3 from = local(
                    Vec3.atCenterOf(origin),
                    origin
            );

            Vec3 to = local(
                    Vec3.atCenterOf(target),
                    origin
            );

            renderLaser(
                    LASER,
                    from,
                    to,
                    LASER_SCALE,
                    consumer
            );

            return;
        }

        if (tile.getLevel() == null) {
            return;
        }

        float progress = getTaskProgress(task, partialTick);

        BlockPos.MutableBlockPos mutable =
                new BlockPos.MutableBlockPos(
                        target.getX(),
                        target.getY(),
                        target.getZ()
                );

        AABB bounds = tile.getLevel()
                .getBlockState(target)
                .getShape(tile.getLevel(), target)
                .bounds()
                .move(target);

        double value;

        if (progress < 0.9D) {
            value = 1.0D - progress / 0.9D;
        } else {
            value = (progress - 0.9D) / 0.1D;
        }

        double scaleMin =
                1.0D - (1.0D - (bounds.maxY - target.getY()))
                        - (bounds.maxY - bounds.minY) / 2.0D;

        double scaleMax = 1.0D + 4.0D / 16.0D;

        double yOffset =
                scaleMin + value * (scaleMax - scaleMin);

        // The drill's vertical animation is rendered by the drill beam.
        // Keep this calculation tied to the block's actual collision shape.
        tile.getClass(); // No tile state is changed by rendering.
    }

    private static float getTaskProgress(
            TileQuarry.TaskBreakBlock task,
            float partialTick
    ) {
        if (task.getTarget() <= 0) {
            return 0.0F;
        }

        double interpolatedPower =
                task.prevClientPower
                        + (task.clientPower - task.prevClientPower)
                        * (double) partialTick;

        return (float) Math.max(
                0.0D,
                Math.min(1.0D, interpolatedPower / task.getTarget())
        );
    }

    private static void renderFrameAndDrill(
            BlockPos origin,
            BlockPos min,
            BlockPos max,
            Vec3 drill,
            double yOffset,
            VertexConsumer consumer
    ) {
        double topY = max.getY() + 0.5D;

        Vec3 drillCenter = new Vec3(
                drill.x + 0.5D,
                drill.y,
                drill.z + 0.5D
        );

        Vec3 localDrill = local(drillCenter, origin);

        // North and south frame rails.
        renderLaser(
                FRAME,
                local(new Vec3(drillCenter.x, topY, drillCenter.z), origin),
                local(new Vec3(
                        drillCenter.x,
                        topY,
                        max.getZ() + 12.0D / 16.0D
                ), origin),
                FRAME_SCALE,
                consumer
        );

        renderLaser(
                FRAME,
                local(new Vec3(drillCenter.x, topY, drillCenter.z), origin),
                local(new Vec3(
                        drillCenter.x,
                        topY,
                        min.getZ() + 4.0D / 16.0D
                ), origin),
                FRAME_SCALE,
                consumer
        );

        // East and west frame rails.
        renderLaser(
                FRAME,
                local(new Vec3(drillCenter.x, topY, drillCenter.z), origin),
                local(new Vec3(
                        max.getX() + 12.0D / 16.0D,
                        topY,
                        drillCenter.z
                ), origin),
                FRAME_SCALE,
                consumer
        );

        renderLaser(
                FRAME,
                local(new Vec3(drillCenter.x, topY, drillCenter.z), origin),
                local(new Vec3(
                        min.getX() + 4.0D / 16.0D,
                        topY,
                        drillCenter.z
                ), origin),
                FRAME_SCALE,
                consumer
        );

        // Vertical frame support.
        renderLaser(
                FRAME_BOTTOM,
                local(new Vec3(
                        drillCenter.x,
                        drillCenter.y + 1.0D + 4.0D / 16.0D,
                        drillCenter.z
                ), origin),
                local(new Vec3(
                        drillCenter.x,
                        topY,
                        drillCenter.z
                ), origin),
                FRAME_SCALE,
                consumer
        );

        // Drill shaft.
        renderLaser(
                DRILL,
                local(new Vec3(
                        drillCenter.x,
                        drillCenter.y + 1.0D + yOffset,
                        drillCenter.z
                ), origin),
                local(new Vec3(
                        drillCenter.x,
                        drillCenter.y + yOffset,
                        drillCenter.z
                ), origin),
                FRAME_SCALE,
                consumer
        );
    }

    private static void renderFrameBox(
            Box frameBox,
            BlockPos origin,
            VertexConsumer consumer
    ) {
        Box localBox = new Box(
                frameBox.min().subtract(origin),
                frameBox.max().subtract(origin)
        );

        LaserBoxRenderer.renderLaserBoxStatic(
                localBox,
                BuildCraftLaserManager.STRIPES_WRITE,
                consumer,
                true
        );
    }

    private static Vec3 getInterpolatedDrill(
            TileQuarry tile,
            float partialTick
    ) {
        if (tile.clientDrillPos == null) {
            return null;
        }

        if (tile.prevClientDrillPos == null) {
            return tile.clientDrillPos;
        }

        return tile.prevClientDrillPos.lerp(
                tile.clientDrillPos,
                partialTick
        );
    }

    private static Vec3 local(
            Vec3 position,
            BlockPos origin
    ) {
        return position.subtract(
                origin.getX(),
                origin.getY(),
                origin.getZ()
        );
    }

    private static void renderLaser(
            LaserType type,
            Vec3 from,
            Vec3 to,
            double scale,
            VertexConsumer consumer
    ) {
        LaserData_BC8 data = new LaserData_BC8(
                type,
                from,
                to,
                scale,
                true,
                true,
                0
        );

        LaserRenderer_BC8.renderLaserStatic(data, consumer);
    }

    @Override
    public boolean shouldRenderOffScreen(TileQuarry tile) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
