
package dragonshoard.api.pipes.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface IPipeBehaviourRenderer<B extends PipeBehaviour> {

    void render(
            B behaviour,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    );
}
