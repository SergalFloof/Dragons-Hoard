package dragonshoard.misc.pipes.client.render;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.api.pipes.core.IPipeBehaviourRenderer;
import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.misc.pipes.client.model.PipeStripesModel;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStripes;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public enum PipeBehaviourRendererStripes
        implements IPipeBehaviourRenderer<PipeBehaviourStripes> {

    INSTANCE;

    @Override
    public void render(
            PipeBehaviourStripes stripes,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer vertexConsumer
    ) {
        Direction direction = stripes.getDirection();

        if (direction == null) {
            return;
        }

        Level level = stripes.pipe.getHolder().getPipeWorld();

        if (level == null) {
            return;
        }

        int packedLight = LevelRenderer.getLightColor(
                level,
                stripes.pipe.getHolder().getPipePos()
        );

        List<BakedQuad> quads =
                PipeStripesModel.getQuads(direction);

        poseStack.pushPose();

        try {
            poseStack.translate(x, y, z);

            for (BakedQuad bakedQuad : quads) {
                MutableQuad quad = new MutableQuad()
                        .fromBakedBlock(bakedQuad);

                quad.multShade();
                quad.lighti(packedLight);
                quad.render(vertexConsumer);
            }
        } finally {
            poseStack.popPose();
        }
    }
}