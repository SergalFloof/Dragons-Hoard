
package dragonshoard.forestry.core.gui.minecraft;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.events.EventKey;
import dragonshoard.forestry.core.gui.events.EventMouse;
import dragonshoard.forestry.core.gui.KeyBindings;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import org.lwjgl.glfw.GLFW;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class GuiCraftGUI extends AbstractContainerScreen<net.minecraft.world.inventory.AbstractContainerMenu> {
    private final Point mousePos;
    private final Window window;
    private ItemStack draggedItem;

    public GuiCraftGUI(final Window window) {
        super(
            window.getContainer(),
            Minecraft.getInstance().player.getInventory(),
            Component.empty()
        );

        this.mousePos = Point.ZERO;
        this.window = window;
        this.draggedItem = ItemStack.EMPTY;

        this.resize(window.getSize());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.window.updateClient();
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    @Override
    protected void renderBg(
        GuiGraphics graphics,
        float partialTick,
        int mouseX,
        int mouseY
    ) {
        // The Binnie window renders its own background.
    }

    @Override
    protected void init() {
        super.init();

        this.imageWidth = this.window.getSize().xPos();
        this.imageHeight = this.window.getSize().yPos();

        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        this.window.setSize(new Point(this.imageWidth, this.imageHeight));
        this.window.setPosition(new Point(this.leftPos, this.topPos));
        this.window.initGui();
    }

    public ItemStack getDraggedItem() {
        return this.draggedItem;
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        this.window.setMousePosition(
            mouseX - this.window.getPosition().xPos(),
            mouseY - this.window.getPosition().yPos()
        );

        this.renderBackground(graphics);

        RenderUtil.setGuiGraphics(graphics);
        try {
            this.window.render(this.width, this.height);
        } finally {
            RenderUtil.clearGuiGraphics();
        }

        this.draggedItem = this.minecraft.player == null
            ? ItemStack.EMPTY
            : this.minecraft.player.containerMenu.getCarried();

        if (!this.draggedItem.isEmpty()) {
            graphics.renderItem(
                this.draggedItem,
                mouseX - 8,
                mouseY - 8
            );
        }

        if (this.draggedItem.isEmpty()) {
            MinecraftTooltip tooltip = new MinecraftTooltip();

            boolean helpMode = this.isHelpMode();

            if (helpMode || this.showBasicHelpTooltips()) {
                tooltip.setType(Tooltip.Type.HELP);

                net.minecraft.world.item.TooltipFlag tooltipFlag =
                    helpMode
                        ? net.minecraft.world.item.TooltipFlag.Default.ADVANCED
                        : this.minecraft.options.advancedItemTooltips
                            ? net.minecraft.world.item.TooltipFlag.Default.ADVANCED
                            : net.minecraft.world.item.TooltipFlag.Default.NORMAL;

                if (!this.window.getHelpTooltip(tooltip, tooltipFlag)) {
                    this.window.getTooltip(tooltip, tooltipFlag);
                }
            } else {
                tooltip.setType(Tooltip.Type.STANDARD);

                net.minecraft.world.item.TooltipFlag tooltipFlag =
                    this.minecraft.options.advancedItemTooltips
                        ? net.minecraft.world.item.TooltipFlag.Default.ADVANCED
                        : net.minecraft.world.item.TooltipFlag.Default.NORMAL;

                this.window.getTooltip(tooltip, tooltipFlag);
            }

            if (tooltip.exists()) {
                this.renderTooltip(
                    graphics,
                    new Point(mouseX, mouseY),
                    tooltip
                );
            }
        }
    }

    private static final Pattern PATTERN_NBT_CONTENT =
        Pattern.compile(
            Tooltip.NBT_SEPARATOR + "(.*?)" + Tooltip.NBT_SEPARATOR
        );

    public void renderTooltip(
        GuiGraphics graphics,
        final Point mousePosition,
        final MinecraftTooltip tooltip
    ) {
        final int mouseX = mousePosition.xPos();
        final int mouseY = mousePosition.yPos();
        final Font font = this.font;
        ItemStack itemStack = tooltip.getItemStack();

        boolean containsItemRender = false;

        List<String> textLines = new ArrayList<>();

        for (final String string : tooltip.getList()) {
            if (string != null) {
                if (!string.contains(Tooltip.NBT_SEPARATOR)) {
                    textLines.addAll(
                        wrapText(font, string, tooltip.getMaxWidth())
                    );
                } else {
                    textLines.add(string);
                    containsItemRender = true;
                }
            }
        }

        int tooltipTextWidth = 0;

        for (String textLine : textLines) {
            int textLineWidth = font.width(textLine);

            if (textLine.contains(Tooltip.NBT_SEPARATOR)) {
                textLineWidth = 12 + font.width(
                    PATTERN_NBT_CONTENT.matcher(textLine)
                        .replaceAll(EmptyHelper.EMPTY_STRING)
                );
            }

            tooltipTextWidth = Math.max(tooltipTextWidth, textLineWidth);
        }

        if (!containsItemRender) {
            graphics.renderTooltip(
                font,
                itemStack,
                mouseX,
                mouseY
            );
        } else {
            this.drawHoveringText(
                graphics,
                itemStack,
                textLines,
                mouseX,
                mouseY,
                font,
                tooltipTextWidth,
                tooltip
            );
        }
    }

    private static List<String> wrapText(
        Font font,
        String text,
        int maxWidth
    ) {
        List<String> result = new ArrayList<>();

        if (maxWidth <= 0 || font.width(text) <= maxWidth) {
            result.add(text);
            return result;
        }

        String remaining = text;

        while (!remaining.isEmpty()) {
            String part = font.plainSubstrByWidth(remaining, maxWidth);

            if (part.isEmpty()) {
                break;
            }

            result.add(part);
            remaining = remaining.substring(part.length());
        }

        return result;
    }

    private void drawHoveringText(
        GuiGraphics graphics,
        @Nonnull ItemStack itemStack,
        List<String> textLines,
        int mouseX,
        int mouseY,
        Font font,
        int tooltipTextWidth,
        MinecraftTooltip tooltip
    ) {
        boolean needsWrap = false;

        int maxTextWidth = tooltip.getMaxWidth();
        int titleLinesCount = 1;
        int tooltipX = mouseX + 12;

        if (tooltipX + tooltipTextWidth + 4 > this.width) {
            tooltipX = mouseX - 16 - tooltipTextWidth;

            if (tooltipX < 4) {
                if (mouseX > this.width / 2) {
                    tooltipTextWidth = mouseX - 12 - 8;
                } else {
                    tooltipTextWidth = this.width - 16 - mouseX;
                }

                needsWrap = true;
            }
        }

        if (maxTextWidth > 0 && tooltipTextWidth > maxTextWidth) {
            tooltipTextWidth = maxTextWidth;
            needsWrap = true;
        }

        if (needsWrap) {
            int wrappedTooltipWidth = 0;
            List<String> wrappedTextLines = new ArrayList<>();

            for (int i = 0; i < textLines.size(); i++) {
                String textLine = textLines.get(i);
                List<String> wrappedLine = wrapText(
                    font,
                    textLine,
                    tooltipTextWidth
                );

                if (i == 0) {
                    titleLinesCount = wrappedLine.size();
                }

                for (String line : wrappedLine) {
                    int lineWidth = font.width(line);

                    if (textLine.contains(Tooltip.NBT_SEPARATOR)) {
                        lineWidth = 12 + font.width(
                            PATTERN_NBT_CONTENT.matcher(textLine)
                                .replaceAll(EmptyHelper.EMPTY_STRING)
                        );
                    }

                    wrappedTooltipWidth = Math.max(
                        wrappedTooltipWidth,
                        lineWidth
                    );

                    wrappedTextLines.add(line);
                }
            }

            tooltipTextWidth = wrappedTooltipWidth;
            textLines = wrappedTextLines;

            tooltipX = mouseX > this.width / 2
                ? mouseX - 16 - tooltipTextWidth
                : mouseX + 12;
        }

        int tooltipY = mouseY - 12;
        int tooltipHeight = 8;

        if (textLines.size() > 1) {
            tooltipHeight += 2 + (textLines.size() - 1) * 10;

            if (textLines.size() > titleLinesCount) {
                tooltipHeight += 2;
            }
        }

        if (tooltipY + tooltipHeight + 6 > this.height) {
            tooltipY = this.height - tooltipHeight - 6;
        }

        graphics.pose().pushPose();
        graphics.pose().translate(0.0D, 0.0D, 300.0D);

        final int backgroundColor = 0xF0100010;

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY - 4,
            tooltipX + tooltipTextWidth + 3,
            tooltipY - 3,
            backgroundColor,
            backgroundColor
        );

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY + tooltipHeight + 3,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 4,
            backgroundColor,
            backgroundColor
        );

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY - 3,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 3,
            backgroundColor,
            backgroundColor
        );

        graphics.fillGradient(
            tooltipX - 4,
            tooltipY - 3,
            tooltipX - 3,
            tooltipY + tooltipHeight + 3,
            backgroundColor,
            backgroundColor
        );

        graphics.fillGradient(
            tooltipX + tooltipTextWidth + 3,
            tooltipY - 3,
            tooltipX + tooltipTextWidth + 4,
            tooltipY + tooltipHeight + 3,
            backgroundColor,
            backgroundColor
        );

        final int borderColorStart =
            0x50000000 + MinecraftTooltip.getOutline(tooltip.getType());

        final int borderColorEnd =
            (borderColorStart & 0xFEFEFE) >> 1
                | borderColorStart & 0xFF000000;

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY - 2,
            tooltipX - 2,
            tooltipY + tooltipHeight + 2,
            borderColorStart,
            borderColorEnd
        );

        graphics.fillGradient(
            tooltipX + tooltipTextWidth + 2,
            tooltipY - 2,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 2,
            borderColorStart,
            borderColorEnd
        );

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY - 3,
            tooltipX + tooltipTextWidth + 3,
            tooltipY - 2,
            borderColorStart,
            borderColorStart
        );

        graphics.fillGradient(
            tooltipX - 3,
            tooltipY + tooltipHeight + 2,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 3,
            borderColorEnd,
            borderColorEnd
        );

        for (int lineNumber = 0; lineNumber < textLines.size(); ++lineNumber) {
            String line = textLines.get(lineNumber);

            if (lineNumber == 0) {
                line = MinecraftTooltip.getTitle(tooltip.getType()) + line;
            } else {
                line = MinecraftTooltip.getBody(tooltip.getType()) + line;
            }

            if (line.contains(Tooltip.NBT_SEPARATOR)) {
                this.drawItem(
                    graphics,
                    line,
                    tooltipX,
                    tooltipY
                );

                line = "   " + PATTERN_NBT_CONTENT.matcher(line)
                    .replaceAll(EmptyHelper.EMPTY_STRING);
            }

            graphics.drawString(
                font,
                line,
                tooltipX,
                tooltipY,
                0xFFFFFFFF,
                true
            );

            if (lineNumber + 1 == titleLinesCount) {
                tooltipY += 2;
            }

            tooltipY += 10;
        }

        graphics.pose().popPose();
    }

    private void drawItem(
        GuiGraphics graphics,
        String line,
        int tooltipX,
        int tooltipY
    ) {
        String[] parts = line.split(Tooltip.NBT_SEPARATOR);

        if (parts.length < 2) {
            return;
        }

        String itemTag = parts[1];

        try {
            CompoundTag tag = TagParser.parseTag(itemTag);
            ItemStack stack = ItemStack.of(tag);

            graphics.pose().pushPose();
            graphics.pose().translate(tooltipX, tooltipY - 1.5F, 0.0F);
            graphics.pose().scale(0.6F, 0.6F, 1.0F);

            graphics.renderItem(stack, 0, 0);

            graphics.pose().popPose();
        } catch (CommandSyntaxException exception) {
            Log.error("Failed to draw item for line: '{}'", line, exception);
        }
    }

    @Override
    public boolean mouseClicked(
        final double mouseX,
        final double mouseY,
        final int button
    ) {
        IWidget origin = this.window;

        if (this.window.getMousedOverWidget() != null) {
            origin = this.window.getMousedOverWidget();
        }

        this.window.callEvent(
            new EventMouse.Down(
                origin,
                (int) mouseX,
                (int) mouseY,
                button
            )
        );

        return true;
    }

    @Nullable
    public IWidget getWidgetUnderMouse() {
        return this.window.getMousedOverWidget();
    }

    @Override
    public boolean keyPressed(
        final int keyCode,
        final int scanCode,
        final int modifiers
    ) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE
            || (this.minecraft.options.keyInventory.matches(keyCode, scanCode)
                && this.window.getFocusedWidget() == null)) {
            this.onClose();
            return true;
        }

        final IWidget origin =
            this.window.getFocusedWidget() == null
                ? this.window
                : this.window.getFocusedWidget();

        this.window.callEvent(
            new EventKey.Down(origin, (char) 0, keyCode)
        );

        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        final IWidget origin =
            this.window.getFocusedWidget() == null
                ? this.window
                : this.window.getFocusedWidget();

        this.window.callEvent(
            new EventKey.Down(origin, codePoint, 0)
        );

        return true;
    }

    @Override
    public boolean mouseDragged(
        double mouseX,
        double mouseY,
        int button,
        double dragX,
        double dragY
    ) {
        this.mouseMovedOrUp(
            (int) mouseX,
            (int) mouseY,
            button
        );

        return true;
    }

    @Override
    public boolean mouseReleased(
        double mouseX,
        double mouseY,
        int button
    ) {
        this.mouseMovedOrUp(
            (int) mouseX,
            (int) mouseY,
            -1
        );

        return true;
    }

    protected void mouseMovedOrUp(
        final int x,
        final int y,
        final int button
    ) {
        final IWidget origin =
            this.window.getMousedOverWidget() == null
                ? this.window
                : this.window.getMousedOverWidget();

        if (button != 0) {
            this.window.callEvent(
                new EventMouse.Up(origin, x, y, button)
            );
        }
    }

    @Override
    public boolean mouseScrolled(
        double mouseX,
        double mouseY,
        double scrollDelta
    ) {
        if (scrollDelta != 0.0D) {
            this.window.callEvent(
                new EventMouse.Wheel(
                    this.window,
                    (int) (scrollDelta * 120.0D)
                )
            );
        }

        return true;
    }

    @Override
    public void removed() {
        this.window.onClose();
        super.removed();
    }

    public boolean isHelpMode() {
        return KeyBindings.holdForHelpTooltips.isDown();
    }

    public boolean showBasicHelpTooltips() {
        IWidget widgetUnderMouse = this.getWidgetUnderMouse();

        return widgetUnderMouse != null
            && widgetUnderMouse.showBasicHelpTooltipsByDefault();
    }

    public Font getFontRenderer() {
        return this.font;
    }

    public void resize(final IPoint size) {
        this.imageWidth = size.xPos();
        this.imageHeight = size.yPos();

        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        this.window.setPosition(
            new Point(this.leftPos, this.topPos)
        );
    }
}
