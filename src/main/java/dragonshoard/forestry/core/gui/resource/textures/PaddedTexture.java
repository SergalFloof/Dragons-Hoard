package dragonshoard.forestry.core.gui.resource.textures;

import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Border;
import dragonshoard.forestry.api.core.gui.IForestryTexture;

public class PaddedTexture extends Texture {
	public PaddedTexture(final int u, final int v, final int w, final int h, final int offset, final IForestryTexture textureFile, final int leftPadding, final int rightPadding, final int topPadding, final int bottomPadding) {
		super(new Area(u, v, w, h), new Border(topPadding, rightPadding, bottomPadding, leftPadding), new Border(offset), textureFile);
	}
}
