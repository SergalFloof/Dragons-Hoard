
package dragonshoard.binnie.extratrees.machines.nursery;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.forestry.core.config.Constants;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelNursery {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(
                    new ResourceLocation(
                            Constants.EXTRA_TREES_MOD_ID,
                            "nursery"
                    ),
                    "main"
            );

    private final ModelPart root;

    public ModelNursery(final ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        final MeshDefinition mesh = new MeshDefinition();
        final PartDefinition root = mesh.getRoot();
        final CubeDeformation deformation = CubeDeformation.NONE;

        // Main nursery body.
        root.addOrReplaceChild(
                "shape1",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .mirror()
                        .addBox(
                                -5.0F, -5.0F, -5.0F,
                                10, 10, 10,
                                deformation
                        ),
                PartPose.offset(0.0F, 16.0F, 0.0F)
        );

        // Four vertical corner supports.
        root.addOrReplaceChild(
                "shape2",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offset(-5.0F, 16.0F, -5.0F)
        );

        root.addOrReplaceChild(
                "shape3",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offset(-5.0F, 16.0F, 5.0F)
        );

        root.addOrReplaceChild(
                "shape4",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offset(5.0F, 16.0F, -5.0F)
        );

        root.addOrReplaceChild(
                "shape5",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offset(5.0F, 16.0F, 5.0F)
        );

        // Horizontal supports along the X axis.
        root.addOrReplaceChild(
                "shape6",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        5.0F, 21.0F, 0.0F,
                        1.570796F, 0.0F, 0.0F
                )
        );

        root.addOrReplaceChild(
                "shape7",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        5.0F, 11.0F, 0.0F,
                        1.570796F, 0.0F, 0.0F
                )
        );

        root.addOrReplaceChild(
                "shape8",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        -5.0F, 21.0F, 0.0F,
                        1.570796F, 0.0F, 0.0F
                )
        );

        root.addOrReplaceChild(
                "shape9",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        -5.0F, 11.0F, 0.0F,
                        1.570796F, 0.0F, 0.0F
                )
        );

        // Horizontal supports along the Z axis.
        root.addOrReplaceChild(
                "shape10",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        0.0F, 11.0F, 5.0F,
                        0.0F, 0.0F, 1.570796F
                )
        );

        root.addOrReplaceChild(
                "shape11",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        0.0F, 21.0F, -5.0F,
                        0.0F, 0.0F, 1.570796F
                )
        );

        root.addOrReplaceChild(
                "shape12",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        0.0F, 21.0F, 5.0F,
                        0.0F, 0.0F, 1.570796F
                )
        );

        root.addOrReplaceChild(
                "shape13",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .mirror()
                        .addBox(
                                -1.0F, -8.0F, -1.0F,
                                2, 16, 2,
                                deformation
                        ),
                PartPose.offsetAndRotation(
                        0.0F, 11.0F, -5.0F,
                        0.0F, 0.0F, 1.570796F
                )
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    public void renderToBuffer(
            final PoseStack poseStack,
            final VertexConsumer vertexConsumer,
            final int packedLight,
            final int packedOverlay,
            final float red,
            final float green,
            final float blue,
            final float alpha
    ) {
        this.root.render(
                poseStack,
                vertexConsumer,
                packedLight,
                packedOverlay,
                red,
                green,
                blue,
                alpha
        );
    }
}
