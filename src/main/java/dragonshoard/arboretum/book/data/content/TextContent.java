package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.data.TextData;
import dragonshoard.arboretum.book.gui.elements.TextDataElement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A book content that displays one or more texts.
 */
@OnlyIn(Dist.CLIENT)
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
