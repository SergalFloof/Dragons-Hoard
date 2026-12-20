package dragonshoard.arboretum.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class RenderNaturalistChest
        implements BlockEntityRenderer<TileNaturalistChest> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(
                    new ResourceLocation(Constants.MOD_ID, "naturalist_chest"),
                    "main");

    private final ModelPart lid;
    private final ModelPart lock;
    private final ModelPart bottom;

    private final ResourceLocation texture;

    public RenderNaturalistChest(
            BlockEntityRendererProvider.Context context,
            String textureName) {

        ModelPart chestModel = context.bakeLayer(LAYER_LOCATION);

        lid = chestModel.getChild("lid");
        lock = chestModel.getChild("lock");
        bottom = chestModel.getChild("bottom");

        texture = new ForestryResource(
                Constants.TEXTURE_PATH_BLOCKS + "/" + textureName + ".png");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Original Forestry chest geometry and pivots, with the 64x64 texture.
        root.addOrReplaceChild(
                "lid",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(0.0F, -5.0F, -14.0F, 14.0F, 5.0F, 14.0F),
                PartPose.offset(1.0F, 7.0F, 15.0F));

        root.addOrReplaceChild(
                "lock",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -2.0F, -15.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offset(8.0F, 7.0F, 15.0F));

        root.addOrReplaceChild(
                "bottom",
                CubeListBuilder.create()
                        .texOffs(0, 19)
                        .addBox(0.0F, 0.0F, 0.0F, 14.0F, 10.0F, 14.0F),
                PartPose.offset(1.0F, 6.0F, 1.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(
            TileNaturalistChest chest,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        Direction facing = Direction.SOUTH;

        if (chest.getLevel() != null
                && chest.getLevel().hasChunkAt(chest.getBlockPos())) {

            BlockState state = chest.getBlockState();

            if (state.hasProperty(dragonshoard.arboretum.core.blocks.BlockBase.FACING)) {
                facing = state.getValue(
                		dragonshoard.arboretum.core.blocks.BlockBase.FACING);
            }
        }

        renderChest(
                facing,
                chest.prevLidAngle,
                chest.lidAngle,
                partialTick,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);
    }

    private void renderChest(
            Direction orientation,
            float previousLidAngle,
            float lidAngle,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        float angle = previousLidAngle
                + (lidAngle - previousLidAngle) * partialTick;

        angle = 1.0F - angle;
        angle = 1.0F - angle * angle * angle;

        lid.xRot = -(angle * (float) Math.PI / 2.0F);
        lock.xRot = lid.xRot;

        poseStack.pushPose();

        // The original Forestry chest model uses inverted Y/Z model axes.
        poseStack.translate(0.0D, 1.0D, 1.0D);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.5D, 0.5D, 0.5D);

        float rotation;
        switch (orientation) {
            case EAST:
                rotation = -90.0F;
                break;

            case NORTH:
                rotation = 180.0F;
                break;

            case WEST:
                rotation = 90.0F;
                break;

            case SOUTH:
            default:
                rotation = 0.0F;
                break;
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        VertexConsumer vertexConsumer =
                bufferSource.getBuffer(RenderType.entityCutout(texture));

        bottom.render(
                poseStack,
                vertexConsumer,
                packedLight,
                packedOverlay);

        lid.render(
                poseStack,
                vertexConsumer,
                packedLight,
                packedOverlay);

        lock.render(
                poseStack,
                vertexConsumer,
                packedLight,
                packedOverlay);

        poseStack.popPose();
    }
}
