
package dragonshoard.core.gui.elem;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IContainingElement;
import dragonshoard.core.gui.IGuiElement;


import java.util.ArrayList;
import java.util.List;

public abstract class GuiElementContainer2 implements IContainingElement {

    public final BuildCraftGui gui;
    private final List<IGuiElement> children = new ArrayList<>();

    public GuiElementContainer2(BuildCraftGui gui) {
        this.gui = gui;
    }

    @Override
    public List<IGuiElement> getChildElements() {
        return this.children;
    }
}
