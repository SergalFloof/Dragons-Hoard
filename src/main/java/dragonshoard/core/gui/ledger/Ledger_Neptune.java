
package dragonshoard.core.gui.ledger;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.BCLibSprites;
import dragonshoard.core.client.sprite.SpriteNineSliced;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IContainingElement;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.elem.GuiElementDrawable;
import dragonshoard.core.gui.elem.GuiElementText;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.help.ElementHelpInfo;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

public class Ledger_Neptune
        implements IInteractionElement, IContainingElement {

    public static final ISprite SPRITE_EXP_NEG = BCLibSprites.LEDGER_LEFT;
    public static final ISprite SPRITE_EXP_POS = BCLibSprites.LEDGER_RIGHT;

    public static final SpriteNineSliced SPRITE_SPLIT_NEG =
            new SpriteNineSliced(SPRITE_EXP_NEG, 4, 4, 12, 12, 16);

    public static final SpriteNineSliced SPRITE_SPLIT_POS =
            new SpriteNineSliced(SPRITE_EXP_POS, 4, 4, 12, 12, 16);

    public static final int LEDGER_CHANGE_DIFF = 2;
    public static final int LEDGER_GAP = 4;
    public static final int CLOSED_WIDTH = 22;
    public static final int CLOSED_HEIGHT = 24;

    public final BuildCraftGui gui;
    public final int colour;
    public final boolean expandPositive;

    public final IGuiPosition positionLedgerStart;
    public final IGuiPosition positionLedgerIconStart;
    public final IGuiPosition positionLedgerInnerStart;

    protected double maxWidth = 96.0D;
    protected double maxHeight = 48.0D;

    protected double currentWidth = CLOSED_WIDTH;
    protected double currentHeight = CLOSED_HEIGHT;

    protected double lastWidth = currentWidth;
    protected double lastHeight = currentHeight;

    protected double interpWidth = lastWidth;
    protected double interpHeight = lastHeight;

    protected final List<IGuiElement> closedElements = new ArrayList<>();
    protected final List<IGuiElement> openElements = new ArrayList<>();

    protected IGuiPosition positionAppending;
    protected String title = "unknown";

    private int currentDifference = 0;

    @Nullable
    private IVariableNode.IVariableNodeBoolean isOpenProperty;

    public Ledger_Neptune(
            BuildCraftGui gui,
            int colour,
            boolean expandPositive
    ) {
        this.gui = gui;
        this.colour = colour;
        this.expandPositive = expandPositive;

        if (expandPositive) {
            this.positionLedgerStart = gui.lowerRightLedgerPos;
            gui.lowerRightLedgerPos =
                    getPosition(-1, 1).offset(0.0D, 5.0D);

            this.positionLedgerIconStart =
                    this.positionLedgerStart.offset(2.0D, 4.0D);
        } else {
            this.positionLedgerStart =
                    gui.lowerLeftLedgerPos.offset(() -> -getWidth(), 0.0D);

            gui.lowerLeftLedgerPos =
                    getPosition(1, 1).offset(0.0D, 5.0D);

            this.positionLedgerIconStart =
                    this.positionLedgerStart.offset(4.0D, 4.0D);
        }

        this.positionLedgerInnerStart =
                this.positionLedgerIconStart.offset(20.0D, 0.0D);

        this.positionAppending =
                this.positionLedgerInnerStart.offset(0.0D, 3.0D);

        GuiRectangle iconRect =
                new GuiRectangle(0.0D, 0.0D, 16.0D, 16.0D);

        ISimpleDrawable drawable = this::drawIcon;

        this.closedElements.add(
                new GuiElementDrawable(
                        gui,
                        iconRect.offset(this.positionLedgerIconStart),
                        drawable,
                        false
                )
        );

        appendText(this::getTitle, this::getTitleColour)
                .setDropShadow(true);

        calculateMaxSize();
    }

    protected GuiElementText appendText(String text, int colour) {
        return appendText(() -> text, colour);
    }

    protected GuiElementText appendText(
            Supplier<String> text,
            int colour
    ) {
        return appendText(text, () -> colour);
    }

    protected GuiElementText appendText(
            Supplier<String> text,
            IntSupplier colour
    ) {
        return append(
                new GuiElementText(
                        this.gui,
                        this.positionAppending,
                        text,
                        colour
                )
        );
    }

    protected <T extends IGuiElement> T append(T element) {
        this.openElements.add(element);

        this.positionAppending =
                this.positionAppending.offset(
                        () -> 0.0D,
                        () -> 3.0D + element.getHeight()
                );

        return element;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setOpenProperty(
            IVariableNode.IVariableNodeBoolean prop
    ) {
        this.isOpenProperty = prop;

        this.currentDifference = 1;
        this.lastWidth = this.currentWidth = this.maxWidth;
        this.lastHeight = this.currentHeight = this.maxHeight;

        this.currentDifference = -1;
        this.lastWidth = this.currentWidth = CLOSED_WIDTH;
        this.lastHeight = this.currentHeight = CLOSED_HEIGHT;
    }

    @Override
    public void calculateSizes() {
        calculateMaxSize();

        if (this.isOpenProperty != null) {
            setOpenProperty(this.isOpenProperty);
        }
    }

    public void calculateMaxSize() {
        double width = CLOSED_WIDTH;
        double height = CLOSED_HEIGHT;

        for (IGuiElement element : this.openElements) {
            width = Math.max(width, element.getEndX());
            height = Math.max(height, element.getEndY());
        }

        width -= getX();
        height -= getY();

        this.maxWidth = width + 8.0D;
        this.maxHeight = height + 8.0D;
    }

    @Override
    public void tick() {
        this.lastWidth = this.currentWidth;
        this.lastHeight = this.currentHeight;

        double targetWidth = this.currentWidth;
        double targetHeight = this.currentHeight;

        if (this.currentDifference == 1) {
            targetWidth = this.maxWidth;
            targetHeight = this.maxHeight;
        } else if (this.currentDifference == -1) {
            targetWidth = CLOSED_WIDTH;
            targetHeight = CLOSED_HEIGHT;
        } else {
            return;
        }

        double maxDiff = Math.max(
                this.maxWidth - CLOSED_WIDTH,
                this.maxHeight - CLOSED_HEIGHT
        );

        double ledgerDiff = Mth.clamp(maxDiff / 5.0D, 1.0D, 15.0D);

        this.currentWidth = approach(
                this.currentWidth,
                targetWidth,
                ledgerDiff
        );

        this.currentHeight = approach(
                this.currentHeight,
                targetHeight,
                ledgerDiff
        );
    }

    private static double approach(
            double current,
            double target,
            double amount
    ) {
        if (current < target) {
            return Math.min(current + amount, target);
        }

        if (current > target) {
            return Math.max(current - amount, target);
        }

        return current;
    }

    private static double interp(
            double past,
            double current,
            float partialTicks
    ) {
        if (past == current) {
            return current;
        }

        if (partialTicks <= 0.0F) {
            return past;
        }

        if (partialTicks >= 1.0F) {
            return current;
        }

        return past * (1.0F - partialTicks)
                + current * partialTicks;
    }

    @Deprecated
    public GuiRectangle getEnclosingRectangle() {
        return asImmutable();
    }

    public final boolean shouldDrawOpen() {
        return this.currentWidth > CLOSED_WIDTH
                || this.currentHeight > CLOSED_HEIGHT;
    }

    @Override
    public List<IGuiElement> getChildElements() {
        return this.openElements;
    }

    @Override
    public IGuiPosition getChildElementPosition() {
        return this.positionLedgerInnerStart;
    }

    public List<IGuiElement> getClosedElements() {
        return this.closedElements;
    }

    public void drawBackground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        this.interpWidth = interp(
                this.lastWidth,
                this.currentWidth,
                partialTicks
        );

        this.interpHeight = interp(
                this.lastHeight,
                this.currentHeight,
                partialTicks
        );

        SpriteNineSliced split = this.expandPositive
                ? SPRITE_SPLIT_POS
                : SPRITE_SPLIT_NEG;

        float red = (this.colour >> 16 & 255) / 255.0F;
        float green = (this.colour >> 8 & 255) / 255.0F;
        float blue = (this.colour & 255) / 255.0F;
        float alpha = (this.colour >>> 24) / 255.0F;

        RenderSystem.setShaderColor(red, green, blue, alpha);

        // SpriteNineSliced currently owns its tessellator rendering.
        split.draw(
                getX(),
                getY(),
                this.interpWidth,
                this.interpHeight
        );

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int left = (int) this.positionLedgerIconStart.getX();
        int top = (int) this.positionLedgerIconStart.getY();

        graphics.enableScissor(
                left,
                top,
                left + (int) this.interpWidth - 4,
                top + (int) this.interpHeight - 8
        );

        for (IGuiElement element : this.closedElements) {
            element.drawBackground(graphics, partialTicks);
        }

        if (shouldDrawOpen()) {
            for (IGuiElement element : this.openElements) {
                element.drawBackground(graphics, partialTicks);
            }
        }

        graphics.disableScissor();
    }

    public void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        int left = (int) this.positionLedgerIconStart.getX();
        int top = (int) this.positionLedgerIconStart.getY();

        graphics.enableScissor(
                left,
                top,
                left + (int) this.interpWidth - 8,
                top + (int) this.interpHeight - 8
        );

        for (IGuiElement element : this.closedElements) {
            element.drawForeground(graphics, partialTicks);
        }

        if (shouldDrawOpen()) {
            for (IGuiElement element : this.openElements) {
                element.drawForeground(graphics, partialTicks);
            }
        }

        graphics.disableScissor();
    }

    @Override
    public void onMouseClicked(int button) {
        boolean childClicked = false;

        for (IGuiElement element : this.openElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseClicked(button);
                childClicked |= element.contains(this.gui.mouse);
            }
        }

        for (IGuiElement element : this.closedElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseClicked(button);
                childClicked |= element.contains(this.gui.mouse);
            }
        }

        if (!childClicked && contains(this.gui.mouse)) {
            boolean nowOpen = false;

            if (this.currentDifference == 1) {
                this.currentDifference = -1;
            } else {
                this.currentDifference = 1;
                nowOpen = true;
            }

            if (this.isOpenProperty != null) {
                this.isOpenProperty.set(nowOpen);
            }
        }
    }

    @Override
    public void onMouseDragged(
            int button,
            long ticksSinceClick
    ) {
        for (IGuiElement element : this.openElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseDragged(button, ticksSinceClick);
            }
        }

        for (IGuiElement element : this.closedElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseDragged(button, ticksSinceClick);
            }
        }
    }

    @Override
    public void onMouseReleased(int button) {
        for (IGuiElement element : this.openElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseReleased(button);
            }
        }

        for (IGuiElement element : this.closedElements) {
            if (element instanceof IInteractionElement interaction) {
                interaction.onMouseReleased(button);
            }
        }
    }

    protected void drawIcon(double x, double y) {
    }

    @Override
    public double getX() {
        return this.positionLedgerStart.getX();
    }

    @Override
    public double getY() {
        return this.positionLedgerStart.getY();
    }

    @Override
    public double getWidth() {
        float partialTicks = this.gui.getLastPartialTicks();

        return interp(
                this.lastWidth,
                this.currentWidth,
                partialTicks
        );
    }

    @Override
    public double getHeight() {
        float partialTicks = this.gui.getLastPartialTicks();

        return interp(
                this.lastHeight,
                this.currentHeight,
                partialTicks
        );
    }

    public String getTitle() {
        return I18n.get(this.title);
    }

    public int getTitleColour() {
        return -1980113;
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        for (IGuiElement element : this.closedElements) {
            element.addToolTips(tooltips);
        }

        if (shouldDrawOpen()) {
            for (IGuiElement element : this.openElements) {
                element.addToolTips(tooltips);
            }
        }

        if ((this.currentWidth != this.maxWidth
                || this.currentHeight != this.maxHeight)
                && contains(this.gui.mouse)) {
            tooltips.add(new ToolTip(getTitle()));
        }
    }

    @Override
    public void addHelpElements(
            List<ElementHelpInfo.HelpPosition> elements
    ) {
        for (IGuiElement element : this.closedElements) {
            element.addHelpElements(elements);
        }

        if (this.currentWidth == this.maxWidth
                && this.currentHeight == this.maxHeight) {
            for (IGuiElement element : this.openElements) {
                element.addHelpElements(elements);
            }
        }
    }
}
