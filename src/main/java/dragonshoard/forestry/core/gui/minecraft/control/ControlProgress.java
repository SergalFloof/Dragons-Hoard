package dragonshoard.forestry.core.gui.minecraft.control;


import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.gui.CraftGUI;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ControlProgress extends ControlProgressBase {
	private final Texture progressBlank;
	private final Texture progressBar;
	private final Alignment direction;

	public ControlProgress(final IWidget parent, final int x, final int y, final Texture progressBlank, final Texture progressBar, final Alignment dir) {
		super(parent, x, y, (progressBlank == null) ? 0 : progressBlank.width(), (progressBlank == null) ? 0 : progressBlank.height());
		this.progressBlank = progressBlank;
		this.progressBar = progressBar;
		this.progress = 0.0f;
		this.direction = dir;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		CraftGUI.RENDER.texture(this.progressBlank, this.getArea());
		CraftGUI.RENDER.texturePercentage(this.progressBar, this.getArea(), this.direction, this.progress);
	}
}
