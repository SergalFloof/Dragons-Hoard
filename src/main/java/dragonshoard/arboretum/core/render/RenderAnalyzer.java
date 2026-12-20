package dragonshoard.arboretum.core.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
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
import com.mojang.math.Axis;

import dragonshoard.arboretum.apiculture.render.ModelAnalyzer;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;

public class RenderAnalyzer implements BlockEntityRenderer<TileAnalyzer> {

    private static final float DISPLAY_ITEM_SCALE = 0.5F;
    private static final float ROTATION_DEGREES_PER_TICK = 2.0F;
    private static final float BOB_HEIGHT = 0.1F;
    private static final float BOB_SPEED = 0.1F;

    private final ModelAnalyzer model;

    public RenderAnalyzer(BlockEntityRendererProvider.Context context, String baseTexture) {
        this.model = new ModelAnalyzer(baseTexture);
    }

    @Override
    public void render(
            TileAnalyzer analyzer,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        Level level = analyzer.getLevel();
        if (level == null || !level.hasChunkAt(analyzer.getBlockPos())) {
            return;
        }

        BlockState blockState = analyzer.getBlockState();

        if (!(blockState.getBlock() instanceof BlockBase)) {
            return;
        }

        Direction facing = blockState.getValue(BlockBase.FACING);
        ItemStack displayStack = analyzer.getIndividualOnDisplay();

        poseStack.pushPose();

        model.render(
                facing,
                poseStack,
                bufferSource,
                LevelRenderer.getLightColor(level, analyzer.getBlockPos().above()),
                packedOverlay
        );

        if (!displayStack.isEmpty()) {
            poseStack.pushPose();

            float age = level.getGameTime() + partialTick;
            float bobOffset = (float) Math.sin(age * BOB_SPEED) * BOB_HEIGHT;

            poseStack.translate(0.5D, 0.5D + bobOffset, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * ROTATION_DEGREES_PER_TICK));
            poseStack.scale(
                    DISPLAY_ITEM_SCALE,
                    DISPLAY_ITEM_SCALE,
                    DISPLAY_ITEM_SCALE
            );

            ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();

            itemRenderer.renderStatic(
                    displayStack,
                    ItemDisplayContext.FIXED,
                    LevelRenderer.getLightColor(level, analyzer.getBlockPos().above()),
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    bufferSource,
                    level,
                    0
            );

            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
