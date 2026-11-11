package dragonshoard.forestry.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.gui.IElementGroup;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.IGuiElementFactory;
import dragonshoard.forestry.book.data.CraftingData;
import dragonshoard.forestry.book.gui.elements.CarpenterElement;

/**
 * A book content that displays a carpenter recipe.
 */
@SideOnly(Side.CLIENT)
public class CarpenterContent extends BookContent<CraftingData> {

	@Nullable
	@Override
	public Class<? extends CraftingData> getDataClass() {
		return CraftingData.class;
	}

	@Override
	public boolean addElements(IElementGroup page, IGuiElementFactory factory, @Nullable BookContent previous, @Nullable IGuiElement previousElement, int pageHeight) {
		if (data == null || (data.stack.isEmpty() && data.stacks.length == 0)) {
			return false;
		}
		if (!data.stack.isEmpty()) {
			page.add(new CarpenterElement(0, 0, data.stack));
		} else {
			page.add(new CarpenterElement(0, 0, data.stacks));
		}
		return true;
	}
}
