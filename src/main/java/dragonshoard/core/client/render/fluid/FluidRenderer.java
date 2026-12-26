package dragonshoard.core.client.render.fluid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.util.MathUtil;
import dragonshoard.core.util.VecUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import java.util.Objects;

public final class FluidRenderer {

    private static final boolean[] DEFAULT_FACES = {
            true, true, true, true, true, true
    };

    private FluidRenderer() {
    }

    public static void renderFluid(
            FluidSpriteType type,
            IFluidTank tank,
            Vec3 min,
            Vec3 max,
            VertexConsumer builder,
            boolean[] sideRender
    ) {
        if (tank == null) {
            return;
        }

        renderFluid(
                type,
                tank.getFluid(),
                tank.getCapacity(),
                min,
                max,
                builder,
                sideRender
        );
    }

    public static void renderFluid(
            FluidSpriteType type,
            FluidStack fluid,
            int capacity,
            Vec3 min,
            Vec3 max,
            VertexConsumer builder,
            boolean[] sideRender
    ) {
        renderFluid(
                type,
                fluid,
                fluid == null ? 0.0D : fluid.getAmount(),
                capacity,
                min,
                max,
                builder,
                sideRender
        );
    }

    public static void renderFluid(
            FluidSpriteType type,
            FluidStack fluid,
            double amount,
            double capacity,
            Vec3 min,
            Vec3 max,
            VertexConsumer builder,
            boolean[] sideRender
    ) {
        renderFluid(
                type, fluid, amount, capacity, min, max,
                builder, sideRender, null
        );
    }

    public static void renderFluid(
            FluidSpriteType type,
            FluidStack fluid,
            double amount,
            double capacity,
            Vec3 min,
            Vec3 max,
            VertexConsumer builder,
            boolean[] sideRender,
            PoseStack.Pose pose
    ) {
        if (fluid == null || fluid.isEmpty()
                || amount <= 0.0D
                || capacity <= 0.0D
                || builder == null
                || min == null
                || max == null) {
            return;
        }

        if (type == null) {
            type = FluidSpriteType.STILL;
        }

        if (sideRender == null) {
            sideRender = DEFAULT_FACES;
        }

        if (sideRender.length < Direction.values().length) {
            throw new IllegalArgumentException(
                    "sideRender must contain six direction entries"
            );
        }

        double height = MathUtil.clamp(
                amount / capacity,
                0.0D,
                1.0D
        );

        boolean gaseous = fluid.getFluid()
                .getFluidType()
                .isLighterThanAir();

        Vec3 realMin;
        Vec3 realMax;

        if (gaseous) {
            realMin = VecUtil.replaceValue(
                    min,
                    Direction.Axis.Y,
                    MathUtil.interp(
                            1.0D - height,
                            min.y,
                            max.y
                    )
            );

            realMax = max;
        } else {
            realMin = min;

            realMax = VecUtil.replaceValue(
                    max,
                    Direction.Axis.Y,
                    MathUtil.interp(
                            height,
                            min.y,
                            max.y
                    )
            );
        }

        TextureAtlasSprite sprite = getFluidSprite(type, fluid);

        if (sprite == null) {
            return;
        }

        SpriteFluidFrozen frozenSprite = type == FluidSpriteType.FROZEN
                ? new SpriteFluidFrozen(sprite)
                : null;

        double xs = realMin.x;
        double ys = realMin.y;
        double zs = realMin.z;

        double xb = realMax.x;
        double yb = realMax.y;
        double zb = realMax.z;

        double xTexDiff = 0.0D;
        double yTexDiff = 0.0D;
        double zTexDiff = 0.0D;

        if (frozenSprite != null) {
            xTexDiff = getTextureOffset(min.x);
            yTexDiff = getTextureOffset(min.y);
            zTexDiff = getTextureOffset(min.z);
        }

        int color = IClientFluidTypeExtensions.of(fluid.getFluid())
                .getTintColor(fluid);

        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        float alpha = ((color >> 24) & 0xFF) / 255.0F;

        if (alpha == 0.0F) {
            alpha = 1.0F;
        }

        // Top and bottom.
        if (sideRender[Direction.UP.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.UP,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.XZ,
                    xs, yb, zb,
                    xb, yb, zb,
                    xb, yb, zs,
                    xs, yb, zs
            );
        }

        if (sideRender[Direction.DOWN.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.DOWN,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.XZ,
                    xs, ys, zs,
                    xb, ys, zs,
                    xb, ys, zb,
                    xs, ys, zb
            );
        }

        // West and east.
        if (sideRender[Direction.WEST.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.WEST,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.ZY,
                    xs, ys, zs,
                    xs, ys, zb,
                    xs, yb, zb,
                    xs, yb, zs
            );
        }

        if (sideRender[Direction.EAST.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.EAST,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.ZY,
                    xb, yb, zs,
                    xb, yb, zb,
                    xb, ys, zb,
                    xb, ys, zs
            );
        }

        // North and south.
        if (sideRender[Direction.NORTH.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.NORTH,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.XY,
                    xs, yb, zs,
                    xb, yb, zs,
                    xb, ys, zs,
                    xs, ys, zs
            );
        }

        if (sideRender[Direction.SOUTH.ordinal()]) {
            renderFace(
                    builder, sprite, frozenSprite, pose,
                    Direction.SOUTH,
                    red, green, blue, alpha,
                    xTexDiff, yTexDiff, zTexDiff,
                    TexMap.XY,
                    xs, ys, zb,
                    xb, ys, zb,
                    xb, yb, zb,
                    xs, yb, zb
            );
        }
    }

