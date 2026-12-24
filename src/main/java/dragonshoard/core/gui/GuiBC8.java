
package dragonshoard.core.gui;

import java.util.function.Function;

import dragonshoard.core.gui.json.BuildCraftJsonGui;
import dragonshoard.core.gui.json.InventorySlotHolder;
import dragonshoard.core.gui.ledger.LedgerHelp;
import dragonshoard.core.gui.ledger.LedgerOwnership;
import dragonshoard.core.tile.TileBC_Neptune;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class GuiBC8<C extends ContainerBC_Neptune>
        extends AbstractContainerScreen<C> {

    public final BuildCraftGui mainGui;
    public final C container;

    protected int xSize = 176;
    protected int ySize = 166;

    protected int guiLeft;
    protected int guiTop;

    protected GuiBC8(
            C container,
            Function<GuiBC8<?>, BuildCraftGui> constructor
    ) {
        super(
                container,
                container.player.getInventory(),
                Component.empty()
        );

        this.container = container;
        this.mainGui = constructor.apply(this);
    }

    public GuiBC8(C container) {
        this(
                container,
                gui -> new BuildCraftGui(
                        gui,
                        BuildCraftGui.createWindowedArea(gui)
                )
        );

        standardLedgerInit();
    }

    public GuiBC8(
            C container,
            ResourceLocation jsonGuiDef
    ) {
        super(
                container,
                container.player.getInventory(),
                Component.empty()
        );

        this.container = container;

        BuildCraftJsonGui jsonGui = new BuildCraftJsonGui(
                this,
                BuildCraftGui.createWindowedArea(this),
                jsonGuiDef
        );

        jsonGui.properties.put(
                "player.inventory",
                new InventorySlotHolder(
                        container,
                        container.player.getInventory()
                )
        );

        this.mainGui = jsonGui;

        standardLedgerInit();

        this.xSize = 10;
        this.ySize = 10;
    }

    private void standardLedgerInit() {
        if (this.container instanceof ContainerBCTile tileContainer) {
            this.mainGui.shownElements.add(
                    new LedgerOwnership(
                            this.mainGui,
                            (TileBC_Neptune) tileContainer.tile,
                            true
                    )
            );
        }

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
    protected void init() {
        this.imageWidth = this.xSize;
        this.imageHeight = this.ySize;

        super.init();

        this.guiLeft = this.leftPos;
        this.guiTop = this.topPos;

        initGui();
    }

    /**
     * Compatibility hook for GUI subclasses that previously overrode
     * initGui(). New GUI implementations should override init().
     */
    protected void initGui() {
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.mainGui.tick();
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTicks,
            int mouseX,
            int mouseY
    ) {
        this.mainGui.drawBackgroundLayer(
                graphics,
                partialTicks,
                mouseX,
                mouseY,
                () -> renderBackground(graphics)
        );

        drawBackgroundLayer(partialTicks);
        this.mainGui.drawElementBackgrounds(graphics);
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        this.mainGui.preDrawForeground(graphics);

        drawForegroundLayer();

        this.mainGui.drawElementForegrounds(
                graphics,
                () -> renderBackground(graphics)
        );

        drawForegroundLayerAboveElements();

        this.mainGui.postDrawForeground(graphics);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTicks
    ) {
        super.render(graphics, mouseX, mouseY, partialTicks);

        if (this.mainGui.currentMenu == null
                || !this.mainGui.currentMenu.shouldFullyOverride()) {
            renderTooltip(graphics, mouseX, mouseY);
        }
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
    public boolean charTyped(
            char codePoint,
            int modifiers
    ) {
        if (this.mainGui.onKeyTyped(codePoint, -1)) {
            return true;
        }

        return super.charTyped(codePoint, modifiers);
    }

    protected void drawBackgroundLayer(float partialTicks) {
    }

    protected void drawForegroundLayer() {
    }

    protected void drawForegroundLayerAboveElements() {
    }
}
