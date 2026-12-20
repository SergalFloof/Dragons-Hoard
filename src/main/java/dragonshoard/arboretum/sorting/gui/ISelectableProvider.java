package dragonshoard.arboretum.sorting.gui;

import java.util.Collection;

import net.minecraft.client.gui.GuiGraphics;

public interface ISelectableProvider<S> {

    Collection<S> getEntries();

    void onSelect(S selectable);

    void draw(GuiGraphics graphics, S selectable, int x, int y);

    String getName(S selectable);
}