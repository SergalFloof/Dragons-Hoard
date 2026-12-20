package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITextureSheet;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

class ControlBreedingProgress extends Control {
	private static final Texture Progress = new StandardTexture(80, 22, 4, 4, CraftGUITextureSheet.CONTROLS);
	private final float percentage;
	private final int colour;

	public ControlBreedingProgress(final IWidget parent, final int x, final int y, final int width, final int height, final IBreedingSystem system, final float percentage) {
		super(parent, x, y, width, height);
		this.percentage = percentage;
		this.colour = system.getColour();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		CraftGUI.RENDER.texture(CraftGUITexture.PANEL_BLACK, this.getArea());
		final IArea area = this.getArea().inset(1);
		area.setSize(new Point(Math.round(area.size().xPos() * this.percentage), area.size().yPos()));
		RenderUtil.setColour(this.colour);
		CraftGUI.RENDER.texture(ControlBreedingProgress.Progress, area);
	}
}
