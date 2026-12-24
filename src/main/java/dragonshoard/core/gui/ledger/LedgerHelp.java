
package dragonshoard.core.gui.ledger;

import dragonshoard.core.client.sprite.BCLibSprites;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.config.GuiConfigManager;
import dragonshoard.core.gui.elem.GuiElementContainerHelp;
import dragonshoard.core.gui.help.ElementHelpInfo;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.util.LocaleUtil;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class LedgerHelp extends Ledger_Neptune {

    private IGuiElement selected;
    private boolean foundAny;
    private boolean init;

    public LedgerHelp(BuildCraftGui gui, boolean expandPositive) {
        super(gui, -3368449, expandPositive);

        this.title = LocaleUtil.localize("gui.ledger.help");
        calculateMaxSize();

        ResourceLocation id =
                new ResourceLocation("buildcraftlib", "base");

        setOpenProperty(
                GuiConfigManager.getOrAddBoolean(
                        id,
                        "ledger.help.is_open",
                        false
                )
        );
    }

    @Override
    public void tick() {
        super.tick();

        if (this.currentWidth == CLOSED_WIDTH
                && this.currentHeight == CLOSED_HEIGHT) {

            this.selected = null;

            if (this.openElements.size() == 2) {
                this.openElements.remove(1);
                this.title = LocaleUtil.localize("gui.ledger.help");
                calculateMaxSize();
            }
        }
    }

    private void initializeHelp() {
        if (this.init) {
            return;
        }

        this.init = true;

        List<ElementHelpInfo.HelpPosition> elements =
                new ArrayList<>();

        for (IGuiElement element : this.gui.shownElements) {
            element.addHelpElements(elements);
        }

        this.foundAny = !elements.isEmpty();
    }

    @Override
    protected void drawIcon(double x, double y) {
        // The icon is rendered by the GuiGraphics foreground pass.
    }

    @Override
    public void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        super.drawForeground(graphics, partialTicks);

        initializeHelp();

        if (!shouldDrawOpen()) {
            return;
        }

        boolean selectionChanged = false;

        List<ElementHelpInfo.HelpPosition> elements =
                new ArrayList<>();

        for (IGuiElement element : this.gui.shownElements) {
            element.addHelpElements(elements);

            if (!elements.isEmpty()) {
                this.foundAny = true;
            }

            for (ElementHelpInfo.HelpPosition info : elements) {
                IGuiArea rect = info.target;

                boolean hovered = rect.contains(this.gui.mouse);
                boolean isSelected = this.selected == element;

                if (hovered && !isSelected && !selectionChanged) {
                    this.selected = element;

                    GuiElementContainerHelp container =
                            new GuiElementContainerHelp(
                                    this.gui,
                                    this.positionLedgerInnerStart
                            );

                    info.info.addGuiElements(container);

                    if (this.openElements.size() == 2) {
                        this.openElements.remove(1);
                    }

                    this.openElements.add(container);

                    this.title =
                            LocaleUtil.localize("gui.ledger.help")
                            + ": "
                            + LocaleUtil.localize(info.info.title);

                    calculateMaxSize();
                    selectionChanged = true;
                }

                isSelected = this.selected == element;

                int colour = info.info.colour;

                int alpha = hovered ? 110 : 55;

                if (isSelected) {
                    alpha = 150;
                }

                int overlay =
                        (alpha << 24) | (colour & 0x00FFFFFF);

                int left = (int) rect.getX();
                int top = (int) rect.getY();
                int right = (int) (rect.getX() + rect.getWidth());
                int bottom = (int) (rect.getY() + rect.getHeight());

                graphics.fill(left, top, right, bottom, overlay);
            }

            elements.clear();
        }

        graphics.pose().pushPose();

        graphics.pose().translate(0.0D, 0.0D, 1.0D);

        GuiIcon.draw(
                graphics,
                this.foundAny
                        ? BCLibSprites.HELP
                        : BCLibSprites.WARNING_MINOR,
                this.positionLedgerIconStart.getX(),
                this.positionLedgerIconStart.getY(),
                16.0D,
                16.0D
        );

        graphics.pose().popPose();
    }
}
