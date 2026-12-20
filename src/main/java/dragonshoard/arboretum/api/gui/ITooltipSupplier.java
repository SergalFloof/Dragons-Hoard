package dragonshoard.arboretum.api.gui;

import java.util.Collection;

@FunctionalInterface
public interface ITooltipSupplier {

	default boolean hasTooltip() {
		return true;
	}

	void addTooltip(Collection<String> tooltip, IGuiElement element, int mouseX, int mouseY);
}
