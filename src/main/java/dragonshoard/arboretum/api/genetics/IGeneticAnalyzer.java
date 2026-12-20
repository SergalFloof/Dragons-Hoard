package dragonshoard.arboretum.api.genetics;

import dragonshoard.arboretum.api.gui.IGuiElement;
import net.minecraft.client.gui.screens.Screen;

public interface IGeneticAnalyzer extends IGuiElement {

	IGeneticAnalyzerProvider getProvider();

	/**
	 * @return True if the analyzer is currently visible.
	 */
	boolean isVisible();

	void setVisible(boolean visible);

	/**
	 * Called at the end of the constructor of the analyzer provider.
	 */
	void init();

	/**
	 * Updates the displayed content of the analyzer.
	 */
	void update();

	/**
	 * Draws the tooltip of the element that is under the mouse.
	 */
	void drawTooltip(Screen screen, int mouseX, int mouseY);

	/**
	 * @return The element displaying the analyzed item.
	 */
	IGuiElement getItemElement();

	void updateSelected();

	void setSelectedSlot(int selectedSlot);

	int getSelected();
}