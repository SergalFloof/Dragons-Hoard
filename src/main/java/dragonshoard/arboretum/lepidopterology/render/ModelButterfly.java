
package dragonshoard.arboretum.lepidopterology.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;

public class ModelButterfly extends EntityModel<EntityButterfly> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(
                    new ResourceLocation(Constants.MOD_ID, "butterfly"),
                    "main"
            );

    private final ModelPart wingRight;
    private final ModelPart eyeRight;
    private final ModelPart eyeLeft;
    private final ModelPart wingLeft;
    private final ModelPart body;

    private float scale = 1.0F;

    public ModelButterfly(ModelPart root) {
        this.wingRight = root.getChild("wing_right");
        this.eyeRight = root.getChild("eye_right");
        this.eyeLeft = root.getChild("eye_left");
        this.wingLeft = root.getChild("wing_left");
        this.body = root.getChild("body");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        CubeDeformation deformation = CubeDeformation.NONE;

        root.addOrReplaceChild(
                "wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror()
                        .addBox(-7.0F, 0.0F, -6.0F,
                                7.0F, 1.0F, 13.0F, deformation),
                PartPose.offset(-0.5F, 0.5F, 0.0F)
        );

        root.addOrReplaceChild(
                "eye_right",
                CubeListBuilder.create()
                        .texOffs(40, 9)
                        .mirror()
                        .addBox(0.0F, 0.0F, 0.0F,
                                1.0F, 1.0F, 1.0F, deformation),
                PartPose.offset(-1.1F, -0.5F, -4.5F)
        );

        root.addOrReplaceChild(
                "eye_left",
                CubeListBuilder.create()
                        .texOffs(40, 7)
                        .mirror()
                        .addBox(0.0F, 0.0F, 0.0F,
                                1.0F, 1.0F, 1.0F, deformation),
                PartPose.offset(0.1F, -0.5F, -4.5F)
        );

        root.addOrReplaceChild(
                "wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .mirror()
                        .addBox(0.0F, 0.0F, -6.0F,
                                7.0F, 1.0F, 13.0F, deformation),
                PartPose.offset(0.5F, 0.5F, 0.0F)
        );

        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(40, 0)
                        .mirror()
                        .addBox(0.0F, 0.0F, -4.0F,
                                1.0F, 1.0F, 6.0F, deformation),
                PartPose.offsetAndRotation(
                        0.0F, 0.0F, 0.0F,
                        0.0F, 0.0F, 0.7853982F
                )
        );

        return LayerDefinition.create(mesh, 64, 32);
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    @Override
    public void setupAnim(
    		EntityButterfly entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        wingRight.zRot =
                Mth.cos(ageInTicks * 1.3F) * Mth.PI * 0.25F;

        wingLeft.zRot = -wingRight.zRot;
    }

    @Override
    public void renderToBuffer(
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            int packedLight,
            int packedOverlay,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        poseStack.pushPose();

        poseStack.scale(this.scale, this.scale, this.scale);
        poseStack.translate(
                0.0F,
                20.0F / this.scale,
                0.0F
        );

        wingRight.render(
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha
        );
        eyeRight.render(
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha
        );
        eyeLeft.render(
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha
        );
        wingLeft.render(
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha
        );
        body.render(
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha
        );

        poseStack.popPose();
    }
}
