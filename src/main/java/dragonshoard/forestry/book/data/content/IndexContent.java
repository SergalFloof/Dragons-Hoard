package dragonshoard.forestry.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.gui.IElementGroup;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.IGuiElementFactory;
import dragonshoard.forestry.book.data.IndexData;
import dragonshoard.forestry.book.gui.elements.IndexElement;

@SideOnly(Side.CLIENT)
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
