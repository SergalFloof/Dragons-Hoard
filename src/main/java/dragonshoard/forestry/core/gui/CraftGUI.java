package dragonshoard.forestry.core.gui;

import dragonshoard.forestry.core.gui.renderer.TextureRenderer;
import dragonshoard.forestry.core.gui.resource.stylesheet.StyleSheetManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CraftGUI {
	public static final TextureRenderer RENDER = new TextureRenderer();
	public static StyleSheetManager styleSheetManager;
}
