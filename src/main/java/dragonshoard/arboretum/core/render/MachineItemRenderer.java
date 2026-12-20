package dragonshoard.arboretum.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dragonshoard.arboretum.apiculture.render.ModelAnalyzer;
import dragonshoard.arboretum.core.models.ModelEscritoire;
import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Shared item renderer for Forestry machines that use custom block-entity
 * renderers in the world.
 */
@OnlyIn(Dist.CLIENT)
public final class MachineItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ForestryResource ESCRITOIRE_TEXTURE =
            new ForestryResource("textures/block/escritoire.png");

    private static MachineItemRenderer instance;

    private final ModelAnalyzer analyzerModel;
    private final ModelEscritoire escritoireModel;

    private MachineItemRenderer(
            BlockEntityRenderDispatcher dispatcher,
            EntityModelSet modelSet
    ) {
        super(dispatcher, modelSet);

        analyzerModel = new ModelAnalyzer("textures/block/analyzer_");
        escritoireModel = new ModelEscritoire();
    }

    /**
     * Forge expects a single shared custom item renderer instance.
     */
    public static MachineItemRenderer getInstance() {
        if (instance == null) {
            Minecraft minecraft = Minecraft.getInstance();
            instance = new MachineItemRenderer(
                    minecraft.getBlockEntityRenderDispatcher(),
                    minecraft.getEntityModels()
            );
        }

        return instance;
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (stack.is(BlockRegistration.ANALYZER.get().asItem())) {
            renderAnalyzer(poseStack, bufferSource, packedLight, packedOverlay);
        } /*else if (stack.is(BlockRegistration.ESCRITOIRE.get().asItem())) {
            renderEscritoire(poseStack, bufferSource, packedLight, packedOverlay);
        }*/
    }

    private void renderAnalyzer(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();

        // ModelAnalyzer uses block-local 0..16 coordinates.
        poseStack.translate(0.45D, -0.40D, -0.5D);
        analyzerModel.render(
                Direction.SOUTH,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay
        );

        poseStack.popPose();
    }

    private void renderEscritoire(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();

        // Match the placement and orientation used by RenderEscritoire.
        // ModelPart already converts model pixels to block units, so no
        // additional 1/16 scale should be applied here.
        poseStack.translate(0.5D, 0.875D, 0.5D);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));

        VertexConsumer vertexConsumer =
                bufferSource.getBuffer(RenderType.entityCutout(ESCRITOIRE_TEXTURE));

        escritoireModel.render(
                poseStack,
                vertexConsumer,
                packedLight,
                OverlayTexture.NO_OVERLAY
        );

        poseStack.popPose();
    }
}
