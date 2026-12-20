package dragonshoard.arboretum.core.gui.window;


import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class Panel extends Control {
	private final IPanelType type;

	public Panel(final IWidget parent, final int x, final int y, final int width, final int height, final IPanelType type) {
		super(parent, x, y, width, height);
		this.type = type;
	}

	public Panel(final IWidget parent, final IArea area, final IPanelType type) {
		this(parent, area.xPos(), area.yPos(), area.width(), area.height(), type);
	}

	public IPanelType getType() {
		return this.type;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		final IPanelType panelType = this.getType();
		if (panelType instanceof MinecraftGUI.PanelType) {
			switch ((MinecraftGUI.PanelType) panelType) {
				case BLACK: {
					CraftGUI.RENDER.texture(CraftGUITexture.PANEL_BLACK, this.getArea());
					break;
				}
				case GRAY: {
					CraftGUI.RENDER.texture(CraftGUITexture.PANEL_GRAY, this.getArea());
					break;
				}
				case TINTED: {
					CraftGUI.RENDER.texture(CraftGUITexture.PANEL_TINTED, this.getArea());
					break;
				}
				case OUTLINE: {
					CraftGUI.RENDER.texture(CraftGUITexture.OUTLINE, this.getArea());
					break;
				}
				case TAB_OUTLINE: {
					CraftGUI.RENDER.texture(CraftGUITexture.TAB_OUTLINE, this.getArea());
					break;
				}
				default: {
					break;
				}
			}
		}
	}

	public interface IPanelType {
	}
}
