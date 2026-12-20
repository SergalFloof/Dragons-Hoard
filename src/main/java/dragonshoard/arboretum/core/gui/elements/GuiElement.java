
package dragonshoard.arboretum.core.gui.elements;

import com.google.common.base.MoreObjects;

import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.ITooltipSupplier;
import dragonshoard.arboretum.api.gui.IWindowElement;
import dragonshoard.arboretum.api.gui.events.ElementEvent;
import dragonshoard.arboretum.api.gui.events.GuiElementEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiElement implements IGuiElement {
	private final List<ITooltipSupplier> tooltipSuppliers = new ArrayList<>();
	private final Collection<Consumer<? extends GuiElementEvent>> eventHandlers = new ArrayList<>();

	protected int xPos;
	protected int yPos;
	protected int xOffset;
	protected int yOffset;

	protected int width;
	protected int height;

	protected int cropX;
	protected int cropY;
	protected int cropWidth = -1;
	protected int cropHeight = -1;

	@Nullable
	protected IGuiElement cropElement = null;

	private GuiElementAlignment align = GuiElementAlignment.TOP_LEFT;

	protected boolean visible = true;

	@Nullable
	protected IGuiElement parent;

	public GuiElement(int width, int height) {
		this(0, 0, width, height);
	}

	public GuiElement(int xPos, int yPos, int width, int height) {
		this.xPos = xPos;
		this.yPos = yPos;
		this.width = width;
		this.height = height;
	}

	@Override
	public void onCreation() {
		// Default implementation.
	}

	@Override
	public void onDeletion() {
		IWindowElement window = getWindow();
		window.postEvent(new ElementEvent.Deletion(this), GuiEventDestination.ALL);
	}

	@Override
	public final int getX() {
		int x = 0;
		int parentWidth = parent != null ? parent.getWidth() : -1;
		int elementWidth = getWidth();

		if (parentWidth >= 0 && parentWidth > elementWidth) {
			x = (int) ((parentWidth - elementWidth) * align.getXOffset());
		}

		return xPos + x + xOffset;
	}

	@Override
	public final int getY() {
		int y = 0;
		int parentHeight = parent != null ? parent.getHeight() : -1;
		int elementHeight = getHeight();

		if (parentHeight >= 0 && parentHeight > elementHeight) {
			y = (int) ((parentHeight - elementHeight) * align.getYOffset());
		}

		return yPos + y + yOffset;
	}

	public final int getAbsoluteX() {
		return parent == null ? getX() : getX() + parent.getAbsoluteX();
	}

	public final int getAbsoluteY() {
		return parent == null ? getY() : getY() + parent.getAbsoluteY();
	}


	@Override
	public final void draw(int mouseX, int mouseY) {
		if (!isVisible()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		GuiGraphics graphics = new GuiGraphics(
				minecraft,
				minecraft.renderBuffers().bufferSource());

		draw(graphics, mouseX, mouseY);
	}

	public final void draw(GuiGraphics graphics, int mouseX, int mouseY) {
		if (!isVisible()) {
			return;
		}

		graphics.pose().pushPose();
		graphics.pose().translate(getX(), getY(), 0.0F);

		if (isCropped()) {
			graphics.enableScissor(
					cropX,
					cropY,
					cropX + cropWidth,
					cropY + cropHeight);
		}

		drawElement(graphics, mouseX, mouseY);

		if (isCropped()) {
			graphics.disableScissor();
		}

		graphics.pose().popPose();
	}



	@Override
	public void drawElement(int mouseX, int mouseY) {
		// Default implementation for legacy element implementations.
	}

	public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
		drawElement(mouseX, mouseY);
	}


	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public void setHeight(int height) {
		setSize(width, height);
	}

	@Override
	public void setWidth(int width) {
		setSize(width, height);
	}

	@Override
	public IGuiElement setSize(int width, int height) {
		this.width = width;
		this.height = height;
		return this;
	}

	@Override
	public IGuiElement setOffset(int xOffset, int yOffset) {
		this.xOffset = xOffset;
		this.yOffset = yOffset;
		return this;
	}

	@Override
	public void setXPosition(int xPos) {
		setLocation(xPos, yPos);
	}

	@Override
	public void setYPosition(int yPos) {
		setLocation(xPos, yPos);
	}

	@Override
	public IGuiElement setLocation(int xPos, int yPos) {
		this.xPos = xPos;
		this.yPos = yPos;
		return this;
	}

	@Override
	public IGuiElement setBounds(int xPos, int yPos, int width, int height) {
		setLocation(xPos, yPos);
		setSize(width, height);
		return this;
	}

	@Override
	public IGuiElement setAlign(GuiElementAlignment align) {
		this.align = align;
		return this;
	}

	@Override
	public GuiElementAlignment getAlign() {
		return align;
	}

	public void setCroppedZone(
			@Nullable IGuiElement cropElement,
			int cropX,
			int cropY,
			int cropWidth,
			int cropHeight) {
		this.cropElement = cropElement;
		this.cropX = cropX;
		this.cropY = cropY;
		this.cropWidth = cropWidth;
		this.cropHeight = cropHeight;
	}

	@Nullable
	public IGuiElement getCropElement() {
		return cropElement;
	}

	public int getCropX() {
		return cropX;
	}

	public int getCropY() {
		return cropY;
	}

	public int getCropWidth() {
		return cropWidth;
	}

	public int getCropHeight() {
		return cropHeight;
	}

	public boolean isCropped() {
		return cropElement != null && cropWidth >= 0 && cropHeight >= 0;
	}

	@Override
	public IWindowElement getWindow() {
		if (parent == null) {
			throw new IllegalStateException(
					"Tried to access the window element of an element that doesn't have one.");
		}

		return parent.getWindow();
	}

	@Override
	public boolean isMouseOver(int mouseX, int mouseY) {
		if (!isVisible()) {
			return false;
		}

		return mouseX >= 0
				&& mouseX < getWidth()
				&& mouseY >= 0
				&& mouseY < getHeight();
	}

	@Override
	public final boolean isMouseOver() {
		IWindowElement window = getWindow();
		int mouseX = window.getRelativeMouseX(this);
		int mouseY = window.getRelativeMouseY(this);

		if (!isCropped()) {
			return isMouseOver(mouseX, mouseY);
		}

		IGuiElement cropRelative = cropElement != null ? cropElement : this;
		int posX = cropRelative.getAbsoluteX() - getAbsoluteX();
		int posY = cropRelative.getAbsoluteY() - getAbsoluteY();

		boolean inCrop = mouseX >= posX
				&& mouseY >= posY
				&& mouseX <= posX + cropWidth
				&& mouseY <= posY + cropHeight;

				return inCrop && isMouseOver(mouseX, mouseY);
	}

	protected void onUpdateClient() {
		// Default implementation.
	}

	@Override
	public void updateClient() {
		if (isVisible()) {
			onUpdateClient();
		}
	}

	@Override
	public boolean isVisible() {
		return visible && (parent == null || parent.isVisible());
	}

	@Override
	public void show() {
		visible = true;
	}

	@Override
	public void hide() {
		visible = false;
	}

	@Override
	public boolean isEnabled() {
		return parent == null || parent.isEnabled();
	}

	@Nullable
	@Override
	public IGuiElement getParent() {
		return parent;
	}

	@Override
	public IGuiElement setParent(@Nullable IGuiElement parent) {
		this.parent = parent;
		return this;
	}

	@Override
	public List<String> getTooltip(int mouseX, int mouseY) {
		List<String> lines = new ArrayList<>();

		tooltipSuppliers.stream()
		.filter(ITooltipSupplier::hasTooltip)
		.forEach(supplier ->
		supplier.addTooltip(lines, this, mouseX, mouseY));

		return lines;
	}

	@Override
	public IGuiElement addTooltip(String line) {
		addTooltip((tooltipLines, element, mouseX, mouseY) -> tooltipLines.add(line));
		return this;
	}

	@Override
	public IGuiElement addTooltip(Collection<String> lines) {
		addTooltip((tooltipLines, element, mouseX, mouseY) -> tooltipLines.addAll(lines));
		return this;
	}

	@Override
	public IGuiElement addTooltip(ITooltipSupplier supplier) {
		tooltipSuppliers.add(supplier);
		return this;
	}

	@Override
	public boolean hasTooltip() {
		return !tooltipSuppliers.isEmpty();
	}

	@Override
	public void clearTooltip() {
		tooltipSuppliers.clear();
	}

	@Override
	public List<String> getTooltip() {
		int mouseX = getWindow().getRelativeMouseX(this);
		int mouseY = getWindow().getRelativeMouseY(this);
		List<String> lines = new ArrayList<>();

		tooltipSuppliers.stream()
		.filter(ITooltipSupplier::hasTooltip)
		.forEach(supplier ->
		supplier.addTooltip(lines, this, mouseX, mouseY));

		return lines;
	}

	@Override
	public <E extends GuiElementEvent> void addEventHandler(Consumer<E> eventHandler) {
		eventHandlers.add(eventHandler);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void receiveEvent(GuiElementEvent event) {
		for (Consumer<? extends GuiElementEvent> eventHandler : eventHandlers) {
			((Consumer<GuiElementEvent>) eventHandler).accept(event);
		}
	}

	@Override
	public String toString() {
		return MoreObjects.toStringHelper(this)
				.add("x", getX())
				.add("y", getY())
				.add("w", width)
				.add("h", height)
				.add("a", align)
				.add("v", isVisible())
				.add("xO", xOffset)
				.add("yO", yOffset)
				.toString();
	}
}
