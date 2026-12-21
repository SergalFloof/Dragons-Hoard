package dragonshoard.computers.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dragonshoard.computers.shared.peripheral.cardsystem.ItemCard;
import dragonshoard.computers.shared.peripheral.cardsystem.TileRFIDWriter;
import dragonshoard.computers.shared.registry.ItemRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix3f;

public class TileEntityRFIDWriterRenderer
    implements BlockEntityRenderer<TileRFIDWriter>
{
    private static final ResourceLocation[] RUN_FRAMES =
        new ResourceLocation[12];

    private static final ResourceLocation[] PROGRESS_FRAMES =
        new ResourceLocation[12];

    private static final ResourceLocation[] HALT_FRAMES =
        new ResourceLocation[2];

    private static final ResourceLocation RUN_OFF =
        texture("rfid_writer_run_off");

    private static final ResourceLocation COVER_TOP =
        texture("rfid_writer_cover_top");

    private static final ResourceLocation COVER_LONG =
        texture("rfid_writer_cover_long");

    private static final ResourceLocation COVER_SHORT =
        texture("rfid_writer_cover_short");

    static
    {
        for (int i = 0; i < 12; i++)
        {
            RUN_FRAMES[i] = texture("rfid_writer_run_" + i);
            PROGRESS_FRAMES[i] = texture("rfid_writer_bar_" + i);
        }

        for (int i = 0; i < 2; i++)
        {
            HALT_FRAMES[i] = texture("rfid_writer_run_halt_" + i);
        }
    }

    public TileEntityRFIDWriterRenderer(
        BlockEntityRendererProvider.Context context
    )
    {
    }

    private static ResourceLocation texture(String name)
    {
        return new ResourceLocation(
            "dragons_computers",
            "textures/block/" + name + ".png"
        );
    }

    @Override
    public void render(
        TileRFIDWriter writer,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        if (writer == null || writer.getLevel() == null)
        {
            return;
        }

        poseStack.pushPose();

        try
        {
            Direction facing = writer.getDirection();

            float rotation;

            switch (facing)
            {
                case SOUTH:
                    rotation = 180.0F;
                    break;

                case WEST:
                    rotation = 90.0F;
                    break;

                case EAST:
                    rotation = -90.0F;
                    break;

                case NORTH:
                default:
                    rotation = 0.0F;
                    break;
            }

            // Rotate the dynamic parts to match the block's facing.
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
            poseStack.translate(-0.5, 0.0, -0.5);

            renderIndicators(
                writer,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay
            );

            renderCard(
                writer,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay
            );

            renderCover(
                writer,
                partialTick,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay
            );
        }
        finally
        {
            poseStack.popPose();
        }
    }

    // ---------------------------------------------------------------------
    // Running and progress indicators
    // ---------------------------------------------------------------------

    private void renderIndicators(
        TileRFIDWriter writer,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        long gameTime = writer.getLevel().getGameTime();

        ResourceLocation runTexture;

        if (writer.getAnim() == 0)
        {
            runTexture = RUN_OFF;
        }
        else if (writer.getAnim() == 2)
        {
            int frame = (int)((gameTime / 3) % 12);
            runTexture = RUN_FRAMES[frame];
        }
        else
        {
            int frame = (int)((gameTime / 8) % 2);
            runTexture = HALT_FRAMES[frame];
        }

        int progress = Math.max(
            0,
            Math.min(11, writer.getVisualProgress())
        );

        ResourceLocation progressTexture =
            PROGRESS_FRAMES[progress];

        poseStack.pushPose();

        // The writer's top is 9 pixels above its bottom.
        poseStack.translate(0.0, 9.0 / 16.0 + 0.001, 0.0);

        renderTopTexture(
            runTexture,
            poseStack,
            bufferSource,
            LightTexture.FULL_BRIGHT,
            packedOverlay
        );

        renderTopTexture(
            progressTexture,
            poseStack,
            bufferSource,
            LightTexture.FULL_BRIGHT,
            packedOverlay
        );

        poseStack.popPose();
    }

    private void renderTopTexture(
        ResourceLocation texture,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        VertexConsumer consumer =
            bufferSource.getBuffer(RenderType.entityCutout(texture));

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float y = 0.0F;

        vertex(consumer, matrix, normal,
            0, y, 0, 0, 0, packedLight, packedOverlay);

        vertex(consumer, matrix, normal,
            0, y, 1, 0, 1, packedLight, packedOverlay);

        vertex(consumer, matrix, normal,
            1, y, 1, 1, 1, packedLight, packedOverlay);

        vertex(consumer, matrix, normal,
            1, y, 0, 1, 0, packedLight, packedOverlay);
    }

    // ---------------------------------------------------------------------
    // RFID card
    // ---------------------------------------------------------------------

    private void renderCard(
        TileRFIDWriter writer,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        if (writer.getVisualCardColour() < 0)
        {
            return;
        }

        ItemStack card =
            new ItemStack(
                ItemRegistration
                    .RFID_CARD.get()
            );

        ItemCard
            .setColor(card, writer.getVisualCardColour());

        poseStack.pushPose();

        poseStack.translate(
            11.0 / 16.0,
            9.0 / 16.0 + 0.002,
            8.5 / 16.0
        );

        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(0.25F, 0.25F, 0.25F);

        Minecraft.getInstance().getItemRenderer().renderStatic(
            card,
            ItemDisplayContext.FIXED,
            LightTexture.FULL_BRIGHT,
            packedOverlay,
            poseStack,
            bufferSource,
            writer.getLevel(),
            0
        );

        poseStack.popPose();
    }

    // ---------------------------------------------------------------------
    // Animated glass cover
    // ---------------------------------------------------------------------

    private void renderCover(
        TileRFIDWriter writer,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        float closed = writer.getLidClosedAmount(partialTick);

        poseStack.pushPose();

        // Hinge position, matching the original renderer.
        poseStack.translate(
            8.0 / 16.0,
            9.0 / 16.0 + 0.001,
            5.0 / 16.0
        );

        // Rotate the cover around its hinge.
        poseStack.mulPose(
            Axis.XP.rotationDegrees(-90.0F + 90.0F * closed)
        );

        // Cover dimensions: 6 x 5 x 7 pixels.
        float width = 6.0F / 16.0F;
        float height = 5.0F / 16.0F;
        float depth = 7.0F / 16.0F;

        renderCoverBox(
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            width,
            height,
            depth
        );

        poseStack.popPose();
    }

    private void renderCoverBox(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        float width,
        float height,
        float depth
    )
    {
        // The original cover uses three separate textures.
        // The long and short textures are used on the sides.
        renderCoverFace(
            COVER_SHORT,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            0, 0, 0,
            width, 0, 0,
            width, height, 0,
            0, height, 0
        );

        renderCoverFace(
            COVER_SHORT,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            0, 0, depth,
            width, 0, depth,
            width, height, depth,
            0, height, depth
        );

        renderCoverFace(
            COVER_LONG,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            0, 0, 0,
            0, 0, depth,
            0, height, depth,
            0, height, 0
        );

        renderCoverFace(
            COVER_LONG,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            width, 0, 0,
            width, 0, depth,
            width, height, depth,
            width, height, 0
        );

        renderCoverFace(
            COVER_TOP,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            0, height, 0,
            0, height, depth,
            width, height, depth,
            width, height, 0
        );
    }

    private void renderCoverFace(
        ResourceLocation texture,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float x3, float y3, float z3,
        float x4, float y4, float z4
    )
    {
        VertexConsumer consumer =
            bufferSource.getBuffer(RenderType.entityTranslucent(texture));

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        vertex(consumer, matrix, normal,
            x1, y1, z1, 0, 0, packedLight, packedOverlay, 192);

        vertex(consumer, matrix, normal,
            x2, y2, z2, 1, 0, packedLight, packedOverlay, 192);

        vertex(consumer, matrix, normal,
            x3, y3, z3, 1, 1, packedLight, packedOverlay, 192);

        vertex(consumer, matrix, normal,
            x4, y4, z4, 0, 1, packedLight, packedOverlay, 192);
    }

    // ---------------------------------------------------------------------
    // Vertex helper
    // ---------------------------------------------------------------------

    private static void vertex(
        VertexConsumer consumer,
        Matrix4f matrix,
        Matrix3f normal,
        float x,
        float y,
        float z,
        float u,
        float v,
        int packedLight,
        int packedOverlay
    )
    {
        vertex(
            consumer,
            matrix,
            normal,
            x,
            y,
            z,
            u,
            v,
            packedLight,
            packedOverlay,
            255
        );
    }

    private static void vertex(
        VertexConsumer consumer,
        Matrix4f matrix,
        Matrix3f normal,
        float x,
        float y,
        float z,
        float u,
        float v,
        int packedLight,
        int packedOverlay,
        int alpha
    )
    {
        consumer.vertex(matrix, x, y, z)
            .color(255, 255, 255, alpha)
            .uv(u, v)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }
}