package dragonshoard.arboretum.core.gui.resource.stylesheet;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;

import dragonshoard.arboretum.core.gui.resource.textures.Texture;

public class StyleSheet implements IStyleSheet {
	protected final Map<Object, Texture> textures = new HashMap<>();

	public StyleSheet(Map<String, Texture> textures) {
		this.textures.putAll(textures);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public boolean hasTexture(Object key) {
		return this.textures.containsKey(key.toString());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public Texture getTexture(Object key) {
		return this.textures.get(key.toString());
	}
}