    private static double getTextureOffset(double value) {
        if (value > 1.0D || value < 0.0D) {
            return Math.floor(value);
        }

        return 0.0D;
    }

    private static void renderFace(
            VertexConsumer builder,
            TextureAtlasSprite sprite,
            SpriteFluidFrozen frozenSprite,
            PoseStack.Pose pose,
            Direction face,
            float red,
            float green,
            float blue,
            float alpha,
            double xTexDiff,
            double yTexDiff,
            double zTexDiff,
            TexMap texMap,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double x3, double y3, double z3,
            double x4, double y4, double z4
    ) {
        renderVertex(
                builder, sprite, frozenSprite, pose, face,
                red, green, blue, alpha,
                xTexDiff, yTexDiff, zTexDiff,
                texMap, x1, y1, z1
        );

        renderVertex(
                builder, sprite, frozenSprite, pose, face,
                red, green, blue, alpha,
                xTexDiff, yTexDiff, zTexDiff,
                texMap, x2, y2, z2
        );

        renderVertex(
                builder, sprite, frozenSprite, pose, face,
                red, green, blue, alpha,
                xTexDiff, yTexDiff, zTexDiff,
                texMap, x3, y3, z3
        );

        renderVertex(
                builder, sprite, frozenSprite, pose, face,
                red, green, blue, alpha,
                xTexDiff, yTexDiff, zTexDiff,
                texMap, x4, y4, z4
        );
    }

    private static void renderVertex(
            VertexConsumer builder,
            TextureAtlasSprite sprite,
            SpriteFluidFrozen frozenSprite,
            PoseStack.Pose pose,
            Direction face,
            float red,
            float green,
            float blue,
            float alpha,
            double xTexDiff,
            double yTexDiff,
            double zTexDiff,
            TexMap texMap,
            double x,
            double y,
            double z
    ) {
        double adjustedX = x - xTexDiff;
        double adjustedY = y - yTexDiff;
        double adjustedZ = z - zTexDiff;

        double u = texMap.getU(adjustedX, adjustedY, adjustedZ) * 16.0D;
        double v = texMap.getV(adjustedX, adjustedY, adjustedZ) * 16.0D;

        float textureU = frozenSprite != null
                ? frozenSprite.getU(u)
                : sprite.getU(u);

        float textureV = frozenSprite != null
                ? frozenSprite.getV(v)
                : sprite.getV(v);

        if (pose == null) {
            builder.vertex(x, y, z)
                    .color(red, green, blue, alpha)
                    .uv(textureU, textureV)
                    .uv2(240, 240)
                    .normal(
                            face.getStepX(),
                            face.getStepY(),
                            face.getStepZ()
                    )
                    .endVertex();
        } else {
            builder.vertex(pose.pose(), (float) x, (float) y, (float) z)
                    .color(red, green, blue, alpha)
                    .uv(textureU, textureV)
                    .uv2(240, 240)
                    .normal(
                            pose.normal(),
                            (float) face.getStepX(),
                            (float) face.getStepY(),
                            (float) face.getStepZ()
                    )
                    .endVertex();
        }
    }

