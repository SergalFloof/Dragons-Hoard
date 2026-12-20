package dragonshoard.arboretum.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.arboretum.core.tiles.TileMill;
import dragonshoard.arboretum.core.utils.FactoryDiagnostics;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class RenderMill implements BlockEntityRenderer<TileMill> {

    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 32;
    private static final Set<String> LOGGED_RENDER_POSITIONS =
            ConcurrentHashMap.newKeySet();

    private final ResourceLocation[] textures;

    private final ModelPart pedestal;
    private final ModelPart column;
    private final ModelPart extension;
    private final ModelPart blade1;
    private final ModelPart blade2;

    public RenderMill(
            BlockEntityRendererProvider.Context context,
            String baseTexture) {

        ModelPart root = createModel().bakeRoot();

        pedestal = root.getChild("pedestal");
        column = root.getChild("column");
        extension = root.getChild("extension");
        blade1 = root.getChild("blade1");
        blade2 = root.getChild("blade2");

        textures = new ResourceLocation[12];

        textures[0] = textureLocation(baseTexture + "pedestal.png");
        textures[1] = textureLocation(baseTexture + "extension.png");
        textures[2] = textureLocation(baseTexture + "blade1.png");
        textures[3] = textureLocation(baseTexture + "blade2.png");

        for (int i = 0; i < 8; i++) {
            textures[4 + i] =
                    textureLocation(baseTexture + "column_" + i + ".png");
        }
    }

    /**
     * Retained for compatibility with callers that supplied an initial
     * charge value to the old renderer. The actual charge is read from TileMill.
     */
    public RenderMill(
            BlockEntityRendererProvider.Context context,
            String baseTexture,
            byte charges) {
        this(context, baseTexture);
    }

    private static ResourceLocation textureLocation(String path) {
        // RenderType.entityCutout loads a standalone texture resource, so its
        // ResourceLocation must retain the "textures/" prefix and ".png" suffix.
        return new ForestryResource(path);
    }

    private static LayerDefinition createModel() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();

        PartPose centered = PartPose.offset(8.0F, 8.0F, 8.0F);

        root.addOrReplaceChild(
                "pedestal",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -8.0F, -8.0F, 16.0F, 1.0F, 16.0F),
                centered);

        root.addOrReplaceChild(
                "column",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.0F, -7.0F, -2.0F, 4.0F, 15.0F, 4.0F),
                centered);

        root.addOrReplaceChild(
                "extension",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(1.0F, 8.0F, 7.0F, 14.0F, 2.0F, 2.0F),
                PartPose.ZERO);

        root.addOrReplaceChild(
                "blade1",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -5.0F, -3.0F, 8.0F, 12.0F, 1.0F),
                centered);

        root.addOrReplaceChild(
                "blade2",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -5.0F, 2.0F, 8.0F, 12.0F, 1.0F),
                centered);

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    @Override
    public void render(
            TileMill mill,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        String renderPosition = mill.getBlockPos().toString();
        if (LOGGED_RENDER_POSITIONS.add(renderPosition)) {
            FactoryDiagnostics.log(
                    "Renderer invoked: renderer=RenderMill, block="
                            + mill.getBlockState().getBlock()
                            + ", pos=" + renderPosition);
        }

        float progress = mill.progress;
        int charge = Math.max(0, Math.min(7, mill.charge));
        int renderLight = packedLight;

        if (mill.getLevel() != null
                && mill.getLevel().hasChunkAt(mill.getBlockPos())) {
            renderLight = LevelRenderer.getLightColor(
                    mill.getLevel(), mill.getBlockPos().above());
        }

        renderMill(
                progress,
                charge,
                poseStack,
                bufferSource,
                renderLight,
                packedOverlay);
    }

    private void renderMill(
            float progress,
            int charge,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        float step;

        if (progress > 0.5F) {
            step = 3.99F - (progress - 0.5F) * 2.0F * 3.99F;
        } else {
            step = progress * 2.0F * 3.99F;
        }

        float translationFactor = step / 16.0F;

        /*
         * The original renderer always used WEST for the mill's orientation.
         * Keep that behavior here.
         */
        setOrientation(Direction.WEST);

        poseStack.pushPose();

        renderPart(
                pedestal,
                textures[0],
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);

        renderPart(
                column,
                textures[4 + charge],
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);

        renderPart(
                extension,
                textures[1],
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);

        // Move the first blade along the mill's facing direction.
        poseStack.pushPose();
        poseStack.translate(-translationFactor, 0.0D, 0.0D);

        renderPart(
                blade1,
                textures[2],
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);

        poseStack.popPose();

        // The second blade moves in the opposite horizontal direction.
        poseStack.pushPose();
        poseStack.translate(translationFactor, 0.0D, 0.0D);

        renderPart(
                blade2,
                textures[3],
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay);

        poseStack.popPose();

        poseStack.popPose();
    }

    private void setOrientation(Direction orientation) {
        float x = 0.0F;
        float y = 0.0F;
        float z = 0.0F;

        switch (orientation) {
            case EAST:
                y = (float) Math.PI;
                z = (float) -Math.PI / 2.0F;
                break;

            case WEST:
                z = (float) Math.PI / 2.0F;
                break;

            case UP:
                break;

            case DOWN:
                z = (float) Math.PI;
                break;

            case SOUTH:
                x = (float) Math.PI / 2.0F;
                z = (float) Math.PI / 2.0F;
                break;

            case NORTH:
            default:
                x = (float) -Math.PI / 2.0F;
                z = (float) Math.PI / 2.0F;
                break;
        }

        setRotation(pedestal, x, z, y);
        setRotation(column, x, z, y);
        setRotation(blade1, x, z, y);
        setRotation(blade2, x, z, y);
    }

    private static void setRotation(
            ModelPart part,
            float x,
            float y,
            float z) {

        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }

    private static void renderPart(
            ModelPart model,
            ResourceLocation texture,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        VertexConsumer vertexConsumer =
                bufferSource.getBuffer(RenderType.entityCutout(texture));

        model.render(
                poseStack,
                vertexConsumer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                1.0F,
                1.0F,
                1.0F,
                1.0F);
    }
}
