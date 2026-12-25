
package dragonshoard.api.pipes.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public interface IPipeFlowRenderer<F extends PipeFlow> {

    void render(
            F flow,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    );
}
