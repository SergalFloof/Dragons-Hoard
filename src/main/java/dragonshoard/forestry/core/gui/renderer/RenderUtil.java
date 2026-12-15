package dragonshoard.forestry.core.gui.renderer;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class RenderUtil {

    @Nullable
    private static GuiGraphics guiGraphics;

    private RenderUtil() {
    }

    /**
     * Supplies the GuiGraphics instance for the current GUI render pass.
     */
    public static void setGuiGraphics(GuiGraphics graphics) {
        guiGraphics = graphics;
    }

    /**
     * Clears the active GuiGraphics instance after rendering.
     */
    public static void clearGuiGraphics() {
        guiGraphics = null;
    }

    @Nullable
    public static GuiGraphics getGuiGraphics() {
        return guiGraphics;
    }

    private static GuiGraphics getGraphics() {
        return Preconditions.checkNotNull(
                guiGraphics,
                "RenderUtil was called outside an active GUI render pass."
        );
    }

    public static void drawItem(Point pos, ItemStack itemStack) {
        drawItem(pos, itemStack, false);
    }

    public static void drawItem(Point pos, ItemStack itemStack, boolean rotating) {
        Preconditions.checkNotNull(itemStack);

        if (itemStack.isEmpty()) {
            return;
        }

        GuiGraphics graphics = getGraphics();
        Minecraft minecraft = Minecraft.getInstance();
        PoseStack poseStack = graphics.pose();

        poseStack.pushPose();

        if (rotating) {
            float phase = (System.currentTimeMillis() / 20L) % 360L;

            poseStack.translate(8.0F, 8.0F, 150.0F);
            poseStack.mulPose(
                    new Quaternionf().rotationAxis(
                            (float) Math.toRadians(phase),
                            0.0F,
                            -0.866F,
                            0.5F
                    )
            );
            poseStack.translate(-8.0F, -8.0F, -150.0F);
        }

        graphics.renderItem(itemStack, pos.xPos(), pos.yPos());

        // Keep stack counts and durability decorations upright while the
        // item icon itself rotates in preview slots.
        poseStack.popPose();

        graphics.renderItemDecorations(
                minecraft.font,
                itemStack,
                pos.xPos(),
                pos.yPos()
        );
    }

    public static void drawTexture(
            double xCoord,
            double yCoord,
            TextureAtlasSprite sprite,
            int maskTop,
            int maskRight,
            double zLevel
    ) {
        GuiGraphics graphics = getGraphics();

        int top = Mth.clamp(maskTop, 0, 16);
        int right = Mth.clamp(maskRight, 0, 16);

        if (top >= 16 || right >= 16) {
            return;
        }

        // A full sprite needs no clipping. In particular, avoid creating
        // a scissor rectangle from widget-local coordinates while the GUI
        // pose stack is translated to the widget's position.
        if (top == 0 && right == 0) {
            graphics.blit(
                    (int) xCoord,
                    (int) yCoord,
                    (int) zLevel,
                    16,
                    16,
                    sprite
            );
            return;
        }

        graphics.enableScissor(
                (int) xCoord,
                (int) (yCoord + top),
                (int) (xCoord + 16 - right),
                (int) (yCoord + 16)
        );

        graphics.blit(
                (int) xCoord,
                (int) yCoord,
                (int) zLevel,
                16,
                16,
                sprite
        );

        graphics.disableScissor();
    }

   

    public static void setColour(int hexColour) {
        GuiGraphics graphics = getGraphics();

        float alpha = ((hexColour >>> 24) & 0xFF) / 255.0F;
        float red = ((hexColour >>> 16) & 0xFF) / 255.0F;
        float green = ((hexColour >>> 8) & 0xFF) / 255.0F;
        float blue = (hexColour & 0xFF) / 255.0F;

        if (((hexColour >>> 24) & 0xFF) == 0) {
            alpha = 1.0F;
        }

        graphics.setColor(red, green, blue, alpha);
    }

    public static int getTextWidth(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    public static int getTextHeight() {
        Font font = Minecraft.getInstance().font;
        return font != null ? font.lineHeight : 0;
    }

    public static void drawText(IPoint pos, String text, int colour) {
        drawText(
                new Area(pos, new Point(500, 500)),
                TextJustification.TOP_LEFT,
                text,
                colour
        );
    }

    public static void drawText(
            IArea area,
            TextJustification justification,
            String text,
            int colour
    ) {
        if (area.size().xPos() <= 0.0F) {
            return;
        }

        GuiGraphics graphics = getGraphics();
        Font font = Minecraft.getInstance().font;

        List<net.minecraft.util.FormattedCharSequence> wrappedStrings =
                font.split(
                        Component.literal(text),
                        area.size().xPos()
                );

        float totalHeight = wrappedStrings.size() * getTextHeight();
        float posY = area.pos().yPos();

        if (area.size().yPos() > totalHeight) {
            posY += (area.size().yPos() - totalHeight)
                    * justification.getYOffset();
        }

        for (net.minecraft.util.FormattedCharSequence line : wrappedStrings) {
            float stringWidth = font.width(line);

            float posX = area.size().xPos() - stringWidth;
            posX *= justification.getXOffset();

            graphics.drawString(
                    font,
                    line,
                    (int) (area.pos().xPos() + posX),
                    (int) posY,
                    colour,
                    false
            );

            posY += getTextHeight();
        }
    }

    public static void drawSolidRect(
            float left,
            float top,
            float right,
            float bottom,
            int color
    ) {
        getGraphics().fill(
                (int) left,
                (int) top,
                (int) right,
                (int) bottom,
                color
        );
    }

    public static void drawSolidRect(IArea area, int colour) {
        drawSolidRect(
                area.pos().xPos(),
                area.pos().yPos(),
                area.pos().xPos() + area.size().xPos(),
                area.pos().yPos() + area.size().yPos(),
                0xFF000000 | colour
        );
    }

    public static void drawSolidRectWithAlpha(IArea area, int color) {
        drawSolidRect(
                area.pos().xPos(),
                area.pos().yPos(),
                area.pos().xPos() + area.size().xPos(),
                area.pos().yPos() + area.size().yPos(),
                color
        );
    }

    public static void drawGradientRect(
            IArea area,
            int startColor,
            int endColor
    ) {
        getGraphics().fillGradient(
                area.pos().xPos(),
                area.pos().yPos(),
                area.pos().xPos() + area.size().xPos(),
                area.pos().yPos() + area.size().yPos(),
                startColor,
                endColor
        );
    }

    public static void drawSprite(Point pos, @Nullable TextureAtlasSprite icon) {
        if (icon != null) {
            drawTexture(
                    pos.xPos(),
                    pos.yPos(),
                    icon,
                    0,
                    0,
                    0
            );
        }
    }

    public static void drawGuiSprite(Point pos, @Nullable TextureAtlasSprite icon) {
        if (icon != null) {
            drawTexture(
                    pos.xPos(),
                    pos.yPos(),
                    icon,
                    0,
                    0,
                    0
            );
        }
    }

    public static void drawFluid(Point pos, @Nullable FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return;
        }

        Fluid fluid = fluidStack.getFluid();
        IClientFluidTypeExtensions extensions =
                IClientFluidTypeExtensions.of(fluid);

        net.minecraft.resources.ResourceLocation stillTexture =
                extensions.getStillTexture(fluidStack);

        if (stillTexture == null) {
            return;
        }

        TextureAtlasSprite stillSprite =
                Minecraft.getInstance()
                        .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(stillTexture);

        int fluidColor = extensions.getTintColor(fluidStack);

        GuiGraphics graphics = getGraphics();

        float red = ((fluidColor >>> 16) & 0xFF) / 255.0F;
        float green = ((fluidColor >>> 8) & 0xFF) / 255.0F;
        float blue = (fluidColor & 0xFF) / 255.0F;
        float alpha = ((fluidColor >>> 24) & 0xFF) / 255.0F;

        graphics.setColor(red, green, blue, alpha);

        drawTexture(pos.xPos(), pos.yPos(), stillSprite, 0, 0, 100);

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}