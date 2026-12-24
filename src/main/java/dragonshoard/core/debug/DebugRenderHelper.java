
package dragonshoard.core.debug;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.core.client.render.DetachedRenderer.IDetachedRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum DebugRenderHelper implements IDetachedRenderer {

    INSTANCE;

    private static final MutableQuad[] SMALL_CUBOID;

    static {
        SMALL_CUBOID = new MutableQuad[6];

        Vector3f center = new Vector3f(0.5F, 0.5F, 0.5F);
        Vector3f radius = new Vector3f(0.25F, 0.25F, 0.25F);

        for (Direction face : Direction.values()) {
            MutableQuad quad = createFace(face, center, radius);
            quad.lightf(1.0F, 1.0F);
            SMALL_CUBOID[face.ordinal()] = quad;
        }
    }

    @Override
    public void render(
            Player player,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        IAdvDebugTarget target = BCAdvDebugging.INSTANCE.targetClient;

        if (target == null || !target.doesExistInWorld()) {
            return;
        }

        IDetachedRenderer renderer = target.getDebugRenderer();

        if (renderer != null && renderer != this) {
            renderer.render(player, partialTicks, poseStack, bufferSource);
        }
    }

    public static void renderAABB(
            PoseStack poseStack,
            VertexConsumer consumer,
            AABB aabb,
            int colour
    ) {
        poseStack.pushPose();

        try {
            poseStack.translate(
                    (aabb.minX + aabb.maxX) / 2.0D,
                    (aabb.minY + aabb.maxY) / 2.0D,
                    (aabb.minZ + aabb.maxZ) / 2.0D
            );

            Vector3f center = new Vector3f(0.0F, 0.0F, 0.0F);
            Vector3f radius = new Vector3f(
                    (float) (aabb.maxX - aabb.minX) / 2.0F,
                    (float) (aabb.maxY - aabb.minY) / 2.0F,
                    (float) (aabb.maxZ - aabb.minZ) / 2.0F
            );

            for (Direction face : Direction.values()) {
                MutableQuad quad = createFace(face, center, radius);
                quad.lightf(1.0F, 1.0F);
                quad.colouri(colour);
                quad.render(consumer);
            
            }
        } finally {
            poseStack.popPose();
        }
    }

    public static void renderSmallCuboid(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockPos pos,
            int colour
    ) {
        poseStack.pushPose();

        try {
            poseStack.translate(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ()
            );

            for (MutableQuad quad : SMALL_CUBOID) {
                quad.colouri(colour);
                quad.render(consumer);
            }
        } finally {
            poseStack.popPose();
        }
    }
    
    private static MutableQuad createFace(
            Direction face,
            Vector3f center,
            Vector3f radius) {

        float x1 = center.x - radius.x;
        float x2 = center.x + radius.x;
        float y1 = center.y - radius.y;
        float y2 = center.y + radius.y;
        float z1 = center.z - radius.z;
        float z2 = center.z + radius.z;

        MutableQuad quad = new MutableQuad(-1, face, false);

        switch (face) {
            case DOWN:
                quad.vertex_0.positionf(x1, y1, z1);
                quad.vertex_1.positionf(x1, y1, z2);
                quad.vertex_2.positionf(x2, y1, z2);
                quad.vertex_3.positionf(x2, y1, z1);
                break;

            case UP:
                quad.vertex_0.positionf(x1, y2, z1);
                quad.vertex_1.positionf(x1, y2, z2);
                quad.vertex_2.positionf(x2, y2, z2);
                quad.vertex_3.positionf(x2, y2, z1);
                break;

            case NORTH:
                quad.vertex_0.positionf(x1, y1, z1);
                quad.vertex_1.positionf(x1, y2, z1);
                quad.vertex_2.positionf(x2, y2, z1);
                quad.vertex_3.positionf(x2, y1, z1);
                break;

            case SOUTH:
                quad.vertex_0.positionf(x1, y1, z2);
                quad.vertex_1.positionf(x2, y1, z2);
                quad.vertex_2.positionf(x2, y2, z2);
                quad.vertex_3.positionf(x1, y2, z2);
                break;

            case WEST:
                quad.vertex_0.positionf(x1, y1, z1);
                quad.vertex_1.positionf(x1, y1, z2);
                quad.vertex_2.positionf(x1, y2, z2);
                quad.vertex_3.positionf(x1, y2, z1);
                break;

            case EAST:
                quad.vertex_0.positionf(x2, y1, z1);
                quad.vertex_1.positionf(x2, y2, z1);
                quad.vertex_2.positionf(x2, y2, z2);
                quad.vertex_3.positionf(x2, y1, z2);
                break;
        }

        quad.normalf(
                face.getStepX(),
                face.getStepY(),
                face.getStepZ());

        quad.vertex_0.texf(0, 0);
        quad.vertex_1.texf(0, 1);
        quad.vertex_2.texf(1, 1);
        quad.vertex_3.texf(1, 0);

        return quad;
    }
}
