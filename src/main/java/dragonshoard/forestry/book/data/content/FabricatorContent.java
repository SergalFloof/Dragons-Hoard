
package dragonshoard.forestry.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.gui.IElementGroup;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.IGuiElementFactory;
import dragonshoard.forestry.book.data.CraftingData;
import dragonshoard.forestry.book.gui.elements.FabricatorElement;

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
