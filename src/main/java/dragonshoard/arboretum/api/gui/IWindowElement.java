package dragonshoard.arboretum.api.gui;

import javax.annotation.Nullable;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureManager;

/**
 * The window element is the root element of the containment hierarchy.
 * It is the only element the GUI interacts with directly.
 */
public interface IWindowElement extends IElementGroup {

	/**
	 * Returns the mouse position.
	 */
	int getMouseX();

	/**
	 * Returns the mouse position.
	 */
	int getMouseY();

	/**
	 * Returns the mouse position relative to the given element.
	 */
	int getRelativeMouseX(@Nullable IGuiElement element);

	/**
	 * Returns the mouse position relative to the given element.
	 */
	int getRelativeMouseY(@Nullable IGuiElement element);

	/**
	 * Returns the current screen width.
	 */
	int getScreenWidth();

	/**
	 * Returns the current screen height.
	 */
	int getScreenHeight();

	/**
	 * Returns the current GUI height.
	 */
	int getGuiHeight();

	/**
	 * Returns the current GUI width.
	 */
	int getGuiWidth();

	int getGuiLeft();

	int getGuiTop();

	Screen getGui();

	TextureManager getTextureManager();

	Font getFontRenderer();

	@Nullable
	IGuiElement getMousedOverElement();

	@Nullable
	IGuiElement getDraggedElement();

	@Nullable
	IGuiElement getFocusedElement();

	boolean isMouseOver(IGuiElement element);

	boolean isDragged(IGuiElement element);

	boolean isFocused(IGuiElement element);
}