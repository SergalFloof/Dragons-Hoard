
package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.data.CraftingData;
import dragonshoard.arboretum.book.gui.elements.FabricatorElement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Book content that displays fabricator recipes.
 */
@OnlyIn(Dist.CLIENT)
public class FabricatorContent extends BookContent<CraftingData> {

    @Override
    public Class<CraftingData> getDataClass() {
        return CraftingData.class;
    }

    @Override
    public boolean addElements(
            IElementGroup page,
            IGuiElementFactory factory,
            @Nullable BookContent previous,
            @Nullable IGuiElement previousElement,
            int pageHeight
    ) {
        if (data == null) {
            return false;
        }

        if (!data.stack.isEmpty()) {
            page.add(new FabricatorElement(0, 0, data.stack));
        } else if (data.stacks.length > 0) {
            page.add(new FabricatorElement(0, 0, data.stacks));
        } else {
            return false;
        }

        return true;
    }
}
