package dragonshoard.arboretum.core.gui.minecraft.control;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlImage extends Control {
	private final Object key;

	public ControlImage(final IWidget parent, final int x, final int y, final Texture text) {
		super(parent, x, y, text.width(), text.height());
		this.key = text;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderForeground(int guiWidth, int guiHeight) {
		CraftGUI.RENDER.texture(this.key, Point.ZERO);
	}
}
