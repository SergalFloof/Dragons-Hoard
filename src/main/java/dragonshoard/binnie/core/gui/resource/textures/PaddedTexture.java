package dragonshoard.binnie.core.gui.resource.textures;

import dragonshoard.binnie.core.gui.geometry.Area;
import dragonshoard.binnie.core.gui.geometry.Border;
import dragonshoard.binnie.core.resource.IBinnieTexture;

public class PaddedTexture extends Texture {
	public PaddedTexture(final int u, final int v, final int w, final int h, final int offset, final IBinnieTexture textureFile, final int leftPadding, final int rightPadding, final int topPadding, final int bottomPadding) {
		super(new Area(u, v, w, h), new Border(topPadding, rightPadding, bottomPadding, leftPadding), new Border(offset), textureFile);
	}
}
