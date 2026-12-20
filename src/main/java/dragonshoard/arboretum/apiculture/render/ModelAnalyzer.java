
package dragonshoard.arboretum.apiculture.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dragonshoard.arboretum.core.render.ForestryResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelAnalyzer {

    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 32;

    private final ModelPart pedestal;
    private final ModelPart cover;
    private final ModelPart tower1;
    private final ModelPart tower2;

    private final ResourceLocation[] textures;

    public ModelAnalyzer(String gfxBase) {
        textures = new ResourceLocation[]{
                new ForestryResource(gfxBase + "pedestal.png"),
                new ForestryResource(gfxBase + "tower1.png"),
                new ForestryResource(gfxBase + "tower2.png")
        };

        ModelPart root = createLayerDefinition().bakeRoot();

        pedestal = root.getChild("pedestal");
        cover = root.getChild("cover");
        tower1 = root.getChild("tower1");
        tower2 = root.getChild("tower2");
    }

    private static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();

        root.addOrReplaceChild(
                "pedestal",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -8.0F, -8.0F, 16.0F, 1.0F, 16.0F),
                PartPose.offset(8.0F, 8.0F, 8.0F)
        );

        root.addOrReplaceChild(
                "cover",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -8.0F, -8.0F, 16.0F, 1.0F, 16.0F),
                PartPose.offset(8.0F, 8.0F, 8.0F)
        );

        root.addOrReplaceChild(
                "tower1",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -7.0F, -7.0F, 2.0F, 14.0F, 14.0F),
                PartPose.offset(8.0F, 8.0F, 8.0F)
        );

        root.addOrReplaceChild(
                "tower2",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(6.0F, -7.0F, -7.0F, 2.0F, 14.0F, 14.0F),
                PartPose.offset(8.0F, 8.0F, 8.0F)
        );

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    public void render(
            Direction orientation,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();

        // Rotate around the center of the block. The model parts are centered
        // at (0.5, 0.5, 0.5), so rotating around the block origin shifts the
        // entire analyzer outside its own block space.
        poseStack.translate(0.5D, 0.5D, 0.5D);

        switch (orientation) {
            case EAST:
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                break;

            case WEST:
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                break;

            case NORTH:
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                break;

            case SOUTH:
            default:
                break;
        }

        poseStack.translate(-0.5D, -0.5D, -0.5D);

        // ModelPart cube coordinates are already converted from pixels to block units.

        VertexConsumer pedestalConsumer =
                bufferSource.getBuffer(RenderType.entityCutout(textures[0]));

        pedestal.render(
                poseStack,
                pedestalConsumer,
                packedLight,
                packedOverlay
        );

        cover.zRot = (float) Math.PI;
        cover.render(
                poseStack,
                pedestalConsumer,
                packedLight,
                packedOverlay
        );
        cover.zRot = 0.0F;

        VertexConsumer tower1Consumer =
                bufferSource.getBuffer(RenderType.entityCutout(textures[1]));

        tower1.render(
                poseStack,
                tower1Consumer,
                packedLight,
                packedOverlay
        );

        VertexConsumer tower2Consumer =
                bufferSource.getBuffer(RenderType.entityCutout(textures[2]));

        tower2.render(
                poseStack,
                tower2Consumer,
                packedLight,
                packedOverlay
        );

        poseStack.popPose();
    }
}
