package dragonshoard.pistons.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import dragonshoard.pistons.blocks.ExtendedPistonBlock;
import dragonshoard.pistons.blocks.PistonExtension;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.pistons.util.MultiPistonBlockEntity;
import dragonshoard.registry.BlockReg;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class MultiPistonRenderer implements BlockEntityRenderer<MultiPistonBlockEntity> {

    private final BlockRenderDispatcher blockRenderer;

    public MultiPistonRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(
            MultiPistonBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay) {

        float progress = be.getInterpolatedProgress(partialTick);
        if (progress >= 1.0F) {
            return;
        }

        BlockState storedState = be.getStoredState();
        if (storedState == null || storedState.isAir()) {
            return;
        }

        Direction facing = be.getFacing();
        int distance = be.getTravelDistance();
        boolean extending = be.isExtending();

        // Offset relative to the destination block position:
        // Extending: starts at -distance and slides forward to 0
        // Retracting: starts at +distance and slides backward to 0
        float offset = extending
                ? distance * (progress - 1.0F)
                : distance * (1.0F - progress);

        boolean shortHead = extending != (1.0F - progress < 0.25F);

        // 1. Retracting base: render the stationary base + sliding head + trailing rods
        if (!extending && be.isHeadCarrier() && storedState.getBlock() instanceof ExtendedPistonBlock piston) {
            blockRenderer.renderSingleBlock(storedState, poseStack, buffer, packedLight, packedOverlay);

            BlockState headState = BlockReg.PISTON_EXTENSION.get().defaultBlockState()
                    .setValue(PistonExtension.FACING, facing)
                    .setValue(PistonExtension.STICKY, piston.isSticky())
                    .setValue(PistonExtension.SHORT, shortHead);

            renderOffsetBlock(headState, facing, offset, poseStack, buffer, packedLight, packedOverlay);
            renderTrailingRods(facing, offset, distance, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        // 2. Extending head or pushed block
        BlockState renderState = storedState;
        if (storedState.getBlock() instanceof PistonExtension) {
            renderState = storedState.setValue(PistonExtension.SHORT, shortHead);
        }

        renderOffsetBlock(renderState, facing, offset, poseStack, buffer, packedLight, packedOverlay);

        // 3. Draw intermediate rod segments behind the extending head so there is never a gap
        if (extending && be.isHeadCarrier() && distance > 1) {
            renderTrailingRods(facing, offset, distance, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    private void renderTrailingRods(
            Direction facing,
            float headOffset,
            int maxDistance,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay) {

        BlockState rodState = BlockReg.PISTON_ROD.get().defaultBlockState()
                .setValue(PistonRod.FACING, facing);

        // Current extension length in blocks from the base
        float currentSpan = maxDistance + headOffset;

        for (int i = 1; i < maxDistance; i++) {
            float rodOffset = headOffset - i;
            // Only draw rod segments that have emerged outside the piston base
            if (currentSpan > i) {
                renderOffsetBlock(rodState, facing, rodOffset, poseStack, buffer, packedLight, packedOverlay);
            }
        }
    }

    private void renderOffsetBlock(
            BlockState state,
            Direction facing,
            float offset,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay) {

        poseStack.pushPose();
        poseStack.translate(
                facing.getStepX() * offset,
                facing.getStepY() * offset,
                facing.getStepZ() * offset
        );
        blockRenderer.renderSingleBlock(state, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
