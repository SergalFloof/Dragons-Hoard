
package dragonshoard.arboretum.climatology;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.climatology.items.ItemHabitatScreen;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.util.TickHelper;
import dragonshoard.core.world.CoreBlockEntityUtil;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class PreviewHandlerClient {

    private static final TickHelper TICK_HELPER = new TickHelper();
    private static final PreviewRenderer RENDERER = new PreviewRenderer();

    private PreviewHandlerClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || minecraft.level == null) {
            RENDERER.clearPreview();
            return;
        }

        Level level = player.level();

        TICK_HELPER.onTick();

        if (!TICK_HELPER.updateOnInterval(100)) {
            return;
        }

        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);

        if (stack.isEmpty()
                || stack.getItem() != ItemRegistration.HABITAT_SCREEN.get()
                || !ItemHabitatScreen.isValid(stack, level)
                || !ItemHabitatScreen.isPreviewModeActive(stack)) {

            RENDERER.clearPreview();
            return;
        }

        BlockPos currentPos = ItemHabitatScreen.getPosition(stack);

        if (currentPos == null
                || player.distanceToSqr(
                        currentPos.getX(),
                        currentPos.getY(),
                        currentPos.getZ()
                ) > 128.0D * 128.0D) {

            RENDERER.clearPreview();
            return;
        }

        IClimateTransformer transformer = CoreBlockEntityUtil.getInterface(
                level,
                currentPos,
                ClimateCapabilities.CLIMATE_TRANSFORMER,
                null
        );

        if (transformer == null) {
            RENDERER.clearPreview();
            return;
        }

        RENDERER.updatePreview(
                currentPos,
                transformer.getRange(),
                transformer.isCircular()
        );
    }

    @SubscribeEvent
    public static void onWorldUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level && level.isClientSide) {
            RENDERER.clearPreview();
        }
    }

    @SubscribeEvent
    public static void onWorldRender(RenderLevelStageEvent event) {
        if (event.getStage()
                != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        RENDERER.render(event);
    }

    private static class PreviewRenderer {

        private final Set<BlockPos> previewPositions = new HashSet<>();

        private final AABB boundingBox =
                new AABB(0.125D, 0.125D, 0.125D,
                        0.875D, 0.875D, 0.875D);

        @Nullable
        private BlockPos previewOrigin;

        private int range = -1;
        private boolean circular;

        public void setPreview(
                BlockPos centerPosition,
                int range,
                boolean circular) {

            previewPositions.clear();

            for (int x = -range; x <= range; x++) {
                for (int z = -range; z <= range; z++) {

                    boolean valid;

                    if (circular) {
                        double distance = Math.round(
                                Math.sqrt(x * x + z * z)
                        );

                        valid = distance <= range
                                && distance > range - 1;
                    } else {
                        valid = x == -range
                                || x == range
                                || z == -range
                                || z == range;
                    }

                    if (valid) {
                        previewPositions.add(
                                centerPosition.offset(x, 0, z)
                        );
                    }
                }
            }

            previewOrigin = centerPosition.immutable();
            this.range = range;
            this.circular = circular;
        }

        public boolean isPreviewOrigin(BlockPos pos) {
            return pos.equals(previewOrigin);
        }

        @Nullable
        public BlockPos getPreviewOrigin() {
            return previewOrigin;
        }

        public void updatePreview(
                BlockPos centerPosition,
                int range,
                boolean circular) {

            if (!centerPosition.equals(previewOrigin)
                    || range != this.range
                    || circular != this.circular) {

                setPreview(centerPosition, range, circular);
            }
        }

        public void clearPreview() {
            previewOrigin = null;
            circular = false;
            range = -1;
            previewPositions.clear();
        }

        public void render(RenderLevelStageEvent event) {
            if (previewPositions.isEmpty()) {
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.player == null) {
                return;
            }

            PoseStack poseStack = event.getPoseStack();

            double cameraX = event.getCamera().getPosition().x;
            double cameraY = event.getCamera().getPosition().y;
            double cameraZ = event.getCamera().getPosition().z;

            poseStack.pushPose();
            poseStack.translate(-cameraX, -cameraY, -cameraZ);

            VertexConsumer consumer = minecraft.renderBuffers()
                    .bufferSource()
                    .getBuffer(RenderType.lines());

            for (BlockPos position : previewPositions) {
                AABB box = boundingBox.move(position);

                LevelRenderer.renderLineBox(
                        poseStack,
                        consumer,
                        box,
                        0.75F,
                        0.5F,
                        0.0F,
                        1.0F
                );
            }

            poseStack.popPose();

            minecraft.renderBuffers()
                    .bufferSource()
                    .endBatch(RenderType.lines());
        }
    }
}
