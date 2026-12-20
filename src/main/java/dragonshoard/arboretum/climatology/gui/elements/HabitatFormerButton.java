
package dragonshoard.arboretum.climatology.gui.elements;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.climatology.gui.GuiHabitatFormer;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.gui.GuiUtil;
import dragonshoard.arboretum.core.gui.elements.ButtonElement;
import dragonshoard.arboretum.core.items.EnumElectronTube;
import dragonshoard.core.client.gui.Drawable;

public class HabitatFormerButton extends ButtonElement {

    private static final Drawable ENABLED_BUTTON = new Drawable(
            GuiHabitatFormer.TEXTURE,
            234, 0,
            22, 22
    );

    private static final Drawable DISABLED_BUTTON = new Drawable(
            GuiHabitatFormer.TEXTURE,
            212, 0,
            22, 22
    );

    private final ItemStack iconStack;

    public HabitatFormerButton(
            int xPos,
            int yPos,
            boolean selectionButton,
            Consumer<Boolean> onClicked) {

        super(
                xPos,
                yPos,
                22,
                22,
                DISABLED_BUTTON,
                ENABLED_BUTTON,
                button -> onClicked.accept(selectionButton)
        );

        this.iconStack = selectionButton
                ? ModuleCore.getItems().tubes.get(EnumElectronTube.GOLD, 1)
                : ModuleCore.getItems().gearBronze;
    }

    @Override
    public void drawElement(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.drawElement(graphics, mouseX, mouseY);

        GuiUtil.drawItemStack(graphics, iconStack, 3, 3);
    }
}
