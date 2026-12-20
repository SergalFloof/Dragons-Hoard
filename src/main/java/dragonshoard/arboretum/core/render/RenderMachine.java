package dragonshoard.arboretum.core.render;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.tiles.IRenderableTile;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.core.utils.FactoryDiagnostics;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RenderMachine implements BlockEntityRenderer<TileBase> {

    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 32;
    private static final Set<String> LOGGED_RENDER_POSITIONS =
            ConcurrentHashMap.newKeySet();

    private final ModelPart baseFront;
    private final ModelPart baseBack;
    private final ModelPart resourceTank;
    private final ModelPart productTank;

    private final ResourceLocation textureBase;
    private final ResourceLocation textureResourceTank;
    private final ResourceLocation textureProductTank;

    private final EnumMap<EnumTankLevel, ResourceLocation> texturesTankLevels =
            new EnumMap<>(EnumTankLevel.class);

    public RenderMachine(
            BlockEntityRendererProvider.Context context,
            String baseTexture) {

        ModelPart root = createModel().bakeRoot();

        baseFront = root.getChild("base_front");
        baseBack = root.getChild("base_back");
        resourceTank = root.getChild("resource_tank");
        productTank = root.getChild("product_tank");

        textureBase = textureLocation(baseTexture + "base.png");
        textureProductTank =
                textureLocation(baseTexture + "tank_product_empty.png");
        textureResourceTank =
                textureLocation(baseTexture + "tank_resource_empty.png");

        for (EnumTankLevel tankLevel : EnumTankLevel.values()) {
            if (tankLevel == EnumTankLevel.EMPTY) {
                continue;
            }

            String levelName = tankLevel.toString().toLowerCase(Locale.ENGLISH);
            texturesTankLevels.put(
                    tankLevel,
                    textureLocation(
                            "textures/block/machine_tank_" + levelName + ".png"));
        }
    }

    private static ResourceLocation textureLocation(String path) {
        // RenderType.entityCutout loads a standalone texture resource, so its
        // ResourceLocation must retain the "textures/" prefix and ".png" suffix.
        return new ForestryResource(path);
    }

    private static LayerDefinition createModel() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();

        PartPose origin = PartPose.offset(8.0F, 8.0F, 8.0F);

        root.addOrReplaceChild(
                "base_front",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -8.0F, -8.0F, 16.0F, 4.0F, 16.0F),
                origin);

        root.addOrReplaceChild(
                "base_back",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, 4.0F, -8.0F, 16.0F, 4.0F, 16.0F),
                origin);

        root.addOrReplaceChild(
                "resource_tank",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, -8.0F, -6.0F, 12.0F, 16.0F, 6.0F),
                origin);

        root.addOrReplaceChild(
                "product_tank",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, -8.0F, 0.0F, 12.0F, 16.0F, 6.0F),
                origin);

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    @Override
    public void render(
            TileBase tile,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        String renderPosition = tile.getBlockPos().toString();
        if (LOGGED_RENDER_POSITIONS.add(renderPosition)) {
            FactoryDiagnostics.log(
                    "Renderer invoked: renderer=RenderMachine, block="
                            + tile.getBlockState().getBlock()
                            + ", pos=" + renderPosition);
        }

        TankRenderInfo resourceInfo = TankRenderInfo.EMPTY;
        TankRenderInfo productInfo = TankRenderInfo.EMPTY;
        Direction facing = Direction.SOUTH;
        int renderLight = packedLight;

        if (tile instanceof IRenderableTile renderableTile) {
            Level level = tile.getLevel();

            if (level != null && level.hasChunkAt(tile.getBlockPos())) {
                renderLight = LevelRenderer.getLightColor(
                        level, tile.getBlockPos().above());
                BlockState state = tile.getBlockState();

                if (state.getBlock() instanceof BlockBase<?>) {
                    facing = state.getValue(BlockBase.FACING);
                    resourceInfo = renderableTile.getResourceTankInfo();
                    productInfo = renderableTile.getProductTankInfo();
                }
            }
        }

        poseStack.pushPose();

        applyOrientation(facing);

        renderPart(
                baseFront,
                textureBase,
                bufferSource,
                poseStack,
                renderLight,
                packedOverlay,
                Color.WHITE);

        renderPart(
                baseBack,
                textureBase,
                bufferSource,
                poseStack,
                renderLight,
                packedOverlay,
                Color.WHITE);

        renderTank(
                resourceTank,
                textureResourceTank,
                resourceInfo,
                bufferSource,
                poseStack,
                renderLight,
                packedOverlay);

        renderTank(
                productTank,
                textureProductTank,
                productInfo,
                bufferSource,
                poseStack,
                renderLight,
                packedOverlay);

        poseStack.popPose();
    }

    private void applyOrientation(Direction orientation) {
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

        setRotation(baseFront, x, y, z);
        setRotation(baseBack, x, y, z);
        setRotation(resourceTank, x, y, z);
        setRotation(productTank, x, y, z);
    }

    private static void setRotation(ModelPart part, float x, float y, float z) {
        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }

    private void renderTank(
            ModelPart tankModel,
            ResourceLocation emptyTexture,
            TankRenderInfo renderInfo,
            MultiBufferSource bufferSource,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay) {

        renderPart(
                tankModel,
                emptyTexture,
                bufferSource,
                poseStack,
                packedLight,
                packedOverlay,
                Color.WHITE);

        ResourceLocation levelTexture =
                texturesTankLevels.get(renderInfo.getLevel());

        if (levelTexture == null) {
            return;
        }

        // TODO: Render the actual fluid inside the tank.
        Fluids fluidDefinition =
                Fluids.getFluidDefinition(renderInfo.getFluidStack());

        Color tankColor = fluidDefinition == null
                ? Color.BLUE
                : fluidDefinition.getParticleColor();

        renderPart(
                tankModel,
                levelTexture,
                bufferSource,
                poseStack,
                packedLight,
                packedOverlay,
                tankColor);
    }

    private static void renderPart(
            ModelPart model,
            ResourceLocation texture,
            MultiBufferSource bufferSource,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay,
            Color color) {

        VertexConsumer vertexConsumer =
                // These machine parts are assembled from rotated box sections. Disable
        // back-face culling so a reversed face cannot expose the world behind it.
        bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));

        model.render(
                poseStack,
                vertexConsumer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                color.getRed() / 255.0F,
                color.getGreen() / 255.0F,
                color.getBlue() / 255.0F,
                color.getAlpha() / 255.0F);
    }
}
