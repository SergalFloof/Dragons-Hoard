
package dragonshoard.arboretum.core.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelEscritoire {

    private final ModelPart desk;
    private final ModelPart standRB;
    private final ModelPart standRF;
    private final ModelPart standLB;
    private final ModelPart standLF;
    private final ModelPart drawers;
    private final ModelPart standLowLF;
    private final ModelPart standLowRB;
    private final ModelPart standLowRF;
    private final ModelPart standLowLB;

    public ModelEscritoire() {
        ModelPart root = LayerDefinition.create(createBodyLayer(), 64, 32)
                .bakeRoot();

        desk = root.getChild("desk");
        standRB = root.getChild("standRB");
        standRF = root.getChild("standRF");
        standLB = root.getChild("standLB");
        standLF = root.getChild("standLF");
        drawers = root.getChild("drawers");
        standLowLF = root.getChild("standLowLF");
        standLowRB = root.getChild("standLowRB");
        standLowRF = root.getChild("standLowRF");
        standLowLB = root.getChild("standLowLB");
    }

    private static MeshDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "desk",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror()
                        .addBox(-8F, 3F, -7.8F, 16F, 2F, 15F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0872665F, 0F, 0F)
        );

        root.addOrReplaceChild(
                "standRB",
                CubeListBuilder.create()
                        .texOffs(38, 18)
                        .mirror()
                        .addBox(5F, 4F, 5F, 2F, 6F, 2F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standRF",
                CubeListBuilder.create()
                        .texOffs(38, 18)
                        .mirror()
                        .addBox(5F, 4F, -7F, 2F, 6F, 2F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLB",
                CubeListBuilder.create()
                        .texOffs(38, 18)
                        .mirror()
                        .addBox(-7F, 4F, 5F, 2F, 6F, 2F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLF",
                CubeListBuilder.create()
                        .texOffs(38, 18)
                        .mirror()
                        .addBox(-7F, 4F, -7F, 2F, 6F, 2F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "drawers",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .mirror()
                        .addBox(-7.5F, -2F, 4.5F, 15F, 5F, 3F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLowLF",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .mirror()
                        .addBox(-6.5F, 10F, -6.5F, 1F, 4F, 1F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLowRB",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .mirror()
                        .addBox(5.5F, 10F, 5.5F, 1F, 4F, 1F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLowRF",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .mirror()
                        .addBox(5.5F, 10F, -6.5F, 1F, 4F, 1F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "standLowLB",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .mirror()
                        .addBox(-6.5F, 10F, 5.5F, 1F, 4F, 1F),
                PartPose.ZERO
        );

        return mesh;
    }

    public void render(
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            int packedLight,
            int packedOverlay
    ) {
        desk.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standRB.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standRF.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLB.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLF.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        drawers.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLowLF.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLowRB.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLowRF.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        standLowLB.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}