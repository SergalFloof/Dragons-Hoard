
package dragonshoard.arboretum.core.gui;

import java.awt.Rectangle;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.IErrorSource;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.gui.elements.Window;
import dragonshoard.arboretum.core.gui.ledgers.ClimateLedger;
import dragonshoard.arboretum.core.gui.ledgers.HintLedger;
import dragonshoard.arboretum.core.gui.ledgers.LedgerManager;
import dragonshoard.arboretum.core.gui.ledgers.OwnerLedger;
import dragonshoard.arboretum.core.gui.ledgers.PowerLedger;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.render.ColourProperties;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.energy.EnergyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

public abstract class GuiForestry<C extends AbstractContainerMenu>
extends AbstractContainerScreen<C> implements IGuiSizable {

	protected final C container;

	public final ResourceLocation textureFile;
	protected final WidgetManager widgetManager;
	protected final LedgerManager ledgerManager;
	protected final TextLayoutHelper textLayout;
	protected final Window window;

	protected GuiForestry(String texture, C container, Inventory inventory, Component title) {
		this(new ForestryResource(texture), container, inventory, title);
	}

	protected GuiForestry(
			ResourceLocation texture,
			C container,
			Inventory inventory,
			Component title) {
		super(container, inventory, title);

		this.textureFile = texture;
		this.container = container;

		this.widgetManager = new WidgetManager(this);
		this.ledgerManager = new LedgerManager(this);
		this.window = new Window<>(imageWidth, imageHeight, this);
		this.textLayout = new TextLayoutHelper(this, ColourProperties.INSTANCE);
	}

	@Override
	protected void init() {
		super.init();

		int maxLedgerWidth = (this.width - this.imageWidth) / 2;

		ledgerManager.setMaxWidth(maxLedgerWidth);
		ledgerManager.clear();

		window.setSize(this.width, this.height);
		window.init(leftPos, topPos);

		addLedgers();
	}

	@Override
	public void containerTick() {
		super.containerTick();
		window.updateClient();
	}

	@Override
	public void render(
			GuiGraphics graphics,
			int mouseX,
			int mouseY,
			float partialTick) {
		textLayout.setGraphics(graphics);

		window.setMousePosition(mouseX, mouseY);

		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	protected abstract void addLedgers();

	protected final void addErrorLedger(IErrorSource errorSource) {
		ledgerManager.add(errorSource);
	}

	protected final void addErrorLedger(IErrorLogicSource errorSource) {
		ledgerManager.add(errorSource.getErrorLogic());
	}

	protected final void addClimateLedger(IClimatised climatised) {
		ledgerManager.add(new ClimateLedger(ledgerManager, climatised));
	}

	protected final void addPowerLedger(EnergyManager energyManager) {
		if (Config.enableEnergyStat) {
			ledgerManager.add(new PowerLedger(ledgerManager, energyManager));
		}
	}

	protected final void addHintLedger(String hintsKey) {
		if (Config.enableHints) {
			List<String> hints = Config.hints.get(hintsKey);
			addHintLedger(hints);
		}
	}

	protected final void addHintLedger(List<String> hints) {
		if (Config.enableHints && !hints.isEmpty()) {
			ledgerManager.add(new HintLedger(ledgerManager, hints));
		}
	}

	protected final void addOwnerLedger(IOwnedTile ownedTile) {
		ledgerManager.add(new OwnerLedger(ledgerManager, ownedTile));
	}

	@Override
	public void onClose() {
		super.onClose();
		ledgerManager.onGuiClosed();
	}

	public ColourProperties getFontColor() {
		return ColourProperties.INSTANCE;
	}

	public Font getFontRenderer() {
		return font;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
		boolean handled = super.mouseClicked(mouseX, mouseY, mouseButton);

		ledgerManager.handleMouseClicked((int) mouseX, (int) mouseY, mouseButton);
		widgetManager.handleMouseClicked((int) mouseX, (int) mouseY, mouseButton);

		IGuiElement origin = window.getMousedOverElement() == null
				? window
						: window.getMousedOverElement();

		window.postEvent(new GuiEvent.DownEvent(
				origin, (int) mouseX, (int) mouseY, mouseButton),
				GuiEventDestination.ALL);

		return handled;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
		if (widgetManager.handleMouseRelease(
				(int) mouseX, (int) mouseY, mouseButton)) {
			return true;
		}

		IGuiElement origin = window.getMousedOverElement() == null
				? window
						: window.getMousedOverElement();

		window.postEvent(new GuiEvent.UpEvent(
				origin, (int) mouseX, (int) mouseY, mouseButton),
				GuiEventDestination.ALL);

		return super.mouseReleased(mouseX, mouseY, mouseButton);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == 256
				|| (minecraft != null
				&& minecraft.options.keyInventory.matches(keyCode, scanCode)
				&& window.getFocusedElement() == null)) {
			if (minecraft != null && minecraft.player != null) {
				minecraft.player.closeContainer();
			}
			return true;
		}

		IGuiElement origin = window.getFocusedElement() == null
				? window
						: window.getFocusedElement();

		window.postEvent(new GuiEvent.KeyEvent(
				origin, (char) 0, keyCode), GuiEventDestination.ALL);

		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Nullable
	public FluidStack getFluidStackAtPosition(int mouseX, int mouseY) {
		for (Widget widget : widgetManager.getWidgets()) {
			if (widget instanceof TankWidget
					&& widget.isMouseOver(mouseX - leftPos, mouseY - topPos)) {
				TankWidget tankWidget = (TankWidget) widget;
				IFluidTank tank = tankWidget.getTank();

				if (tank != null) {
					return tank.getFluid();
				}
			}
		}

		return null;
	}

	@Nullable
	protected Slot getSlotAtPosition(int mouseX, int mouseY) {
		for (Slot slot : menu.slots) {
			if (isMouseOverSlot(slot, mouseX, mouseY)) {
				return slot;
			}
		}

		return null;
	}

	private boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY) {
		return mouseX >= leftPos + slot.x
				&& mouseY >= topPos + slot.y
				&& mouseX < leftPos + slot.x + 16
				&& mouseY < topPos + slot.y + 16;
	}


	@Override
	protected void renderLabels(
			GuiGraphics graphics,
			int mouseX,
			int mouseY
			) {
		graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, titleLabelY, 0x404040, false);
		ledgerManager.drawTooltips(graphics, mouseX, mouseY);

		if (minecraft != null
				&& minecraft.player != null
				&& minecraft.player.containerMenu.getCarried().isEmpty()) {

			GuiUtil.drawToolTips(
					graphics,
					this,
					widgetManager.getWidgets(),
					mouseX,
					mouseY
					);

			GuiUtil.drawToolTips(
					graphics,
					this,
					menu.slots,
					mouseX,
					mouseY
					);

			window.drawTooltip(graphics, mouseX, mouseY);
		}
	}


	@Override
	protected void renderBg(
			GuiGraphics graphics,
			float partialTick,
			int mouseX,
			int mouseY) {
		graphics.blit(
				textureFile,
				leftPos,
				topPos,
				0,
				0,
				imageWidth,
				imageHeight);

		widgetManager.updateWidgets(mouseX - leftPos, mouseY - topPos);

		graphics.pose().pushPose();
		graphics.pose().translate(leftPos, topPos, 0.0F);
		drawWidgets(graphics);
		graphics.pose().popPose();

		window.draw(mouseX, mouseY);
	}

	protected void drawWidgets(GuiGraphics graphics) {
		ledgerManager.drawLedgers(graphics);
		widgetManager.drawWidgets(graphics);
	}

	protected void bindTexture(ResourceLocation texturePath) {
		if (minecraft != null) {
			minecraft.getTextureManager().getTexture(texturePath);
		}
	}

	public void setZLevel(float level) {
		// GuiGraphics manages rendering depth in modern Minecraft.
	}

	@Override
	public int getSizeX() {
		return imageWidth;
	}

	@Override
	public int getSizeY() {
		return imageHeight;
	}

	@Override
	public int getGuiLeft() {
		return leftPos;
	}

	@Override
	public int getGuiTop() {
		return topPos;
	}

	@Override
	public Minecraft getMC() {
		return minecraft;
	}

	public void drawGradientRect(
			int left,
			int top,
			int right,
			int bottom,
			int startColor,
			int endColor) {
		// Use GuiGraphics.fillGradient from callers that need this operation.
	}

	public List<Rectangle> getExtraGuiAreas() {
		return ledgerManager.getLedgerAreas();
	}

	public TextLayoutHelper getTextLayout() {
		return textLayout;
	}

	public C getContainer() {
		return container;
	}

}
