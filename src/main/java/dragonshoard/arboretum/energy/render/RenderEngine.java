
package dragonshoard.arboretum.energy.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.tiles.TemperatureState;
import dragonshoard.arboretum.core.tiles.TileEngine;

public class RenderEngine<T extends TileEngine> implements BlockEntityRenderer<T> {
    private final ModelPart boiler;
    private final ModelPart trunk;
    private final ModelPart piston;
    private final ModelPart extension;

    private final ResourceLocation[] textures;

    private enum Textures {
        BASE,
        PISTON,
        EXTENSION,
        TRUNK_HIGHEST,
        TRUNK_HIGHER,
        TRUNK_HIGH,
        TRUNK_MEDIUM,
        TRUNK_LOW
    }

    public RenderEngine(BlockEntityRendererProvider.Context context, String baseTexture) {
        ModelPart root = createLayer().bakeRoot();

        this.boiler = root.getChild("boiler");
        this.trunk = root.getChild("trunk");
        this.piston = root.getChild("piston");
        this.extension = root.getChild("extension");

        textures = new ResourceLocation[] {
            new ForestryResource(baseTexture + "base.png"),
            new ForestryResource(baseTexture + "piston.png"),
            new ForestryResource(baseTexture + "extension.png"),
            new ForestryResource("textures/block/engine_trunk_highest.png"),
            new ForestryResource("textures/block/engine_trunk_higher.png"),
            new ForestryResource("textures/block/engine_trunk_high.png"),
            new ForestryResource("textures/block/engine_trunk_medium.png"),
            new ForestryResource("textures/block/engine_trunk_low.png")
        };
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "boiler",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8F, -8F, -8F, 16F, 6F, 16F),
                PartPose.offset(8F, 8F, 8F)
        );

        root.addOrReplaceChild(
                "trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4F, -4F, -4F, 8F, 12F, 8F),
                PartPose.offset(8F, 8F, 8F)
        );

        root.addOrReplaceChild(
                "piston",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6F, -2F, -6F, 12F, 4F, 12F),
                PartPose.offset(8F, 8F, 8F)
        );

        root.addOrReplaceChild(
                "extension",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-5F, -3F, -5F, 10F, 2F, 10F),
                PartPose.offset(8F, 8F, 8F)
        );

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(
            T engine,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {

        if (engine != null && engine.getLevel() != null) {
            BlockState blockState = engine.getBlockState();

            if (blockState.getBlock() instanceof BlockBase) {
                Direction facing = blockState.getValue(BlockBase.FACING);

                renderEngine(
                        engine.getTemperatureState(),
                        engine.progress,
                        engine.stagePiston,
                        engine.pistonSpeedServer,
                        partialTick,
                        facing,
                        poseStack,
                        bufferSource,
                        packedLight
                );
                return;
            }
        }

        renderEngine(
                TemperatureState.COOL,
                0.25F,
                0,
                0F,
                0F,
                Direction.UP,
                poseStack,
                bufferSource,
                packedLight
        );
    }

    private void renderEngine(
            TemperatureState state,
            float progress,
            int stagePiston,
            float serverSpeed,
            float partialTick,
            Direction orientation,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight) {

        if (stagePiston != 0) {
            progress += serverSpeed * partialTick;
        }

        float step = progress > 0.5F
                ? 6F - (progress - 0.5F) * 12F
                : progress * 12F;

        float pistonOffset = step / 16F;

        float angleX = 0F;
        float angleZ = 0F;

        switch (orientation) {
            case EAST:
                angleZ = -(float) Math.PI / 2F;
                break;
            case WEST:
                angleZ = (float) Math.PI / 2F;
                break;
            case DOWN:
                angleZ = (float) Math.PI;
                break;
            case SOUTH:
                angleX = (float) Math.PI / 2F;
                break;
            case NORTH:
                angleX = -(float) Math.PI / 2F;
                break;
            case UP:
            default:
                break;
        }

        setRotation(boiler, angleX, angleZ);
        setRotation(trunk, angleX, angleZ);
        setRotation(piston, angleX, angleZ);
        setRotation(extension, angleX, angleZ);

        poseStack.pushPose();

        renderPart(
                boiler,
                textures[Textures.BASE.ordinal()],
                poseStack,
                bufferSource,
                packedLight
        );

        poseStack.pushPose();
        poseStack.translate(
                orientation.getStepX() * pistonOffset,
                orientation.getStepY() * pistonOffset,
                orientation.getStepZ() * pistonOffset
        );

        renderPart(
                piston,
                textures[Textures.PISTON.ordinal()],
                poseStack,
                bufferSource,
                packedLight
        );
        poseStack.popPose();

        ResourceLocation trunkTexture = switch (state) {
        case OVERHEATING -> textures[Textures.TRUNK_HIGHEST.ordinal()];
        case RUNNING_HOT -> textures[Textures.TRUNK_HIGHER.ordinal()];
        case OPERATING_TEMPERATURE -> textures[Textures.TRUNK_HIGH.ordinal()];
        case WARMED_UP -> textures[Textures.TRUNK_MEDIUM.ordinal()];
        case COOL -> textures[Textures.TRUNK_LOW.ordinal()];
        default -> textures[Textures.TRUNK_LOW.ordinal()];
    };

        renderPart(trunk, trunkTexture, poseStack, bufferSource, packedLight);

        float chamberOffset = 2F / 16F;

        if (step > 0) {
            for (int i = 0; i <= step + 2; i += 2) {
                renderPart(
                        extension,
                        textures[Textures.EXTENSION.ordinal()],
                        poseStack,
                        bufferSource,
                        packedLight
                );

                poseStack.translate(
                        orientation.getStepX() * chamberOffset,
                        orientation.getStepY() * chamberOffset,
                        orientation.getStepZ() * chamberOffset
                );
            }
        }

        poseStack.popPose();
    }

    private static void setRotation(ModelPart part, float angleX, float angleZ) {
        part.xRot = angleX;
        part.yRot = 0F;
        part.zRot = angleZ;
    }

    private static void renderPart(
            ModelPart part,
            ResourceLocation texture,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight) {

        part.render(
                poseStack,
                bufferSource.getBuffer(RenderType.entityCutout(texture)),
                packedLight,
                OverlayTexture.NO_OVERLAY
        );
    }
}
