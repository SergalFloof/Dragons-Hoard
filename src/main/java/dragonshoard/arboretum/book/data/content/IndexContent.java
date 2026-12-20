package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.data.IndexData;
import dragonshoard.arboretum.book.gui.elements.IndexElement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IndexContent extends BookContent<IndexData> {
	@Nullable
	@Override
	public Class<? extends IndexData> getDataClass() {
		return IndexData.class;
	}

	@Override
	public boolean addElements(IElementGroup page, IGuiElementFactory factory, @Nullable BookContent previous, @Nullable IGuiElement previousElement, int pageHeight) {
		if (data == null || data.entries.length <= 0) {
			return false;
		}
		page.add(new IndexElement(0, 0, data.entries));
		return true;
	}
}
