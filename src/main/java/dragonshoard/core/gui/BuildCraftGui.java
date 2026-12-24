
package dragonshoard.core.gui;

import dragonshoard.core.client.sprite.BCLibSprites;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.gui.config.GuiConfigManager;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.pos.MousePosition;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class BuildCraftGui {

    public static final IVariableNode.IVariableNodeBoolean isDebuggingEnabled;
    public static final IVariableNode.IVariableNodeBoolean isDebuggingShown;
    public static final GuiSpriteScaled SPRITE_DEBUG;

    static {
        ResourceLocation debugDef =
                new ResourceLocation("buildcraftlib", "base");

        isDebuggingShown = GuiConfigManager.getOrAddBoolean(
                debugDef,
                "debugging_is_shown",
                false
        );

        isDebuggingEnabled = GuiConfigManager.getOrAddBoolean(
                debugDef,
                "debugging_is_enabled",
                false
        );

        SPRITE_DEBUG = new GuiSpriteScaled(
                BCLibSprites.DEBUG,
                16.0D,
                16.0D
        );
    }

    public final Minecraft mc = Minecraft.getInstance();

    public final Screen gui;

    public final MousePosition mouse = new MousePosition();

    public final IGuiArea screenElement;

    public final IGuiArea rootElement;

    public final List<IGuiElement> shownElements = new ArrayList<>();

    public IMenuElement currentMenu;

    public IGuiPosition lowerLeftLedgerPos;

    public IGuiPosition lowerRightLedgerPos;

    private float lastPartialTicks;

    public BuildCraftGui(Screen gui, IGuiArea rootElement) {
        this.gui = gui;

        this.screenElement = IGuiArea.create(
                () -> 0.0D,
                () -> 0.0D,
                () -> this.mc.getWindow().getGuiScaledWidth(),
                () -> this.mc.getWindow().getGuiScaledHeight()
        );

        this.rootElement = rootElement;

        this.lowerLeftLedgerPos =
                rootElement.offset(0.0D, 5.0D);

        this.lowerRightLedgerPos =
                rootElement.getPosition(1, -1).offset(0.0D, 5.0D);
    }

    public BuildCraftGui(Screen gui) {
        this.gui = gui;

        this.screenElement = IGuiArea.create(
                () -> 0.0D,
                () -> 0.0D,
                () -> this.mc.getWindow().getGuiScaledWidth(),
                () -> this.mc.getWindow().getGuiScaledHeight()
        );

        this.rootElement = this.screenElement;

        this.lowerLeftLedgerPos =
                this.screenElement.getPosition(1, -1).offset(-5.0D, 5.0D);

        this.lowerRightLedgerPos =
                this.screenElement.offset(5.0D, 5.0D);
    }

    public static IGuiArea createWindowedArea(
            AbstractContainerScreen<?> gui
    ) {
        return IGuiArea.create(
                gui::getGuiLeft,
                gui::getGuiTop,
                gui::getXSize,
                gui::getYSize
        );
    }

    public final float getLastPartialTicks() {
        return this.lastPartialTicks;
    }

    public void tick() {
        if (this.currentMenu != null) {
            this.currentMenu.tick();
        }

        for (IGuiElement element : this.shownElements) {
            element.tick();
        }
    }

    public List<IGuiElement> getElementsAt(double x, double y) {
        List<IGuiElement> elements = new ArrayList<>();

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            elements.addAll(menu.getThisAndChildrenAt(x, y));

            if (menu.shouldFullyOverride()) {
                return elements;
            }
        }

        for (IGuiElement element : this.shownElements) {
            elements.addAll(element.getThisAndChildrenAt(x, y));
        }

        return elements;
    }

    private List<ToolTip> getAllTooltips() {
        List<ToolTip> tooltips = new ArrayList<>();

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            menu.addToolTips(tooltips);

            if (menu.shouldFullyOverride()) {
                return tooltips;
            }
        }

        if (this.gui instanceof ITooltipElement tooltipElement) {
            tooltipElement.addToolTips(tooltips);
        }

        for (IGuiElement element : this.shownElements) {
            element.addToolTips(tooltips);
        }

        return tooltips;
    }

    private int drawTooltip(
            GuiGraphics graphics,
            ToolTip tooltip,
            double x,
            double y
    ) {
        if (tooltip.isEmpty() || !tooltip.isReady()) {
            return 0;
        }

        List<Component> lines = new ArrayList<>();

        for (String line : tooltip) {
            lines.add(Component.literal(line));
        }

        graphics.renderTooltip(
                this.mc.font,
                lines,
                java.util.Optional.empty(),
                (int) Math.round(x),
                (int) Math.round(y)
        );

        return lines.size() * 10 + 8;
    }

    public void drawBackgroundLayer(
            GuiGraphics graphics,
            float partialTicks,
            int mouseX,
            int mouseY,
            Runnable menuBackgroundRenderer
    ) {
        this.lastPartialTicks = partialTicks;

        this.mouse.setMousePosition(mouseX, mouseY);

        if (this.currentMenu == null
                || !this.currentMenu.shouldFullyOverride()) {
            menuBackgroundRenderer.run();
        }

        if (isDebuggingShown.evaluate()) {
            SPRITE_DEBUG.drawAt(0.0D, 0.0D);

            if (isDebuggingEnabled.evaluate()) {
                graphics.fill(
                        0,
                        0,
                        16,
                        16,
                        872415231
                );

                if (this.rootElement != this.screenElement) {
                    int width = 320;
                    int height = 240;

                    int sx = (int) (
                            (this.rootElement.getWidth() - width) / 2.0D
                    );

                    int sy = (int) (
                            (this.rootElement.getHeight() - height) / 2.0D
                    );

                    int ex = sx + width + 1;
                    int ey = sy + height + 1;

                    sx--;
                    sy--;

                    graphics.fill(sx, sy, ex + 1, sy + 1, -1);
                    graphics.fill(sx, ey, ex + 1, ey + 1, -1);
                    graphics.fill(sx, sy, sx + 1, ey + 1, -1);
                    graphics.fill(ex, sy, ex + 1, ey + 1, -1);
                }
            }
        }
    }

    public void drawElementBackgrounds(GuiGraphics graphics) {
        for (IGuiElement element : this.shownElements) {
            if (element != this.currentMenu) {
                element.drawBackground(graphics, this.lastPartialTicks);
            }
        }
    }

    public void preDrawForeground(GuiGraphics graphics) {
        graphics.pose().pushPose();

        graphics.pose().translate(
                -this.rootElement.getX(),
                -this.rootElement.getY(),
                0.0D
        );
    }

    public void postDrawForeground(GuiGraphics graphics) {
        graphics.pose().popPose();
    }

    public void drawElementForegrounds(
            GuiGraphics graphics,
            Runnable menuBackgroundRenderer
    ) {
        for (IGuiElement element : this.shownElements) {
            if (element != this.currentMenu) {
                element.drawForeground(graphics, this.lastPartialTicks);
            }
        }

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            if (menu.shouldFullyOverride()
                    && menuBackgroundRenderer != null) {
                graphics.pose().pushPose();
                graphics.pose().translate(0.0D, 0.0D, 300.0D);

                menuBackgroundRenderer.run();

                graphics.pose().popPose();
            }

            menu.drawBackground(graphics, this.lastPartialTicks);
            menu.drawForeground(graphics, this.lastPartialTicks);
        }

        drawTooltips(graphics);

        if (isDebuggingEnabled.evaluate()) {
            drawDebugInfo(graphics);
        }
    }

    private void drawTooltips(GuiGraphics graphics) {
        double x = this.mouse.getX();
        double y = this.mouse.getY();

        for (ToolTip tooltip : getAllTooltips()) {
            y += drawTooltip(graphics, tooltip, x, y);
        }
    }

    private void drawDebugInfo(GuiGraphics graphics) {
        int x = 6;
        int y = 18;

        List<String> info = new ArrayList<>();
        Set<Integer> xAxisFilled = new HashSet<>();

        for (IGuiElement element :
                getElementsAt(this.mouse.getX(), this.mouse.getY())) {

            String name = element.getDebugInfo(info);

            int sx = (int) element.getX();
            int sy = (int) element.getY();

            int ex = sx + (int) element.getWidth() + 1;
            int ey = sy + (int) element.getHeight() + 1;

            sx--;
            sy--;

            int colour = name.hashCode() | 0xFF000000;

            float[] hsb = Color.RGBtoHSB(
                    colour & 0xFF,
                    colour >> 8 & 0xFF,
                    colour >> 16 & 0xFF,
                    null
            );

            int colourDark = Color.HSBtoRGB(
                    hsb[0],
                    hsb[1],
                    Math.max(hsb[2] - 0.25F, 0.0F)
            ) | 0xFF000000;

            graphics.fill(sx, sy, ex + 1, sy + 1, colour);
            graphics.fill(sx, ey, ex + 1, ey + 1, colour);
            graphics.fill(sx, sy, sx + 1, ey + 1, colour);
            graphics.fill(ex, sy, ex + 1, ey + 1, colour);

            graphics.fill(sx - 1, sy - 1, ex + 2, sy, colourDark);
            graphics.fill(sx - 1, ey + 1, ex + 2, ey + 2, colourDark);
            graphics.fill(sx - 1, sy - 1, sx, ey + 2, colourDark);
            graphics.fill(ex + 1, sy - 1, ex + 2, ey + 2, colourDark);

            graphics.drawString(this.mc.font, name, x, y, -1, false);

            int width = this.mc.font.width(name) + 3;

            int mx = sx + 3 >> 2 << 2;

            for (int x2 = mx; x2 < ex; x2 += 4) {
                if (xAxisFilled.add(x2)) {
                    mx = x2;
                    break;
                }
            }

            drawHorizontalLine(graphics, x + width, mx, y + 4, colour);
            drawVerticalLine(graphics, mx, y + 4, sy, colour);

            y += this.mc.font.lineHeight + 2;

            for (String line : info) {
                graphics.drawString(
                        this.mc.font,
                        line,
                        x + 7,
                        y,
                        -1,
                        false
                );

                y += this.mc.font.lineHeight + 2;
            }

            info.clear();
        }
    }

    private static void drawHorizontalLine(
            GuiGraphics graphics,
            int startX,
            int endX,
            int y,
            int colour
    ) {
        if (endX < startX) {
            int swap = startX;
            startX = endX;
            endX = swap;
        }

        graphics.fill(startX, y, endX + 1, y + 1, colour);
    }

    private static void drawVerticalLine(
            GuiGraphics graphics,
            int x,
            int startY,
            int endY,
            int colour
    ) {
        if (endY < startY) {
            int swap = startY;
            startY = endY;
            endY = swap;
        }

        graphics.fill(x, startY + 1, x + 1, endY, colour);
    }

    public boolean onMouseClicked(
            int mouseX,
            int mouseY,
            int mouseButton
    ) {
        this.mouse.setMousePosition(mouseX, mouseY);

        if (isDebuggingShown.evaluate()) {
            GuiRectangle debugRect = new GuiRectangle(
                    0.0D,
                    0.0D,
                    16.0D,
                    16.0D
            );

            if (debugRect.contains((IGuiPosition) this.mouse)) {
                isDebuggingEnabled.set(!isDebuggingEnabled.evaluate());
            }
        }

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            menu.onMouseClicked(mouseButton);

            if (menu.shouldFullyOverride()) {
                return true;
            }
        }

        for (IGuiElement element : this.shownElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseClicked(mouseButton);
            }
        }

        return false;
    }

    public void onMouseDragged(
            int mouseX,
            int mouseY,
            int clickedMouseButton,
            long timeSinceLastClick
    ) {
        this.mouse.setMousePosition(mouseX, mouseY);

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            menu.onMouseDragged(clickedMouseButton, timeSinceLastClick);

            if (menu.shouldFullyOverride()) {
                return;
            }
        }

        for (IGuiElement element : this.shownElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseDragged(
                        clickedMouseButton,
                        timeSinceLastClick
                );
            }
        }
    }

    public void onMouseReleased(
            int mouseX,
            int mouseY,
            int state
    ) {
        this.mouse.setMousePosition(mouseX, mouseY);

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            menu.onMouseReleased(state);

            if (menu.shouldFullyOverride()) {
                return;
            }
        }

        for (IGuiElement element : this.shownElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseReleased(state);
            }
        }
    }

    public boolean onKeyTyped(char typedChar, int keyCode) {
        boolean action = false;

        IMenuElement menu = this.currentMenu;

        if (menu != null) {
            action = menu.onKeyPress(typedChar, keyCode);

            if (action && menu.shouldFullyOverride()) {
                return true;
            }
        }

        for (IGuiElement element : this.shownElements) {
            if (element instanceof IInteractionElement interaction) {
                action |= interaction.onKeyPress(typedChar, keyCode);
            }
        }

        return action;
    }
}
