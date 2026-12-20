package dragonshoard.arboretum.api.gui;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.gui.events.GuiElementEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;
import dragonshoard.arboretum.api.gui.events.GuiEventHandler;
import dragonshoard.arboretum.api.gui.events.GuiEventOrigin;

/**
 * A <em>gui element</em> is an object having a graphical representation that can be displayed on the screen and that
 * can interact with the user.
 * <p>
 * The interface most GUI elements of Forestry implement. Elements must be placed in a containment hierarchy whose
 * root is a top-level {@link IWindowElement}.
 */
public interface IGuiElement extends ICroppable {

	/* Position and Size */

	/**
	 * @return The x position of this element relative to its parent.
	 */
	int getX();

	/**
	 * @return The y position of this element relative to its parent.
	 */
	int getY();

	/**
	 * Sets the alignment of this element.
	 */
	IGuiElement setAlign(GuiElementAlignment align);

	/**
	 * The alignment defines the position of this element relative to its parent.
	 */
	GuiElementAlignment getAlign();

	/**
	 * @return The root of the containment hierarchy this element belongs to.
	 */
	IWindowElement getWindow();

	/**
	 * @return The x position of this element relative to the GUI.
	 */
	int getAbsoluteX();

	/**
	 * @return The y position of this element relative to the GUI.
	 */
	int getAbsoluteY();

	/**
	 * @return The width of this element.
	 */
	int getWidth();

	void setWidth(int width);

	/**
	 * @return The height of this element.
	 */
	int getHeight();

	void setHeight(int height);

	/**
	 * Sets the dimensions of this element.
	 */
	IGuiElement setSize(int width, int height);

	/**
	 * Sets the position of this element relative to its parent.
	 */
	IGuiElement setLocation(int xPos, int yPos);

	IGuiElement setOffset(int xOffset, int yOffset);

	/**
	 * Sets the dimensions and position of this element.
	 */
	IGuiElement setBounds(int xPos, int yPos, int width, int height);

	/**
	 * Sets the x position of this element relative to its parent.
	 */
	void setXPosition(int xPos);

	/**
	 * Sets the y position of this element relative to its parent.
	 */
	void setYPosition(int yPos);

	/* Parent */

	/**
	 * @return The parent element, or {@code null} if there is no parent.
	 */
	@Nullable
	IGuiElement getParent();

	/**
	 * Sets the parent of this element.
	 */
	IGuiElement setParent(@Nullable IGuiElement parent);

	/* Creation & Deletion */

	/**
	 * Called after this element has been added to a group and assigned its parent.
	 * Can be used to add child elements when this element is an {@link IElementGroup}.
	 */
	void onCreation();

	/**
	 * Called after this element has been removed from its group.
	 */
	void onDeletion();

	/* Rendering */

	/**
	 * Draws this element and its children.
	 *
	 * @param mouseX The x position of the mouse relative to the parent.
	 * @param mouseY The y position of the mouse relative to the parent.
	 */
	void draw(int mouseX, int mouseY);

	/**
	 * Draws this element at its current position.
	 */
	void drawElement(int mouseX, int mouseY);

	/* Mouse Over */

	/**
	 * @return {@code true} if the mouse is currently over this element.
	 */
	boolean isMouseOver(int mouseX, int mouseY);

	/**
	 * @return {@code true} if the mouse is currently over this element.
	 */
	boolean isMouseOver();

	default boolean canMouseOver() {
		return hasTooltip();
	}

	/* Updates */

	/**
	 * Updates the element. Called during the screen's tick/update cycle.
	 */
	void updateClient();

	/* State */

	/**
	 * @return {@code true} if this element can receive focus and process keys.
	 */
	default boolean canFocus() {
		return false;
	}

	/**
	 * @return {@code true} if this element is currently visible.
	 */
	boolean isVisible();

	/**
	 * Makes this element visible.
	 */
	void show();

	/**
	 * Hides this element.
	 */
	void hide();

	/**
	 * @return {@code true} if this element is enabled.
	 */
	boolean isEnabled();

	/* Tooltip */

	/**
	 * Adds an additional tooltip line.
	 */
	IGuiElement addTooltip(String line);

	/**
	 * Adds additional tooltip lines.
	 */
	IGuiElement addTooltip(Collection<String> lines);

	IGuiElement addTooltip(ITooltipSupplier supplier);

	/**
	 * @return {@code true} if this element currently has a tooltip.
	 */
	boolean hasTooltip();

	/**
	 * Clears tooltips added through {@link #addTooltip(String)} and
	 * {@link #addTooltip(Collection)}. Default tooltips are preserved.
	 */
	void clearTooltip();

	/**
	 * Returns the tooltip at the given mouse position.
	 */
	List<String> getTooltip(int mouseX, int mouseY);

	/**
	 * @return Tooltips added through {@link #addTooltip(String)} and
	 * {@link #addTooltip(Collection)}.
	 */
	List<String> getTooltip();

	/* Events */

	/**
	 * Adds an event handler for events received by this element.
	 */
	<E extends GuiElementEvent> void addEventHandler(Consumer<E> eventHandler);

	/**
	 * Adds an event handler for the specified event class.
	 */
	default <E extends GuiElementEvent> void addEventHandler(
			Class<? super E> eventClass,
			Consumer<E> eventHandler) {
		addEventHandler(new GuiEventHandler<>(eventClass, eventHandler));
	}

	/**
	 * Adds an event handler for the specified event class and origin.
	 */
	default <E extends GuiElementEvent> void addEventHandler(
			Class<? super E> eventClass,
			GuiEventOrigin origin,
			IGuiElement relative,
			Consumer<E> eventHandler) {
		addEventHandler(new GuiEventHandler<>(eventClass, origin, relative, eventHandler));
	}

	/**
	 * Adds an event handler for events originating from this element.
	 */
	default <E extends GuiElementEvent> void addSelfEventHandler(
			Class<? super E> eventClass,
			Consumer<E> eventHandler) {
		addEventHandler(new GuiEventHandler<>(eventClass, GuiEventOrigin.SELF, this, eventHandler));
	}

	/**
	 * Distributes an event to the elements specified by the destination.
	 */
	default void postEvent(GuiElementEvent event, GuiEventDestination destination) {
		destination.sendEvent(this, event);
	}

	default void postEvent(GuiElementEvent event) {
		postEvent(event, GuiEventDestination.SINGLE);
	}

	/**
	 * Receives an event and distributes it to this element's event handlers.
	 */
	void receiveEvent(GuiElementEvent event);
}