package dragonshoard.api.pipes.pluggable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public interface IPlugDynamicRenderer<P extends PipePluggable> {

    void render(
            P pluggable,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    );
}