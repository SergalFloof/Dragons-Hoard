
package dragonshoard.misc.pipes.client.render;

import dragonshoard.api.pipes.core.IPipeBehaviourRenderer;
import dragonshoard.api.pipes.core.IPipeFlowRenderer;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.pipes.pluggable.IPlugDynamicRenderer;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.misc.pipes.client.PipeRegistryClient;
import dragonshoard.misc.pipes.core.Pipe;
import dragonshoard.misc.pipes.core.flow.PipeFlowFluids;
import dragonshoard.misc.pipes.tile.TilePipeHolder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

public class RenderPipeHolder implements BlockEntityRenderer<TilePipeHolder> {

    public RenderPipeHolder(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            TilePipeHolder holder,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (holder == null || holder.getLevel() == null) {
            return;
        }

        Pipe pipe = (Pipe) holder.getPipe();

        if (pipe == null) {
            return;
        }

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        try {
            renderPluggables(
                    holder,
                    partialTicks,
                    poseStack,
                    buffer
            );

            renderContents(
                    pipe,
                    partialTicks,
                    poseStack,
                    bufferSource,
                    buffer
            );
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderPluggables(
            TilePipeHolder holder,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer buffer
    ) {
        for (Direction direction : Direction.values()) {
            PipePluggable plug = holder.getPluggable(direction);

            if (plug == null) {
                continue;
            }

            renderPlug(
                    plug,
                    partialTicks,
                    poseStack,
                    buffer
            );
        }
    }

    private static <P extends PipePluggable> void renderPlug(
            P plug,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer buffer
    ) {
        IPlugDynamicRenderer<P> renderer =
                PipeRegistryClient.getPlugRenderer(plug);

        if (renderer != null) {
            renderer.render(
                    plug,
                    0,
                    0,
                    0,
                    partialTicks,
                    poseStack,
                    buffer
            );
        }
    }

    private static void renderContents(
            Pipe pipe,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            VertexConsumer cutoutBuffer
    ) {
        PipeFlow flow = pipe.getFlow();

        if (flow != null) {
            renderFlow(
                    flow,
                    partialTicks,
                    poseStack,
                    bufferSource,
                    cutoutBuffer
            );
        }

        PipeBehaviour behaviour = pipe.getBehaviour();

        if (behaviour != null) {
            renderBehaviour(
                    behaviour,
                    partialTicks,
                    poseStack,
                    cutoutBuffer
            );
        }
    }

    private static <F extends PipeFlow> void renderFlow(
            F flow,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            VertexConsumer cutoutBuffer
    ) {
        IPipeFlowRenderer<F> renderer =
                PipeRegistryClient.getFlowRenderer(flow);

        if (renderer != null) {
            // Fluid is a translucent surface inside the pipe, not part of
            // the cutout pipe shell. Give it the proper render layer while
            // leaving item flows and pipe behaviour on the existing layer.
            VertexConsumer flowBuffer = flow instanceof PipeFlowFluids
                    ? bufferSource.getBuffer(RenderType.translucent())
                    : cutoutBuffer;

            renderer.render(
                    flow,
                    0,
                    0,
                    0,
                    partialTicks,
                    poseStack,
                    flowBuffer
            );
        }
    }

    private static <B extends PipeBehaviour> void renderBehaviour(
            B behaviour,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer cutoutBuffer
    ) {
        IPipeBehaviourRenderer<B> renderer =
                PipeRegistryClient.getBehaviourRenderer(behaviour);

        if (renderer != null) {
            renderer.render(
                    behaviour,
                    0,
                    0,
                    0,
                    partialTicks,
                    poseStack,
                    cutoutBuffer
            );
        }
    }
}
