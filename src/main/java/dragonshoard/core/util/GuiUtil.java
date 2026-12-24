
package dragonshoard.core.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteNineSliced;
import dragonshoard.core.fluid.Tank;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.fluids.FluidStack;

public final class GuiUtil {

    public static final IGuiArea AREA_WHOLE_SCREEN;

    private static final Deque<GuiRectangle> scissorRegions =
            new ArrayDeque<>();

    private GuiUtil() {
    }

    static {
        AREA_WHOLE_SCREEN = IGuiArea.create(
                () -> 0.0D,
                () -> 0.0D,
                GuiUtil::getScreenWidth,
                GuiUtil::getScreenHeight
        );
    }

    public static int getScreenWidth() {
        Minecraft mc = Minecraft.getInstance();

        return mc.screen != null
                ? mc.screen.width
                : mc.getWindow().getGuiScaledWidth();
    }

    public static int getScreenHeight() {
        Minecraft mc = Minecraft.getInstance();

        return mc.screen != null
                ? mc.screen.height
                : mc.getWindow().getGuiScaledHeight();
    }

    public static IGuiArea moveRectangleToCentre(GuiRectangle area) {
        double width = area.width;
        double height = area.height;

        DoubleSupplier x = () ->
                (AREA_WHOLE_SCREEN.getWidth() - width) / 2.0D;

        DoubleSupplier y = () ->
                (AREA_WHOLE_SCREEN.getHeight() - height) / 2.0D;

        return IGuiArea.create(
                IGuiPosition.create(x, y),
                width,
                height
        );
    }

    public static IGuiArea moveAreaToCentre(IGuiArea area) {
        if (area instanceof GuiRectangle) {
            return moveRectangleToCentre(area.asImmutable());
        }

        DoubleSupplier x = () ->
                (AREA_WHOLE_SCREEN.getWidth() - area.getWidth()) / 2.0D;

        DoubleSupplier y = () ->
                (AREA_WHOLE_SCREEN.getHeight() - area.getHeight()) / 2.0D;

        return IGuiArea.create(
                x,
                y,
                area::getWidth,
                area::getHeight
        );
    }

    public static ToolTip createToolTip(Supplier<ItemStack> stackRef) {
        return new ToolTip() {
            @Override
            public void refresh() {
                delegate().clear();

                ItemStack stack = stackRef.get();

                if (stack != null && !stack.isEmpty()) {
                    delegate().addAll(
                            GuiUtil.getFormattedTooltip(stack)
                    );
                }
            }
        };
    }

    public static <D> void drawVerticallyAppending(
            IGuiPosition element,
            Iterable<? extends D> iterable,
            IVerticalAppendingDrawer<D> drawer
    ) {
        double x = element.getX();
        double y = element.getY();

        for (D drawable : iterable) {
            y += drawer.draw(drawable, x, y);
        }
    }

    @FunctionalInterface
    public interface IVerticalAppendingDrawer<D> {
        double draw(D drawable, double x, double y);
    }

