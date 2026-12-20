package dragonshoard.arboretum.core.gui.tooltips;

import javax.annotation.Nullable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;


public interface IToolTipProvider {
	@Nullable
	@OnlyIn(Dist.CLIENT)
	ToolTip getToolTip(int mouseX, int mouseY);

	@OnlyIn(Dist.CLIENT)
	boolean isToolTipVisible();

	@OnlyIn(Dist.CLIENT)
	boolean isMouseOver(int mouseX, int mouseY);

	@OnlyIn(Dist.CLIENT)
	default boolean isRelativeToGui() {
		return true;
	}
}
