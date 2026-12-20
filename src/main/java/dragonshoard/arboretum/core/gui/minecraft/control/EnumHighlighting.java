package dragonshoard.arboretum.core.gui.minecraft.control;

import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftTooltip;

public enum EnumHighlighting {
	ERROR,
	WARNING,
	HELP,
	SHIFT_CLICK;

	int getColour() {
		switch (this) {
			case ERROR: {
				return MinecraftTooltip.getOutline(MinecraftTooltip.Type.ERROR);
			}
			case HELP: {
				return MinecraftTooltip.getOutline(Tooltip.Type.HELP);
			}
			case SHIFT_CLICK: {
				return 16776960;
			}
			case WARNING: {
				return MinecraftTooltip.getOutline(MinecraftTooltip.Type.WARNING);
			}
			default: {
				return 0;
			}
		}
	}
}
