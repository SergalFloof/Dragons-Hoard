package dragonshoard.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import appeng.core.definitions.AEItems;

import dragonshoard.DragonsHoard;
import dragonshoard.block.entity.BECrystalGrowth;
import dragonshoard.client.render.effects.CrystalGrowthLightningFX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CrystalGrowthRenderer
        implements BlockEntityRenderer<BECrystalGrowth> {

    private static final ResourceLocation PLUG_TEXTURE =
            DragonsHoard.id(
                    "textures/block/crystal_growth/crystel_growth_chamber_plug.png"
            );

    private static final ResourceLocation INSIDE_TEXTURE =
            DragonsHoard.id(
                    "textures/block/crystal_growth/crystel_growth_chamber_plug_inside.png"
            );

    private static final float FACE_OFFSET = 0.001F;

    private static final int ANIMATION_FRAMES = 20;

    private final ItemRenderer itemRenderer;

    public CrystalGrowthRenderer(
            BlockEntityRendererProvider.Context context
    ) {
        this.itemRenderer =
                Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(
            BECrystalGrowth blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {

        int animationFrame =
                blockEntity.getAnimationFrame();

        // Keep the same render order as the known-working renderer.
        for (Direction direction : Direction.Plane.HORIZONTAL) {

            if (blockEntity.isConnected(direction)) {

                VertexConsumer plugConsumer =
                        buffer.getBuffer(
                                RenderType.entityCutoutNoCullZOffset(
                                        PLUG_TEXTURE
                                )
                        );

                renderPlug(
                        direction,
                        poseStack,
                        plugConsumer,
                        packedLight,
                        packedOverlay
                );

                VertexConsumer insideConsumer =
                        buffer.getBuffer(
                                RenderType.entityTranslucent(
                                        INSIDE_TEXTURE
                                )
                        );

                renderInside(
                        direction,
                        poseStack,
                        insideConsumer,
                        packedLight,
                        packedOverlay,
                        animationFrame
                );
            }
        }

        /*
         * The Service Crystal is only visible while
         * the Crystal Growth Chamber is working.
         */
        if (blockEntity.isWorking()) {
        	/*
        	CrystalGrowthLightningFX.renderLightning(
                    poseStack,
                    buffer,
                    blockEntity.getLevel().getGameTime()
            );
        	 */
            renderServiceCrystal(
                    blockEntity,
                    partialTick,
                    poseStack,
                    buffer,
                    packedLight,
                    packedOverlay
            );
        }
    }
    
    

    private void renderServiceCrystal(
            BECrystalGrowth blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack crystal =
                new ItemStack(
                        AEItems.CERTUS_QUARTZ_CRYSTAL.asItem()
                );

        poseStack.pushPose();

        /*
         * Move to the exact center of the chamber.
         */
        poseStack.translate(
                0.5F,
                0.5F,
                0.5F
        );

        /*
         * Make the crystal slowly float up and down.
         */
        float time =
                (blockEntity.getLevel().getGameTime()
                        + partialTick)
                        * 0.05F;

        float bob =
                (float) Math.sin(time) * 0.05F;

        poseStack.translate(
                0.0F,
                bob,
                0.0F
        );

        /*
         * Slowly rotate the crystal.
         */
        poseStack.mulPose(
                com.mojang.math.Axis.YP.rotation(
                        time
                )
        );

        /*
         * Scale the crystal down so it fits
         * inside the Crystal Growth Chamber.
         */
        poseStack.scale(
                0.5F,
                0.5F,
                0.5F
        );

        itemRenderer.renderStatic(
                crystal,
                ItemDisplayContext.GROUND,
                packedLight,
                packedOverlay,
                poseStack,
                buffer,
                blockEntity.getLevel(),
                0
        );

        poseStack.popPose();
    }

    private void renderPlug(
            Direction direction,
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();

        Matrix4f matrix =
                poseStack.last().pose();

        switch (direction) {

            case NORTH -> renderNorth(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay
            );

            case SOUTH -> renderSouth(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay
            );

            case EAST -> renderEast(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay
            );

            case WEST -> renderWest(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay
            );

            default -> {
            }
        }

        poseStack.popPose();
    }

    private void renderNorth(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        float z = -FACE_OFFSET;

        vertex(
                matrix, consumer,
                0, 1, z,
                0, 0,
                0, 0, -1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                0, 0, z,
                0, 1,
                0, 0, -1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                1, 0, z,
                1, 1,
                0, 0, -1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                1, 1, z,
                1, 0,
                0, 0, -1,
                packedLight, packedOverlay
        );
    }

    private void renderSouth(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        float z = 1.0F + FACE_OFFSET;

        vertex(
                matrix, consumer,
                1, 1, z,
                0, 0,
                0, 0, 1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                1, 0, z,
                0, 1,
                0, 0, 1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                0, 0, z,
                1, 1,
                0, 0, 1,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                0, 1, z,
                1, 0,
                0, 0, 1,
                packedLight, packedOverlay
        );
    }

    private void renderEast(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        float x = 1.0F + FACE_OFFSET;

        vertex(
                matrix, consumer,
                x, 1, 1,
                0, 0,
                1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 0, 1,
                0, 1,
                1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 0, 0,
                1, 1,
                1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 1, 0,
                1, 0,
                1, 0, 0,
                packedLight, packedOverlay
        );
    }

    private void renderWest(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        float x = -FACE_OFFSET;

        vertex(
                matrix, consumer,
                x, 1, 0,
                0, 0,
                -1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 0, 0,
                0, 1,
                -1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 0, 1,
                1, 1,
                -1, 0, 0,
                packedLight, packedOverlay
        );

        vertex(
                matrix, consumer,
                x, 1, 1,
                1, 0,
                -1, 0, 0,
                packedLight, packedOverlay
        );
    }

    private void renderInside(
            Direction direction,
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        poseStack.pushPose();

        Matrix4f matrix =
                poseStack.last().pose();

        switch (direction) {

            case NORTH -> renderInsideNorth(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay,
                    animationFrame
            );

            case SOUTH -> renderInsideSouth(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay,
                    animationFrame
            );

            case EAST -> renderInsideEast(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay,
                    animationFrame
            );

            case WEST -> renderInsideWest(
                    matrix,
                    consumer,
                    packedLight,
                    packedOverlay,
                    animationFrame
            );

            default -> {
            }
        }

        poseStack.popPose();
    }

    private void renderInsideNorth(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        float z = 0.01F;

        animatedVertex(
                matrix, consumer,
                0, 1, z,
                0, 0,
                0, 0, 1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                1, 1, z,
                1, 0,
                0, 0, 1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                1, 0, z,
                1, 1,
                0, 0, 1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                0, 0, z,
                0, 1,
                0, 0, 1,
                packedLight, packedOverlay,
                animationFrame
        );
    }

    private void renderInsideSouth(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        float z = 0.99F;

        animatedVertex(
                matrix, consumer,
                1, 1, z,
                0, 0,
                0, 0, -1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                0, 1, z,
                1, 0,
                0, 0, -1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                0, 0, z,
                1, 1,
                0, 0, -1,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                1, 0, z,
                0, 1,
                0, 0, -1,
                packedLight, packedOverlay,
                animationFrame
        );
    }

    private void renderInsideEast(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        float x = 0.99F;

        animatedVertex(
                matrix, consumer,
                x, 1, 0,
                0, 0,
                -1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 1, 1,
                1, 0,
                -1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 0, 1,
                1, 1,
                -1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 0, 0,
                0, 1,
                -1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );
    }

    private void renderInsideWest(
            Matrix4f matrix,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        float x = 0.01F;

        animatedVertex(
                matrix, consumer,
                x, 1, 1,
                0, 0,
                1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 1, 0,
                1, 0,
                1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 0, 0,
                1, 1,
                1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );

        animatedVertex(
                matrix, consumer,
                x, 0, 1,
                0, 1,
                1, 0, 0,
                packedLight, packedOverlay,
                animationFrame
        );
    }

    private float animationV(
            float v,
            int animationFrame
    ) {
        return (animationFrame + v)
                / ANIMATION_FRAMES;
    }

    private void animatedVertex(
            Matrix4f matrix,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            float u,
            float v,
            float nx,
            float ny,
            float nz,
            int packedLight,
            int packedOverlay,
            int animationFrame
    ) {
        Matrix3f normalMatrix =
                new Matrix3f(matrix);

        consumer.vertex(matrix, x, y, z)
                .color(255, 255, 255, 255)
                .uv(
                        u,
                        animationV(
                                v,
                                animationFrame
                        )
                )
                .overlayCoords(packedOverlay)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(
                        normalMatrix,
                        nx, ny, nz
                )
                .endVertex();
    }

    private void vertex(
            Matrix4f matrix,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            float u,
            float v,
            float nx,
            float ny,
            float nz,
            int packedLight,
            int packedOverlay
    ) {
        Matrix3f normalMatrix =
                new Matrix3f(matrix);

        consumer.vertex(matrix, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(packedOverlay)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(
                        normalMatrix,
                        nx, ny, nz
                )
                .endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(
            BECrystalGrowth blockEntity
    ) {
        return true;
    }
}