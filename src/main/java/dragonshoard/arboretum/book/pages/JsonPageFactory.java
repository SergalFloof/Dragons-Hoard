package dragonshoard.arboretum.book.pages;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.book.IBookEntry;
import dragonshoard.arboretum.api.book.IBookPageFactory;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.elements.GuiElementFactory;
import dragonshoard.arboretum.core.gui.elements.layouts.VerticalLayout;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class JsonPageFactory implements IBookPageFactory {

	public static final String NAME = "json";
	public static final JsonPageFactory INSTANCE = new JsonPageFactory();

	private JsonPageFactory() {
	}

	@Override
	public Collection<IGuiElement> load(IBookEntry entry, int leftPageHeight, int rightPageHeight, int pageWidth) {
		List<IGuiElement> pages = new ArrayList<>();
		BookContent previous = null;
		IGuiElement previousElement = null;

		for (BookContent[] contentArray : entry.getContent()) {
			VerticalLayout page = new VerticalLayout(108);
			pages.add(page);
			for (BookContent content : contentArray) {
				if (content.addElements(page, GuiElementFactory.INSTANCE, previous, previousElement, GuiForesterBook.PAGE_HEIGHT - (pages.size() % 2 == 1 ? 13 : 0))) {
					previous = content;
					previousElement = page.getLastElement();
					page.layout();
				} else {
					previous = null;
					previousElement = null;
				}
			}
			previous = null;
			previousElement = null;
		}
		return pages;
	}
}
