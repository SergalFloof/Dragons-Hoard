package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.core.gui.elements.DrawableElement;
import dragonshoard.core.client.gui.Drawable;

/**
 * A book content that displays a image.
 */
@OnlyIn(Dist.CLIENT)
public class ImageContent extends BookContent<Drawable> {
	//The size fo the gui element.
	private int width;
	private int height;
	//Centers the element between the end of the page and the last element
	private boolean center;

	@Override
	public Class<? extends Drawable> getDataClass() {
		return Drawable.class;
	}

	@Override
	public boolean addElements(IElementGroup page, IGuiElementFactory factory, @Nullable BookContent previous, @Nullable IGuiElement previousElement, int pageHeight) {
		if (data == null) {
			return false;
		}
		if (center) {
			page.pane(page.getWidth(), pageHeight - page.getHeight())
				.add(new DrawableElement(0, 0, width, height, data)).setAlign(GuiElementAlignment.MIDDLE_CENTER);
		} else {
			page.add(new DrawableElement(0, 0, width, height, data)).setAlign(GuiElementAlignment.TOP_CENTER);
		}
		return true;
	}
}
