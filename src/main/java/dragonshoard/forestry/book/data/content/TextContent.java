package dragonshoard.forestry.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.gui.IElementGroup;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.IGuiElementFactory;
import dragonshoard.forestry.book.data.TextData;
import dragonshoard.forestry.book.gui.elements.TextDataElement;

/**
 * A book content that displays one or more texts.
 */
@SideOnly(Side.CLIENT)
public class TextContent extends BookContent<TextData> {
	@Override
	public Class<? extends TextData> getDataClass() {
		return TextData.class;
	}

	@Override
	public boolean addElements(IElementGroup page, IGuiElementFactory factory, @Nullable BookContent previous, @Nullable IGuiElement previousElement, int pageHeight) {
		if (data == null) {
			return false;
		}
		TextDataElement element;
		if (previousElement instanceof TextDataElement) {
			element = (TextDataElement) previousElement;
		} else {
			element = new TextDataElement(0, 0, page.getWidth(), 0);
			page.add(element);
		}
		element.addData(data);
		return true;
	}
}
