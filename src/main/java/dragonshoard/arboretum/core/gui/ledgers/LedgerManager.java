
package dragonshoard.arboretum.core.gui.ledgers;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.core.config.SessionVars;
import dragonshoard.arboretum.core.errors.FakeErrorSource;
import dragonshoard.arboretum.core.gui.GuiForestry;
import dragonshoard.arboretum.core.gui.GuiUtil;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LedgerManager {
	private final List<Ledger> ledgers = new ArrayList<>();
	private final List<ErrorLedger> errorLedgers = new ArrayList<>();

	private IErrorSource errorSource;
	private int maxWidth;

	public final GuiForestry gui;

	public LedgerManager(GuiForestry gui) {
		this.gui = gui;
		this.errorSource = FakeErrorSource.instance;
	}

	public void setMaxWidth(int maxWidth) {
		this.maxWidth = maxWidth;
	}

	public void add(IErrorSource errorSource) {
		this.errorSource = errorSource;
		int maxErrorLedgerCount = (gui.getSizeY() - 10) / Ledger.minHeight;

		for (int i = 0; i < maxErrorLedgerCount; i++) {
			errorLedgers.add(new ErrorLedger(this));
		}
	}

	public void clear() {
		ledgers.clear();
	}

	public void add(Ledger ledger) {
		ledgers.add(ledger);

		if (SessionVars.getOpenedLedger() != null
				&& ledger.getClass().equals(SessionVars.getOpenedLedger())) {
			ledger.setFullyOpen();
		}
	}

	public void onGuiClosed() {
		for (Ledger ledger : ledgers) {
			ledger.onGuiClosed();
		}
	}

	/**
	 * Inserts a ledger into the next-to-last position.
	 */
	public void insert(Ledger ledger) {
		ledgers.add(ledgers.size() - 1, ledger);
	}

	@Nullable
	private Ledger getAtPosition(int mouseX, int mouseY) {
		if (!ledgers.isEmpty()) {
			int xShift = gui.getGuiLeft() + gui.getSizeX();
			int yShift = gui.getGuiTop() + 8;

			for (Ledger ledger : ledgers) {
				if (!ledger.isVisible()) {
					continue;
				}

				ledger.currentShiftX = xShift;
				ledger.currentShiftY = yShift;

				if (ledger.intersects(mouseX, mouseY)) {
					return ledger;
				}

				yShift += ledger.getHeight();
			}
		}

		int xShiftError = gui.getGuiLeft();
		int yShiftError = gui.getGuiTop() + 8;

		for (ErrorLedger errorLedger : errorLedgers) {
			if (!errorLedger.isVisible()) {
				continue;
			}

			errorLedger.currentShiftX = xShiftError - errorLedger.getWidth();
			errorLedger.currentShiftY = yShiftError;

			if (errorLedger.intersects(mouseX, mouseY)) {
				return errorLedger;
			}

			yShiftError += errorLedger.getHeight();
		}

		return null;
	}

	public List<Rectangle> getLedgerAreas() {
		List<Rectangle> areas = new ArrayList<>();

		for (Ledger ledger : ledgers) {
			if (ledger.isVisible()) {
				areas.add(ledger.getArea());
			}
		}

		return areas;
	}

	public void drawLedgers(GuiGraphics graphics) {
		int yPos = 8;

		for (Ledger ledger : ledgers) {
			ledger.update();

			if (!ledger.isVisible()) {
				continue;
			}

			ledger.setPosition(gui.getSizeX(), yPos);
			drawLedger(graphics, ledger, gui.getSizeX(), yPos);
			yPos += ledger.getHeight();
		}

		List<IErrorState> errorStates =
				new ArrayList<>(errorSource.getErrorStates());

		yPos = 8;
		int index = 0;

		for (ErrorLedger errorLedger : errorLedgers) {
			if (index >= errorStates.size()) {
				errorLedger.setState(null);
				continue;
			}

			IErrorState errorState = errorStates.get(index++);
			errorLedger.setState(errorState);
			errorLedger.update();

			if (!errorLedger.isVisible()) {
				continue;
			}

			drawLedger(
					graphics,
					errorLedger,
					-errorLedger.getWidth(),
					yPos
					);

			yPos += errorLedger.getHeight();
		}
	}


	private void drawLedger(
			GuiGraphics graphics,
			Ledger ledger,
			int x,
			int y
			) {
		if (ledger instanceof IGuiGraphicsLedger graphicsLedger) {
			graphicsLedger.draw(graphics, x, y);
		} else if (ledger instanceof ClimateLedger climateLedger) {
			climateLedger.draw(graphics, x, y);
		} else if (ledger instanceof ErrorLedger errorLedger) {
			errorLedger.draw(graphics, x, y);
		} else if (ledger instanceof HintLedger hintLedger) {
			hintLedger.draw(graphics, x, y);
		} else {
			ledger.draw(x, y);
		}
	}




	public void drawTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
		Ledger ledger = getAtPosition(mouseX, mouseY);

		if (ledger != null) {
			ToolTip toolTip = new ToolTip();
			toolTip.add(ledger.getTooltip());

			GuiUtil.drawToolTips(
					graphics,
					gui,
					null,
					toolTip,
					mouseX,
					mouseY
					);
		}
	}



	public void handleMouseClicked(int x, int y, int mouseButton) {
		if (mouseButton != 0) {
			return;
		}

		Ledger ledger = getAtPosition(x, y);

		if (ledger != null && !ledger.handleMouseClicked(x, y, mouseButton)) {
			List<? extends Ledger> toggleLedgers =
					ledgers.contains(ledger) ? ledgers : errorLedgers;

			for (Ledger other : toggleLedgers) {
				if (other != ledger && other.isOpen()) {
					other.toggleOpen();
				}
			}

			ledger.toggleOpen();
		}
	}

	public boolean hasOpenedLedger() {
		for (Ledger ledger : ledgers) {
			if (ledger.isOpen()) {
				return true;
			}
		}

		return false;
	}

	public int getMaxWidth() {
		return maxWidth;
	}
}
