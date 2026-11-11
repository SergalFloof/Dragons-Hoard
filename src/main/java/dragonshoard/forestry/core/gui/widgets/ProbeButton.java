
package dragonshoard.forestry.core.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;

import dragonshoard.forestry.core.gui.GuiEscritoire;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.core.utils.SoundUtil;
import dragonshoard.forestry.core.utils.Translator;

public class ProbeButton extends Widget {

    private final GuiEscritoire guiEscritoire;
    private boolean pressed;

    public ProbeButton(
            GuiEscritoire guiEscritoire,
            WidgetManager manager,
            int xPos,
            int yPos) {
        super(manager, xPos, yPos);
        this.guiEscritoire = guiEscritoire;
        width = 22;
        height = 25;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        graphics.blit(
                manager.gui.textureFile,
                startX + xPos,
                startY + yPos,
                228,
                pressed ? 47 : 22,
                width,
                height
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ToolTip tooltip = new ToolTip();
        tooltip.add(Translator.translateToLocal("for.gui.escritoire.probe"));
        return tooltip;
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        pressed = true;
        NetworkUtil.sendToServer(new PacketGuiSelectRequest(-1, 0));
        SoundUtil.playButtonClick();
    }

    @Override
    public boolean handleMouseRelease(int mouseX, int mouseY, int eventType) {
        if (pressed) {
            pressed = false;
        }

        return false;
    }

    @Override
    public void handleMouseMove(int mouseX, int mouseY, int mouseButton, long time) {
        if (manager.getAtPosition(
                mouseX - guiEscritoire.getGuiLeft(),
                mouseY - guiEscritoire.getGuiTop()) != this) {
            pressed = false;
        }
    }
}
