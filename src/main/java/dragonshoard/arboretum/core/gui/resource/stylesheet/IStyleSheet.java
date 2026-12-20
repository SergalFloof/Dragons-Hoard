package dragonshoard.arboretum.core.gui.resource.stylesheet;

import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IStyleSheet {
	@OnlyIn(Dist.CLIENT)
	boolean hasTexture(Object key);

	@OnlyIn(Dist.CLIENT)
	Texture getTexture(Object key);
}
