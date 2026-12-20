
package dragonshoard.arboretum.core.multiblock;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.core.util.Log;
import dragonshoard.core.world.CoreBlockEntityUtil;

@OnlyIn(Dist.CLIENT)
public class MultiblockEventHandlerClient {

    @SubscribeEvent
    public void onGameOverlay(RenderGuiOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || !GeneticsUtil.hasNaturalistEye(player)) {
            return;
        }

        if (minecraft.screen != null) {
            return;
        }

        // Draw after the crosshair overlay, keeping the original
        // tooltip positioning relative to the center of the screen.
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) {
            return;
        }

        
        if (!(minecraft.hitResult instanceof BlockHitResult blockHit)
                || minecraft.level == null) {
            return;
        }

        BlockPos pos = blockHit.getBlockPos();


        if (pos == null || minecraft.level == null) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;

        CoreBlockEntityUtil.actOnTile(
                minecraft.level,
                pos,
                IMultiblockComponent.class,
                component -> {
                    IMultiblockController controller =
                            component.getMultiblockLogic().getController();

                    if (controller == null) {
                        return;
                    }

                    String lastValidationError =
                            controller.getLastValidationError();

                    if (lastValidationError != null) {
                        Component message = Component.literal(lastValidationError)
                                .withStyle(
                                        ChatFormatting.DARK_RED,
                                        ChatFormatting.ITALIC
                                );

                        graphics.drawWordWrap(
                                font,
                                message,
                                graphics.guiWidth() / 2 + 35,
                                graphics.guiHeight() / 2 - 25,
                                128,
                                0xFFFFFF
                        );
                    }
                }
        );
    }

    @SubscribeEvent
    public void onWorldRenderLast(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        Level level = minecraft.level;

        if (player == null || level == null
                || !GeneticsUtil.hasNaturalistEye(player)) {
            return;
        }

        try {
            Set<IMultiblockControllerInternal> controllers =
                    MultiblockRegistry.getControllersFromWorld(level);

            if (controllers.isEmpty()) {
                return;
            }

            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource bufferSource =
                    minecraft.renderBuffers().bufferSource();

            VertexConsumer lines =
                    bufferSource.getBuffer(RenderType.lines());

            VertexConsumer filled =
                    bufferSource.getBuffer(RenderType.debugFilledBox());

            for (IMultiblockController controller : controllers) {
                if (controller == null) {
                    continue;
                }

                BlockPos errorPosition =
                        controller.getLastValidationErrorPosition();

                if (errorPosition == null
                        || !level.hasChunkAt(errorPosition)
                        || player.distanceToSqr(
                                errorPosition.getX() + 0.5D,
                                errorPosition.getY() + 0.5D,
                                errorPosition.getZ() + 0.5D
                        ) >= 64.0D) {
                    continue;
                }

                AABB box = new AABB(errorPosition);

                // Red outline.
                LevelRenderer.renderLineBox(
                        poseStack,
                        lines,
                        box,
                        1.0F,
                        0.0F,
                        0.0F,
                        0.25F
                );

                // Translucent red fill.
                LevelRenderer.addChainedFilledBoxVertices(
                        poseStack,
                        filled,
                        box.minX,
                        box.minY,
                        box.minZ,
                        box.maxX,
                        box.maxY,
                        box.maxZ,
                        1.0F,
                        0.0F,
                        0.0F,
                        0.125F
                );
            }

            bufferSource.endBatch(RenderType.lines());
            bufferSource.endBatch(RenderType.debugFilledBox());

        } catch (Exception e) {
            Log.error(
                    "Failed to render the position of a multiblock exception.",
                    e
            );
        }
    }
}
