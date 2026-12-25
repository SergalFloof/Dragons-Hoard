
package dragonshoard.misc.pipes.client.render;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dragonshoard.api.pipes.core.IPipeFlowRenderer;
import dragonshoard.misc.pipes.core.flow.PipeFlowItems;
import dragonshoard.misc.pipes.core.flow.TravellingItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public enum PipeFlowRendererItems implements IPipeFlowRenderer<PipeFlowItems> {
    INSTANCE;

    private static final float COLOUR_BOX_SIZE = 0.2F;

    @Override
    public void render(
            PipeFlowItems flow,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    ) {
        if (flow == null || flow.pipe == null) {
            return;
        }

        Level level = flow.pipe.getHolder().getPipeWorld();

        if (level == null) {
            return;
        }

        long gameTime = level.getGameTime();
        BlockPos pipePos = flow.pipe.getHolder().getPipePos();
        int packedLight = LevelRenderer.getLightColor(level, pipePos);

        List<TravellingItem> items = flow.getAllItemsForRender();

        Minecraft minecraft = Minecraft.getInstance();

        for (TravellingItem item : items) {
            Vec3 position = item.getRenderPosition(
                    BlockPos.ZERO,
                    gameTime,
                    partialTicks,
                    flow
            );

            poseStack.pushPose();

            try {
                poseStack.translate(
                        x + position.x,
                        y + position.y,
                        z + position.z
                );

                Direction direction = item.getRenderDirection(
                        gameTime,
                        partialTicks
                );

                if (direction != null) {
                    switch (direction.getAxis()) {
                        case X -> poseStack.mulPose(
                                Axis.YP.rotationDegrees(90.0F)
                        );
                        case Y -> poseStack.mulPose(
                                Axis.XP.rotationDegrees(90.0F)
                        );
                        case Z -> {
                        }
                    }
                }

                ItemStack stack = item.clientItemLink.get();

                if (stack != null && !stack.isEmpty()) {
                    stack = stack.copy();

                    if (item.stackSize > 0) {
                        stack.setCount(Math.min(
                                item.stackSize,
                                stack.getMaxStackSize()
                        ));
                    }

                    minecraft.getItemRenderer().renderStatic(
                            stack,
                            ItemDisplayContext.GROUND,
                            packedLight,
                            OverlayTexture.NO_OVERLAY,
                            poseStack,
                            minecraft.renderBuffers().bufferSource(),
                            level,
                            0
                    );
                }

                if (item.colour != null) {
                    renderColourBox(
                            poseStack,
                            vertexConsumer,
                            item.colour,
                            packedLight
                    );
                }
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static void renderColourBox(
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            DyeColor colour,
            int packedLight
    ) {
        float red = colour.getTextureDiffuseColors()[0];
        float green = colour.getTextureDiffuseColors()[1];
        float blue = colour.getTextureDiffuseColors()[2];

        float min = -COLOUR_BOX_SIZE;
        float max = COLOUR_BOX_SIZE;

        PoseStack.Pose pose = poseStack.last();

        // North
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                0, 0, -1,
                min, min, min,
                max, min, min,
                max, max, min,
                min, max, min);

        // South
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                0, 0, 1,
                max, min, max,
                min, min, max,
                min, max, max,
                max, max, max);

        // West
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                -1, 0, 0,
                min, min, max,
                min, min, min,
                min, max, min,
                min, max, max);

        // East
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                1, 0, 0,
                max, min, min,
                max, min, max,
                max, max, max,
                max, max, min);

        // Down
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                0, -1, 0,
                min, min, max,
                max, min, max,
                max, min, min,
                min, min, min);

        // Up
        face(vertexConsumer, pose, packedLight,
                red, green, blue,
                0, 1, 0,
                min, max, min,
                max, max, min,
                max, max, max,
                min, max, max);
    }

    private static void face(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            int packedLight,
            float red,
            float green,
            float blue,
            float normalX,
            float normalY,
            float normalZ,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4
    ) {
        vertex(consumer, pose, packedLight, red, green, blue,
                normalX, normalY, normalZ, x1, y1, z1);
        vertex(consumer, pose, packedLight, red, green, blue,
                normalX, normalY, normalZ, x2, y2, z2);
        vertex(consumer, pose, packedLight, red, green, blue,
                normalX, normalY, normalZ, x3, y3, z3);
        vertex(consumer, pose, packedLight, red, green, blue,
                normalX, normalY, normalZ, x4, y4, z4);
    }

    private static void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            int packedLight,
            float red,
            float green,
            float blue,
            float normalX,
            float normalY,
            float normalZ,
            float x,
            float y,
            float z
    ) {
        consumer.vertex(pose.pose(), x, y, z)
                .color(red, green, blue, 1.0F)
                .uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(pose.normal(), normalX, normalY, normalZ)
                .endVertex();
    }
}
