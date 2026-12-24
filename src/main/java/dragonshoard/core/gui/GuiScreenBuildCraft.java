
package dragonshoard.core.gui;


import dragonshoard.core.gui.json.BuildCraftJsonGui;
import dragonshoard.core.gui.ledger.LedgerHelp;
import dragonshoard.core.gui.pos.IGuiArea;

import java.util.function.Function;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiScreenBuildCraft extends Screen {

    public final BuildCraftGui mainGui;

    public GuiScreenBuildCraft() {
        this(g -> new BuildCraftGui(g));
    }

    public GuiScreenBuildCraft(IGuiArea area) {
        this(g -> new BuildCraftGui(g, area));
    }

    public GuiScreenBuildCraft(
            Function<GuiScreenBuildCraft, BuildCraftGui> constructor
    ) {
        super(Component.empty());
        this.mainGui = constructor.apply(this);
        standardLedgerInit();
    }

    public GuiScreenBuildCraft(ResourceLocation jsonGuiDef) {
        super(Component.empty());

        BuildCraftJsonGui jsonGui =
                new BuildCraftJsonGui(this, jsonGuiDef);

        this.mainGui = jsonGui;
        standardLedgerInit();
    }

    public GuiScreenBuildCraft(
            ResourceLocation jsonGuiDef,
            IGuiArea area
    ) {
        super(Component.empty());

        BuildCraftJsonGui jsonGui =
                new BuildCraftJsonGui(this, area, jsonGuiDef);

        this.mainGui = jsonGui;
        standardLedgerInit();
    }

    private void standardLedgerInit() {
        if (shouldAddHelpLedger()) {
            this.mainGui.shownElements.add(
                    new LedgerHelp(this.mainGui, false)
            );
        }
    }

    protected boolean shouldAddHelpLedger() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        this.mainGui.tick();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTicks
    ) {
        this.mainGui.drawBackgroundLayer(
                graphics,
                partialTicks,
                mouseX,
                mouseY,
                () -> renderBackground(graphics)
        );

        this.mainGui.drawElementBackgrounds(graphics);

        this.mainGui.drawElementForegrounds(
                graphics,
                () -> renderBackground(graphics)
        );

        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int mouseButton
    ) {
        if (this.mainGui.onMouseClicked(
                (int) mouseX,
                (int) mouseY,
                mouseButton
        )) {
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public boolean mouseReleased(
            double mouseX,
            double mouseY,
            int state
    ) {
        this.mainGui.onMouseReleased(
                (int) mouseX,
                (int) mouseY,
                state
        );

        return super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public boolean mouseDragged(
            double mouseX,
            double mouseY,
            int clickedMouseButton,
            double dragX,
            double dragY
    ) {
        this.mainGui.onMouseDragged(
                (int) mouseX,
                (int) mouseY,
                clickedMouseButton,
                0L
        );

        return super.mouseDragged(
                mouseX,
                mouseY,
                clickedMouseButton,
                dragX,
                dragY
        );
    }

    @Override
    public boolean keyPressed(
            int keyCode,
            int scanCode,
            int modifiers
    ) {
        if (this.mainGui.onKeyTyped('\0', keyCode)) {
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.mainGui.onKeyTyped(codePoint, -1)) {
            return true;
        }

        return super.charTyped(codePoint, modifiers);
    }
}
