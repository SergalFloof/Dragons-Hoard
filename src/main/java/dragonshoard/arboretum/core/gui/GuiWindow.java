
package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;
import dragonshoard.arboretum.core.gui.elements.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Screen implementation of a GUI that contains {@link IGuiElement}s.
 */
public class GuiWindow extends Screen implements IGuiSizable {
    protected final Window<GuiWindow> window;
    protected final int xSize;
    protected final int ySize;

    protected int guiLeft;
    protected int guiTop;

    public GuiWindow(int xSize, int ySize) {
        super(Component.empty());

        this.xSize = xSize;
        this.ySize = ySize;
        this.window = new Window<>(xSize, ySize, this);

        addElements();
    }

    protected void addElements() {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        window.updateClient();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        window.setMousePosition(mouseX, mouseY);

        super.render(graphics, mouseX, mouseY, partialTick);

        window.draw(mouseX, mouseY);
    }

    protected void drawTooltips(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player != null
                && minecraft.player.containerMenu.getCarried().isEmpty()) {
            window.drawTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void init() {
        super.init();

        this.guiLeft = (this.width - xSize) / 2;
        this.guiTop = (this.height - ySize) / 2;

        window.setSize(this.width, this.height);
        window.init(guiLeft, guiTop);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        window.setSize(width, height);
        super.resize(minecraft, width, height);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            onClose();
            return true;
        }

        IGuiElement origin = window.getFocusedElement() == null
                ? window
                : window.getFocusedElement();

        window.postEvent(
                new GuiEvent.KeyEvent(origin, '\0', keyCode),
                GuiEventDestination.ALL
        );

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        IGuiElement origin = window.getFocusedElement() == null
                ? window
                : window.getFocusedElement();

        window.postEvent(
                new GuiEvent.KeyEvent(origin, codePoint, 0),
                GuiEventDestination.ALL
        );

        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        boolean handled = super.mouseClicked(mouseX, mouseY, button);

        IGuiElement origin = window.getMousedOverElement() == null
                ? window
                : window.getMousedOverElement();

        window.postEvent(
                new GuiEvent.DownEvent(
                        origin,
                        (int) mouseX,
                        (int) mouseY,
                        button
                ),
                GuiEventDestination.ALL
        );

        return handled;
    }

    @Override
    public boolean mouseReleased(
            double mouseX,
            double mouseY,
            int button
    ) {
        boolean handled = super.mouseReleased(mouseX, mouseY, button);

        IGuiElement origin = window.getMousedOverElement() == null
                ? window
                : window.getMousedOverElement();

        window.postEvent(
                new GuiEvent.UpEvent(
                        origin,
                        (int) mouseX,
                        (int) mouseY,
                        button
                ),
                GuiEventDestination.ALL
        );

        return handled;
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollDelta
    ) {
        if (scrollDelta != 0.0D) {
            window.postEvent(
                    new GuiEvent.WheelEvent(
                            window,
                            (int) (scrollDelta * 120.0D)
                    ),
                    GuiEventDestination.ALL
            );
        }

        return super.mouseScrolled(mouseX, mouseY, scrollDelta);
    }

    @Override
    public int getGuiLeft() {
        return guiLeft;
    }

    @Override
    public int getGuiTop() {
        return guiTop;
    }

    @Override
    public int getSizeX() {
        return xSize;
    }

    @Override
    public int getSizeY() {
        return ySize;
    }

    @Override
    public Minecraft getMC() {
        return Minecraft.getInstance();
    }
}
