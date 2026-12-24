
package dragonshoard.misc.pump.render;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.misc.pump.tile.TilePump;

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
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class RenderPump implements BlockEntityRenderer<TilePump> {

    private static final int COLOUR_STATUS_ON = 0xFF77DD77;
    private static final int COLOUR_STATUS_OFF = 0xFF1F101B;

    private static final ResourceLocation LED_TEXTURE =
            new ResourceLocation(
                    "minecraft",
                    "textures/block/white_concrete.png"
            );

    private final ModelPart[] powerLeds = new ModelPart[4];
    private final ModelPart[] statusLeds = new ModelPart[4];

    public RenderPump(BlockEntityRendererProvider.Context context) {
        for (int i = 0; i < 4; i++) {
            Direction direction = Direction.from2DDataValue(i);

            float x = 8.0F;
            float z = 8.0F;

            float dx = 0.0F;
            float dz = 0.0F;

            switch (direction) {
                case NORTH -> {
                    z = 0.4F;
                    dz = 1.0F;
                }
                case SOUTH -> {
                    z = 15.6F;
                    dz = -1.0F;
                }
                case WEST -> {
                    x = 0.4F;
                    dx = 1.0F;
                }
                case EAST -> {
                    x = 15.6F;
                    dx = -1.0F;
                }
                default -> {
                }
            }

            powerLeds[i] = createLed(
                    x + dx * 1.5F,
                    13.5F,
                    z + dz * 1.5F
            );

            statusLeds[i] = createLed(
                    x + dx * 3.5F,
                    13.5F,
                    z + dz * 3.5F
            );
        }
    }

    private static ModelPart createLed(
            float x,
            float y,
            float z
    ) {
        MeshDefinition mesh = new MeshDefinition();

        mesh.getRoot().addOrReplaceChild(
                "led",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(
                                x - 0.5F,
                                y - 0.5F,
                                z - 0.5F,
                                1.0F,
                                1.0F,
                                1.0F
                        ),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 16, 16)
                .bakeRoot()
                .getChild("led");
    }

    @Override
    public void render(
            TilePump tile,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        float percent = Math.max(
                0.0F,
                Math.min(1.0F, tile.getPercentFilledForRender())
        );

        int powerColour = getPowerColour(percent);

        boolean complete = tile.isComplete();

        int statusColour = complete
                ? COLOUR_STATUS_OFF
                : COLOUR_STATUS_ON;

        var consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(LED_TEXTURE)
        );

        for (int i = 0; i < 4; i++) {
            Direction direction = Direction.from2DDataValue(i);

            int directionalLight = packedLight;

            if (tile.getLevel() != null) {
                directionalLight = LevelRenderer.getLightColor(
                        tile.getLevel(),
                        tile.getBlockPos().relative(direction)
                );
            }

            powerLeds[i].render(
                    poseStack,
                    consumer,
                    directionalLight,
                    packedOverlay,
                    red(powerColour),
                    green(powerColour),
                    blue(powerColour),
                    1.0F
            );

            int statusLight = complete
                    ? directionalLight
                    : Math.max(directionalLight, 0xF000F0);

            statusLeds[i].render(
                    poseStack,
                    consumer,
                    statusLight,
                    packedOverlay,
                    red(statusColour),
                    green(statusColour),
                    blue(statusColour),
                    1.0F
            );
        }
    }

    private static int getPowerColour(float percent) {
        int index = Math.round(percent * 15.0F);

        int c = (index * 0x40) / 16;
        int r = (index * 0xE0) / 16 + 0x1F;

        return (r << 16) | (c << 8) | c;
    }

    private static float red(int colour) {
        return ((colour >> 16) & 0xFF) / 255.0F;
    }

    private static float green(int colour) {
        return ((colour >> 8) & 0xFF) / 255.0F;
    }

    private static float blue(int colour) {
        return (colour & 0xFF) / 255.0F;
    }
}
