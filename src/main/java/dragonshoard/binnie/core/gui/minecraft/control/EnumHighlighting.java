package dragonshoard.binnie.core.gui.minecraft.control;

import dragonshoard.binnie.core.gui.minecraft.MinecraftTooltip;
import dragonshoard.forestry.core.gui.Tooltip;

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