    public static void drawItemStackAt(
            GuiGraphics graphics,
            ItemStack stack,
            int x,
            int y
    ) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(mc.font, stack, x, y);
    }

    public static int drawHoveringText(
            GuiGraphics graphics,
            List<String> textLines,
            int mouseX,
            int mouseY,
            int screenWidth,
            int screenHeight,
            int maxTextWidth,
            Font font
    ) {
        if (textLines == null || textLines.isEmpty()) {
            return 0;
        }

        List<Component> components = new ArrayList<>();

        int titleLines = 1;

        for (int i = 0; i < textLines.size(); i++) {
            String line = textLines.get(i);

            if (maxTextWidth > 0 && font.width(line) > maxTextWidth) {
                List<net.minecraft.util.FormattedCharSequence> wrapped =
                        font.split(
                                Component.literal(line),
                                maxTextWidth
                        );

                for (net.minecraft.util.FormattedCharSequence ignored : wrapped) {
                    components.add(Component.literal(line));
                }

                if (i == 0) {
                    titleLines = wrapped.size();
                }
            } else {
                components.add(Component.literal(line));
            }
        }

        graphics.renderTooltip(
                font,
                components,
                Optional.empty(),
                mouseX,
                mouseY
        );

        int height = Math.max(1, components.size()) * 10;

        if (components.size() > titleLines) {
            height += 2;
        }

        return height + 5;
    }

    public static void drawHorizontalLine(
            GuiGraphics graphics,
            int startX,
            int endX,
            int y,
            int color
    ) {
        if (endX < startX) {
            int swap = startX;
            startX = endX;
            endX = swap;
        }

        graphics.fill(
                startX,
                y,
                endX + 1,
                y + 1,
                color
        );
    }

    public static void drawVerticalLine(
            GuiGraphics graphics,
            int x,
            int startY,
            int endY,
            int color
    ) {
        if (endY < startY) {
            int swap = startY;
            startY = endY;
            endY = swap;
        }

        graphics.fill(
                x,
                startY + 1,
                x + 1,
                endY,
                color
        );
    }

    public static void drawRect(
            GuiGraphics graphics,
            IGuiArea area,
            int color
    ) {
        graphics.fill(
                Mth.floor(area.getX()),
                Mth.floor(area.getY()),
                Mth.floor(area.getEndX()),
                Mth.floor(area.getEndY()),
                color
        );
    }

    public static void drawTexturedModalRect(
            GuiGraphics graphics,
            net.minecraft.resources.ResourceLocation texture,
            double posX,
            double posY,
            double textureX,
            double textureY,
            double width,
            double height
    ) {
        graphics.blit(
                texture,
                Mth.floor(posX),
                Mth.floor(posY),
                Mth.floor(textureX),
                Mth.floor(textureY),
                Mth.floor(width),
                Mth.floor(height)
        );
    }

    public static void drawFluid(
            GuiGraphics graphics,
            IGuiArea position,
            Tank tank
    ) {
        if (tank == null) {
            return;
        }

        drawFluid(
                graphics,
                position,
                tank.getFluidForRender(),
                tank.getCapacity()
        );
    }

    public static void drawFluid(
            GuiGraphics graphics,
            IGuiArea position,
            FluidStack fluid,
            int capacity
    ) {
        if (fluid == null || fluid.isEmpty()) {
            return;
        }

        drawFluid(
                graphics,
                position,
                fluid,
                fluid.getAmount(),
                capacity
        );
    }

    public static void drawFluid(
            GuiGraphics graphics,
            IGuiArea position,
            FluidStack fluid,
            int amount,
            int capacity
    ) {
        if (graphics == null
                || position == null
                || fluid == null
                || fluid.isEmpty()
                || amount <= 0
                || capacity <= 0) {
            return;
        }

        double height =
                amount * position.getHeight() / capacity;

        double startX = position.getX();
        double endX = position.getEndX();

        double startY;
        double endY;

        if (fluid.getFluid()
                .getFluidType()
                .isLighterThanAir()) {

            startY = position.getY() + height;
            endY = position.getY();

        } else {
            startY = position.getEndY();
            endY = startY - height;
        }

        dragonshoard.core.client.render.fluid.FluidRenderer
                .drawFluidForGui(
                        graphics,
                        fluid,
                        startX,
                        startY,
                        endX,
                        endY
                );
    }

    public static AutoGlScissor scissor(
            GuiGraphics graphics,
            double x,
            double y,
            double width,
            double height
    ) {
        return scissor(
                graphics,
                new GuiRectangle(x, y, width, height)
        );
    }

    public static AutoGlScissor scissor(
            GuiGraphics graphics,
            IGuiArea area
    ) {
        GuiRectangle rect = area.asImmutable();

        scissorRegions.push(rect);
        scissor0(graphics);

        return new AutoGlScissor() {
            private boolean closed;

            @Override
            public void close() {
                if (closed) {
                    return;
                }

                closed = true;

                GuiRectangle last = scissorRegions.pop();

                if (last != rect) {
                    throw new IllegalStateException(
                            "Popped rectangles in the wrong order!"
                    );
                }

                if (scissorRegions.isEmpty()) {
                    graphics.disableScissor();
                } else {
                    scissor0(graphics);
                }
            }
        };
    }

    private static void scissor0(GuiGraphics graphics) {
        GuiRectangle total = null;

        for (GuiRectangle rect : scissorRegions) {
            if (total == null) {
                total = rect;
                continue;
            }

            double minX = Math.max(total.x, rect.x);
            double minY = Math.max(total.y, rect.y);
            double maxX = Math.min(total.getEndX(), rect.getEndX());
            double maxY = Math.min(total.getEndY(), rect.getEndY());

            total = new GuiRectangle(
                    minX,
                    minY,
                    Math.max(0.0D, maxX - minX),
                    Math.max(0.0D, maxY - minY)
            );
        }

        if (total == null) {
            throw new IllegalStateException(
                    "Cannot apply an empty scissor stack!"
            );
        }

        graphics.enableScissor(
                Mth.floor(total.getX()),
                Mth.floor(total.getY()),
                Mth.ceil(total.getEndX()),
                Mth.ceil(total.getEndY())
        );
    }

    public static ISprite subRelative(
            ISprite sprite,
            double u,
            double v,
            double width,
            double height,
            double size
    ) {
        if (size == 0.0D) {
            throw new IllegalArgumentException(
                    "Sprite size cannot be zero"
            );
        }

        return subRelative(
                sprite,
                u / size,
                v / size,
                width / size,
                height / size
        );
    }

    public static ISprite subAbsolute(
            ISprite sprite,
            double uMin,
            double vMin,
            double uMax,
            double vMax,
            double spriteSize
    ) {
        if (spriteSize == 0.0D) {
            throw new IllegalArgumentException(
                    "Sprite size cannot be zero"
            );
        }

        return subAbsolute(
                sprite,
                uMin / spriteSize,
                vMin / spriteSize,
                uMax / spriteSize,
                vMax / spriteSize
        );
    }

    public static ISprite subRelative(
            ISprite sprite,
            double u,
            double v,
            double width,
            double height
    ) {
        return subAbsolute(
                sprite,
                u,
                v,
                u + width,
                v + height
        );
    }

    public static ISprite subAbsolute(
            ISprite sprite,
            double uMin,
            double vMin,
            double uMax,
            double vMax
    ) {
        if (sprite == null) {
            throw new IllegalArgumentException(
                    "Sprite cannot be null"
            );
        }

        if (uMin == 0.0D
                && vMin == 0.0D
                && uMax == 1.0D
                && vMax == 1.0D) {
            return sprite;
        }

        return new ISprite() {
            @Override
            public void bindTexture() {
                sprite.bindTexture();
            }

            @Override
            public double getInterpU(double u) {
                return sprite.getInterpU(
                        uMin + (uMax - uMin) * u
                );
            }

            @Override
            public double getInterpV(double v) {
                return sprite.getInterpV(
                        vMin + (vMax - vMin) * v
                );
            }
        };
    }

    public static SpriteNineSliced slice(
            ISprite sprite,
            int uMin,
            int vMin,
            int uMax,
            int vMax,
            int textureSize
    ) {
        return new SpriteNineSliced(
                sprite,
                uMin,
                vMin,
                uMax,
                vMax,
                textureSize
        );
    }

    public static SpriteNineSliced slice(
            ISprite sprite,
            double uMin,
            double vMin,
            double uMax,
            double vMax,
            double scale
    ) {
        return new SpriteNineSliced(
                sprite,
                uMin,
                vMin,
                uMax,
                vMax,
                scale
        );
    }

    public interface AutoGlScissor extends AutoCloseable {
        @Override
        void close();
    }

    public static List<String> getFormattedTooltip(ItemStack stack) {
        List<String> lines = getUnFormattedTooltip(stack);

        if (!lines.isEmpty()) {
            lines.set(
                    0,
                    stack.getRarity().color + lines.get(0)
            );
        }

        for (int i = 1; i < lines.size(); i++) {
            lines.set(
                    i,
                    ChatFormatting.GRAY + lines.get(i)
            );
        }

        return lines;
    }

    public static List<String> getUnFormattedTooltip(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Collections.emptyList();
        }

        Minecraft mc = Minecraft.getInstance();

        return stack.getTooltipLines(
                        mc.player,
                        mc.options.advancedItemTooltips
                                ? TooltipFlag.ADVANCED
                                : TooltipFlag.NORMAL
                )
                .stream()
                .map(Component::getString)
                .collect(java.util.stream.Collectors.toCollection(
                        ArrayList::new
                ));
    }

    public static String getStackDisplayName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }

        String name = stack.getHoverName().getString();

        if (name == null || name.isEmpty()) {
            Item item = stack.getItem();

            String info = item.toString()
                    + " " + item.getClass()
                    + " (" + stack.serializeNBT() + ")";

            BCLog.logger.warn(
                    "[lib.guide] Found null display name! " + info
            );

            return "!!NULL stack display name: " + info;
        }

        return name;
    }

    public static WrappedTextData getWrappedTextData(
            String text,
            Font font,
            int maxWidth,
            boolean shadow,
            float scale
    ) {
        List<net.minecraft.util.FormattedCharSequence> lines =
                font.split(
                        Component.literal(text),
                        Math.max(1, maxWidth)
                );

        return new WrappedTextData(
                font,
                lines,
                shadow,
                scale,
                maxWidth,
                (int) (lines.size() * font.lineHeight * scale)
        );
    }

    public static class WrappedTextData {

        public final Font renderer;

        public final List<net.minecraft.util.FormattedCharSequence> lines;

        public final float scale;

        public final boolean shadow;

        public final int width;

        public final int height;

        public WrappedTextData(
                Font renderer,
                List<net.minecraft.util.FormattedCharSequence> lines,
                boolean shadow,
                float scale,
                int width,
                int height
        ) {
            this.renderer = renderer;
            this.lines = lines;
            this.shadow = shadow;
            this.scale = scale;
            this.width = width;
            this.height = height;
        }

        public void drawAt(
                GuiGraphics graphics,
                int x,
                int y,
                int color,
                boolean centered
        ) {
            graphics.pose().pushPose();
            graphics.pose().scale(scale, scale, 1.0F);

            for (net.minecraft.util.FormattedCharSequence line : lines) {
                int drawX = centered
                        ? (int) (x / scale)
                                - renderer.width(line) / 2
                        : (int) (x / scale);

                graphics.drawString(
                        renderer,
                        line,
                        drawX,
                        (int) (y / scale),
                        color,
                        shadow
                );

                y += renderer.lineHeight * scale;
            }

            graphics.pose().popPose();
        }
    }
}
