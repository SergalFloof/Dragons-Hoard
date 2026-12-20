
package dragonshoard.arboretum.core.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.models.ModelEscritoire;
import dragonshoard.arboretum.core.tiles.TileEscritoire;

public class RenderEscritoire implements BlockEntityRenderer<TileEscritoire> {

    private static final net.minecraft.resources.ResourceLocation TEXTURE =
            new ForestryResource(
                    "textures/block/escritoire.png"
            );

    private final ModelEscritoire modelEscritoire;

    public RenderEscritoire(BlockEntityRendererProvider.Context context) {
        this.modelEscritoire = new ModelEscritoire();
    }

    @Override
    public void render(
            TileEscritoire escritoire,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Level level = escritoire.getLevel();

        if (level == null || !level.hasChunkAt(escritoire.getBlockPos())) {
            return;
        }

        BlockState blockState = escritoire.getBlockState();

        if (!(blockState.getBlock() instanceof BlockBase)) {
            return;
        }

        Direction facing = blockState.getValue(BlockBase.FACING);

        poseStack.pushPose();

        poseStack.translate(0.5D, 0.875D, 0.5D);

        // Preserve the original model's orientation.
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));

        switch (facing) {
            case EAST:
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                break;

            case NORTH:
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                break;

            case WEST:
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                break;

            case SOUTH:
            default:
                break;
        }

        VertexConsumer vertexConsumer =
                bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));

        modelEscritoire.render(
                poseStack,
                vertexConsumer,
                LevelRenderer.getLightColor(level, escritoire.getBlockPos().above()),
                OverlayTexture.NO_OVERLAY
        );

        poseStack.popPose();

        ItemStack displayStack = escritoire.getIndividualOnDisplay();

        if (displayStack.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        poseStack.translate(0.5D, 0.6D, 0.5D);
        poseStack.scale(0.75F, 0.75F, 0.75F);

        ItemRenderer itemRenderer =
                Minecraft.getInstance().getItemRenderer();

        itemRenderer.renderStatic(
                displayStack,
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                level,
                0
        );

        poseStack.popPose();
    }
}
