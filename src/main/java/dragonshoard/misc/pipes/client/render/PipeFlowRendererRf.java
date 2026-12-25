
package dragonshoard.misc.pipes.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.api.pipes.core.IPipeFlowRenderer;
import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.core.util.VecUtil;
import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux;
import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux.Section;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

public enum PipeFlowRendererRf
        implements IPipeFlowRenderer<PipeFlowRedstoneFlux> {

    INSTANCE;

    private static final float MAX_RADIUS = 0.248F;

    private static final ResourceLocation POWER_TEXTURE =
            new ResourceLocation(
                    "buildcrafttransport",
                    "blocks/power_flow_overload"
            );

    @Override
    public void render(
            PipeFlowRedstoneFlux flow,
            double x,
            double y,
            double z,
            float partialTicks,
            PoseStack poseStack,
            VertexConsumer buffer
    ) {
        double centrePower = 0;
        double[] power = new double[6];

        for (Direction side : Direction.values()) {
            Section section = flow.getSection(side);
            int index = side.ordinal();

            power[index] = section.displayPower
                    / (double) PipeFlowRedstoneFlux.DISPLAY_POWER_SCALE;

            centrePower = Math.max(centrePower, power[index]);
        }

        if (centrePower <= 0) {
            return;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(POWER_TEXTURE);

        for (Direction side : Direction.values()) {
            if (!flow.pipe.isConnected(side)) {
                continue;
            }

            Section section = flow.getSection(side);

            double offset = interpolateOffset(
                    section.clientDisplayFlowLast,
                    section.clientDisplayFlow,
                    partialTicks
            );

            renderSidePower(
                    side,
                    power[side.ordinal()],
                    centrePower,
                    offset,
                    x,
                    y,
                    z,
                    sprite,
                    buffer,
                    poseStack
            );
        }

        Vec3 previous = flow.clientDisplayFlowCentreLast;
        Vec3 current = flow.clientDisplayFlowCentre;

        renderCentrePower(
                centrePower,
                interpolateOffset(previous.x, current.x, partialTicks),
                interpolateOffset(previous.y, current.y, partialTicks),
                interpolateOffset(previous.z, current.z, partialTicks),
                x,
                y,
                z,
                sprite,
                buffer,
                poseStack
        );
    }

    private static double interpolateOffset(
            double previous,
            double current,
            float partialTicks
    ) {
        if (previous + 8 < current) {
            previous += 16;
        } else if (current + 8 < previous) {
            current += 16;
        }

        double result = previous + (current - previous) * partialTicks;

        if (result >= 16) {
            result -= 16;
        }

        return result;
    }

    private static void renderSidePower(
            Direction side,
            double power,
            double centrePower,
            double offset,
            double x,
            double y,
            double z,
            TextureAtlasSprite sprite,
            VertexConsumer buffer,
            PoseStack poseStack
    ) {
        if (power <= 0) {
            return;
        }

        double radius = Math.min(MAX_RADIUS, MAX_RADIUS * power);
        double centreRadius = 0.252 - (MAX_RADIUS * centrePower);

        Vec3 centre = VecUtil.offset(
                VecUtil.VEC_HALF,
                side,
                0.375 - centreRadius / 2
        );

        Vec3 radiusVec = new Vec3(radius, radius, radius);

        radiusVec = VecUtil.replaceValue(
                radiusVec,
                side.getAxis(),
                0.125 + centreRadius / 2
        );

        Vec3 movement = Vec3.atLowerCornerOf(side.getNormal())
                .scale(offset * side.getAxisDirection().getStep() / 32.0);

        centre = centre.add(movement);

        renderBox(
                centre.x - radiusVec.x,
                centre.y - radiusVec.y,
                centre.z - radiusVec.z,
                centre.x + radiusVec.x,
                centre.y + radiusVec.y,
                centre.z + radiusVec.z,
                x, y, z,
                sprite,
                buffer,
                poseStack,
                side.getOpposite()
        );
    }

    private static void renderCentrePower(
            double power,
            double offsetX,
            double offsetY,
            double offsetZ,
            double x,
            double y,
            double z,
            TextureAtlasSprite sprite,
            VertexConsumer buffer,
            PoseStack poseStack
    ) {
        double radius = Math.min(MAX_RADIUS, MAX_RADIUS * power);

        double minX = 0.5 - radius + offsetX / 32.0;
        double minY = 0.5 - radius + offsetY / 32.0;
        double minZ = 0.5 - radius + offsetZ / 32.0;

        double maxX = 0.5 + radius + offsetX / 32.0;
        double maxY = 0.5 + radius + offsetY / 32.0;
        double maxZ = 0.5 + radius + offsetZ / 32.0;

        renderBox(
                minX, minY, minZ,
                maxX, maxY, maxZ,
                x, y, z,
                sprite,
                buffer,
                poseStack,
                null
        );
    }

    private static void renderBox(
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ,
            double x,
            double y,
            double z,
            TextureAtlasSprite sprite,
            VertexConsumer buffer,
            PoseStack poseStack,
            Direction excludedFace
    ) {
        for (Direction face : Direction.values()) {
            if (face == excludedFace) {
                continue;
            }

            MutableQuad quad = new MutableQuad(-1, face);

            switch (face) {
                case DOWN:
                    setVertices(quad,
                            minX, minY, maxZ,
                            maxX, minY, maxZ,
                            maxX, minY, minZ,
                            minX, minY, minZ);
                    break;

                case UP:
                    setVertices(quad,
                            minX, maxY, minZ,
                            maxX, maxY, minZ,
                            maxX, maxY, maxZ,
                            minX, maxY, maxZ);
                    break;

                case NORTH:
                    setVertices(quad,
                            maxX, minY, minZ,
                            minX, minY, minZ,
                            minX, maxY, minZ,
                            maxX, maxY, minZ);
                    break;

                case SOUTH:
                    setVertices(quad,
                            minX, minY, maxZ,
                            maxX, minY, maxZ,
                            maxX, maxY, maxZ,
                            minX, maxY, maxZ);
                    break;

                case WEST:
                    setVertices(quad,
                            minX, minY, minZ,
                            minX, minY, maxZ,
                            minX, maxY, maxZ,
                            minX, maxY, minZ);
                    break;

                case EAST:
                    setVertices(quad,
                            maxX, minY, maxZ,
                            maxX, minY, minZ,
                            maxX, maxY, minZ,
                            maxX, maxY, maxZ);
                    break;
            }

            quad.texFromSprite(sprite);
            quad.lighti(15, 15);
            quad.translatef((float) x, (float) y, (float) z);
            quad.transform(poseStack.last().pose());
            quad.render(buffer);
        }
    }

    private static void setVertices(
            MutableQuad quad,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double x3, double y3, double z3
    ) {
        quad.vertex_0.positiond(x0, y0, z0).texf(0, 0);
        quad.vertex_1.positiond(x1, y1, z1).texf(16, 0);
        quad.vertex_2.positiond(x2, y2, z2).texf(16, 16);
        quad.vertex_3.positiond(x3, y3, z3).texf(0, 16);
    }
}