    public static TextureAtlasSprite getFluidSprite(
            FluidSpriteType type,
            FluidStack fluid
    ) {
        if (fluid == null || fluid.isEmpty()) {
            return null;
        }

        return getFluidSprite(type, fluid.getFluid(), fluid);
    }

    public static TextureAtlasSprite getFluidSprite(
            FluidSpriteType type,
            Fluid fluid
    ) {
        if (fluid == null) {
            return null;
        }

        return getFluidSprite(
                type,
                fluid,
                new FluidStack(fluid, 1)
        );
    }

    private static TextureAtlasSprite getFluidSprite(
            FluidSpriteType type,
            Fluid fluid,
            FluidStack stack
    ) {
        if (type == null) {
            type = FluidSpriteType.STILL;
        }

        IClientFluidTypeExtensions extensions =
                IClientFluidTypeExtensions.of(fluid);

        var texture = switch (type) {
            case FLOWING -> extensions.getFlowingTexture(stack);
            case FROZEN, STILL -> extensions.getStillTexture(stack);
        };

        if (texture == null) {
            return null;
        }

        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(texture);
    }

    /**
     * Draws a tiled fluid texture inside a GUI.
     *
     * GuiGraphics is passed explicitly because modern Minecraft no longer
     * exposes the old global Tessellator/GL rendering path.
     */
    public static void drawFluidForGui(
            GuiGraphics graphics,
            FluidStack fluid,
            double startX,
            double startY,
            double endX,
            double endY
    ) {
        if (graphics == null || fluid == null || fluid.isEmpty()) {
            return;
        }

        FluidGuiRenderer.drawFluid(
                graphics,
                fluid,
                startX,
                startY,
                endX,
                endY
        );
    }

    private enum TexMap {
        XY,
        XZ,
        ZY;

        private double getU(double x, double y, double z) {
            return switch (this) {
                case XY, XZ -> x;
                case ZY -> z;
            };
        }

        private double getV(double x, double y, double z) {
            return switch (this) {
                case XY -> y;
                case XZ, ZY -> z;
            };
        }
    }

    public static class TankSize {

        public final Vec3 min;
        public final Vec3 max;

        public TankSize(
                int sx,
                int sy,
                int sz,
                int ex,
                int ey,
                int ez
        ) {
            this(
                    new Vec3(
                            sx / 16.0D,
                            sy / 16.0D,
                            sz / 16.0D
                    ),
                    new Vec3(
                            ex / 16.0D,
                            ey / 16.0D,
                            ez / 16.0D
                    )
            );
        }

        public TankSize(Vec3 min, Vec3 max) {
            this.min = Objects.requireNonNull(min);
            this.max = Objects.requireNonNull(max);
        }

        public TankSize shrink(double by) {
            return shrink(by, by, by);
        }

        public TankSize shrink(double x, double y, double z) {
            return new TankSize(
                    min.add(x, y, z),
                    max.subtract(x, y, z)
            );
        }

        public TankSize shrink(Vec3 by) {
            return shrink(by.x, by.y, by.z);
        }

        /**
         * Kept as an alias for compatibility with the original method name.
         */
        public TankSize shink(Vec3 by) {
            return shrink(by);
        }

        public TankSize rotateY() {
            Vec3 rotatedMin = rotateY(min);
            Vec3 rotatedMax = rotateY(max);

            return new TankSize(
                    VecUtil.min(rotatedMin, rotatedMax),
                    VecUtil.max(rotatedMin, rotatedMax)
            );
        }

        private static Vec3 rotateY(Vec3 vec) {
            return new Vec3(
                    1.0D - vec.z,
                    vec.y,
                    vec.x
            );
        }
    }
}