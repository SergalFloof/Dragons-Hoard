package dragonshoard.pistons.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.pistons.blocks.GenericPistonBlock;
import dragonshoard.pistons.blocks.PistonExtension;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.pistons.tileEntities.TileEntityMorePistons;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;

public class MorePistonsMovingRenderer implements BlockEntityRenderer<TileEntityMorePistons> {
    private final BlockRenderDispatcher blockRenderer;

    public MorePistonsMovingRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(TileEntityMorePistons blockEntity, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float progress = blockEntity.getProgress(partialTick);
        if (progress >= 1.0F) return;

        BlockState storedState = blockEntity.getStoredBlockState();
        if (storedState == null || storedState.isAir()) return;

        Direction facing = blockEntity.getOrientation();
        float distance = blockEntity.getDistance();

        // The original renderer changed rod blocks from the interpolated
        // render progress. Keep the server tick updates for authoritative
        // world state, but mirror that finer-grained visual progression on
        // the client so rods stay synchronized with the moving head.
        updatePistonRods(blockEntity, progress, facing);
        float movement = blockEntity.isExtending()
                ? distance * (progress - 1.0F)
                : distance * (1.0F - progress);

        // Match vanilla 1.20.1 PistonMovingBlockEntity#getCollisionRelatedBlockState:
        // the head uses its short shape during the first 75% of extension,
        // and during the final 25% of retraction.
        boolean shortHead = blockEntity.isExtending()
                != (1.0F - progress < 0.25F);

        if (!blockEntity.isExtending() && blockEntity.shouldRenderHead()
                && storedState.getBlock() instanceof GenericPistonBlock piston) {
            blockRenderer.renderSingleBlock(storedState, poseStack, buffer, packedLight, packedOverlay);

            BlockState head = Blocks.PISTON_HEAD.defaultBlockState()
                    .setValue(PistonHeadBlock.FACING, facing)
                    .setValue(PistonHeadBlock.TYPE,
                            piston.isSticky() ? PistonType.STICKY : PistonType.DEFAULT)
                    .setValue(PistonHeadBlock.SHORT, shortHead);

            poseStack.pushPose();
            poseStack.translate(facing.getStepX() * movement,
                    facing.getStepY() * movement, facing.getStepZ() * movement);
            blockRenderer.renderSingleBlock(head, poseStack, buffer, packedLight, packedOverlay);
            poseStack.popPose();
            return;
        }

        BlockState renderState = storedState;
        if (storedState.getBlock() instanceof PistonExtension) {
            renderState = storedState.setValue(PistonExtension.SHORT, shortHead);
        }

        poseStack.pushPose();
        poseStack.translate(facing.getStepX() * movement,
                facing.getStepY() * movement, facing.getStepZ() * movement);
        blockRenderer.renderSingleBlock(renderState, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private void updatePistonRods(
            TileEntityMorePistons blockEntity,
            float progress,
            Direction facing) {

        if (!blockEntity.isBlockPiston() || blockEntity.getDistance() <= 0) {
            return;
        }

        Level level = blockEntity.getLevel();
        if (level == null || !level.isClientSide) {
            return;
        }

        int distance = blockEntity.getDistance();
        int moved = Math.min(distance, (int) Math.floor(progress * distance));
        BlockPos movingPos = blockEntity.getBlockPos();

        if (blockEntity.isExtending()) {
            BlockPos basePos = movingPos.relative(facing, -distance);

            // Rods grow outward from the base, stopping immediately before
            // the moving head. The head itself is rendered separately.
            for (int i = 1; i <= moved && i < distance; i++) {
                BlockPos rodPos = basePos.relative(facing, i);
                BlockState existing = level.getBlockState(rodPos);

                if (existing.isAir() || existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())) {
                    level.setBlock(
                            rodPos,
                            dragonshoard.registry.BlockReg.PISTON_ROD.get().defaultBlockState()
                                    .setValue(PistonRod.FACING, facing),
                            Block.UPDATE_CLIENTS
                    );
                }
            }
        } else {
            // Retraction removes rods from the head end toward the base,
            // using the same interpolated distance as the moving head.
            for (int i = distance; i >= distance - moved; i--) {
                if (i <= 0) {
                    continue;
                }

                BlockPos rodPos = movingPos.relative(facing, i);
                BlockState existing = level.getBlockState(rodPos);

                if (existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())
                        || existing.is(dragonshoard.registry.BlockReg.PISTON_EXTENSION.get())) {
                    level.removeBlock(rodPos, false);
                }
            }
        }
    }
}
