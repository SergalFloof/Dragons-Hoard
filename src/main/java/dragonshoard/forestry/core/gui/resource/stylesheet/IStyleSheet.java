package dragonshoard.forestry.core.gui.resource.stylesheet;

import dragonshoard.forestry.core.gui.resource.textures.Texture;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IStyleSheet {
	@SideOnly(Side.CLIENT)
	boolean hasTexture(Object key);

	@SideOnly(Side.CLIENT)
	Texture getTexture(Object key);
}
