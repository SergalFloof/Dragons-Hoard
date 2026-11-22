package dragonshoard.forestry.core.gui.minecraft.control;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.api.core.gui.IForestrySprite;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ControlIconDisplay extends Control {
	private final TextureAtlasSprite sprite;

	public ControlIconDisplay(final IWidget parent, final int x, final int y) {
		super(parent, x, y, 16, 16);
		this.sprite = null;
	}

	public ControlIconDisplay(final IWidget parent, final int x, final int y, final ResourceLocation icon) {
		super(parent, x, y, 16, 16);
		this.sprite = BinnieCore.getBinnieProxy().getTextureAtlasSprite(icon);
	}

	public ControlIconDisplay(final IWidget parent, final int x, final int y, IForestrySprite sprite) {
		super(parent, x, y, 16, 16);
		this.sprite = sprite.getSprite();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onRenderForeground(int guiWidth, int guiHeight) {
		RenderUtil.drawSprite(Point.ZERO, this.sprite);
	}
}
