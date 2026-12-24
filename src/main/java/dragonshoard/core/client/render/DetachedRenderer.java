package dragonshoard.core.client.render;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;

public enum DetachedRenderer {
    INSTANCE;

    @FunctionalInterface
    public interface IDetachedRenderer {
        void render(
                Player player,
                float partialTicks,
                PoseStack poseStack,
                MultiBufferSource bufferSource
        );
    }

    @FunctionalInterface
    public interface IGLPost {
        void glPost(PoseStack poseStack);
    }

    @FunctionalInterface
    public interface IGlPre {
        void glPre(
                Player player,
                float partialTicks,
                PoseStack poseStack
        );
    }

    public enum RenderMatrixType implements IGlPre, IGLPost {
        FROM_PLAYER(null, null),
        FROM_WORLD_ORIGIN(
                DetachedRenderer::fromWorldOriginPre,
                DetachedRenderer::fromWorldOriginPost
        );

        private final IGlPre pre;
        private final IGLPost post;

        RenderMatrixType(IGlPre pre, IGLPost post) {
            this.pre = pre;
            this.post = post;
        }

        @Override
        public void glPre(
                Player player,
                float partialTicks,
                PoseStack poseStack
        ) {
            if (pre != null) {
                pre.glPre(player, partialTicks, poseStack);
            }
        }

        @Override
        public void glPost(PoseStack poseStack) {
            if (post != null) {
                post.glPost(poseStack);
            }
        }
    }

    private final Map<RenderMatrixType, List<IDetachedRenderer>> renders =
            new EnumMap<>(RenderMatrixType.class);

    DetachedRenderer() {
        for (RenderMatrixType type : RenderMatrixType.values()) {
            renders.put(type, new ArrayList<>());
        }

        MinecraftForge.EVENT_BUS.addListener(this::onRenderLevelStage);
    }

    public void addRenderer(
            RenderMatrixType type,
            IDetachedRenderer renderer
    ) {
        if (type == null || renderer == null) {
            throw new IllegalArgumentException(
                    "Render type and renderer must not be null."
            );
        }

        renders.get(type).add(renderer);
    }

    public void removeRenderer(
            RenderMatrixType type,
            IDetachedRenderer renderer
    ) {
        List<IDetachedRenderer> renderers = renders.get(type);

        if (renderers != null) {
            renderers.remove(renderer);
        }
    }

    private void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage()
                != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || minecraft.level == null) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource =
                minecraft.renderBuffers().bufferSource();

        float partialTicks = event.getPartialTick();

        for (RenderMatrixType type : RenderMatrixType.values()) {
            List<IDetachedRenderer> renderers = renders.get(type);

            if (renderers.isEmpty()) {
                continue;
            }

            poseStack.pushPose();

            try {
                type.glPre(player, partialTicks, poseStack);

                for (IDetachedRenderer renderer :
                        new ArrayList<>(renderers)) {
                    renderer.render(
                            player,
                            partialTicks,
                            poseStack,
                            bufferSource
                    );
                }

                type.glPost(poseStack);
            } finally {
                poseStack.popPose();
            }
        }

        bufferSource.endBatch();
    }

    public static void fromWorldOriginPre(
            Player player,
            float partialTicks,
            PoseStack poseStack
    ) {
        Vec3 cameraPosition =
                Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

        poseStack.translate(
                -cameraPosition.x,
                -cameraPosition.y,
                -cameraPosition.z
        );
    }

    public static void fromWorldOriginPost(PoseStack poseStack) {
        // The render-stage pose stack is restored by the caller.
    }
}