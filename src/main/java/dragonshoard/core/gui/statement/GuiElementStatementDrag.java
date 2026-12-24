
package dragonshoard.core.gui.statement;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IGuiSlot;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.IMenuElement;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.help.ElementHelpInfo.HelpPosition;
import dragonshoard.core.util.data.IReference;

import net.minecraft.client.gui.GuiGraphics;

public class GuiElementStatementDrag implements IMenuElement {

    public final BuildCraftGui gui;

    private boolean isDragging;

    @Nullable
    private IGuiSlot dragging;

    public GuiElementStatementDrag(BuildCraftGui gui) {
        this.gui = gui;
    }

    public void startDragging(@Nullable IGuiSlot slot) {
        isDragging = true;
        dragging = slot;
        gui.currentMenu = this;
    }

    @Override
    public double getX() {
        return 0;
    }

    @Override
    public double getY() {
        return 0;
    }

    @Override
    public double getWidth() {
        return 0;
    }

    @Override
    public double getHeight() {
        return 0;
    }

    @Override
    public void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        if (!isDragging) {
            return;
        }

        boolean canPlace = false;

        List<IGuiElement> elements = gui.getElementsAt(
                gui.mouse.getX(),
                gui.mouse.getY()
        );

        for (IGuiElement element : elements) {
            if (element instanceof IReference<?> reference
                    && checkCanSet(reference, dragging)) {
                canPlace = true;
                break;
            }
        }

        double x = gui.mouse.getX() - 9;
        double y = gui.mouse.getY() - 9;

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 1000);

        if (dragging instanceof IStatementParameter parameter) {
        	ParameterRenderer.draw(graphics, parameter, x, y);
        } else {
            GuiIcon background = GuiElementStatement.SLOT_COLOUR;
            background.drawAt(graphics, x, y);

            if (dragging != null) {
                ISprite sprite = dragging.getSprite();

                if (sprite != null) {
                    GuiIcon.drawAt(
                            graphics,
                            sprite,
                            x + 1,
                            y + 1,
                            16,
                            16
                    );
                }
            }
        }

        if (!canPlace) {
            graphics.fill(
                    (int) x,
                    (int) y,
                    (int) x + 18,
                    (int) y + 18,
                    0x66FF7777
            );
        }

        graphics.pose().popPose();
    }

    private static <T> boolean checkCanSet(
            IReference<T> reference,
            Object value
    ) {
        if (value == null) {
            return reference.canSet(null);
        }

        T converted = reference.convertToType(value);

        return converted != null && reference.canSet(converted);
    }

    @Override
    public void onMouseClicked(int button) {
        if (button != 1) {
            return;
        }

        for (IGuiElement element : gui.getElementsAt(
                gui.mouse.getX(),
                gui.mouse.getY()
        )) {
            if (element instanceof IReference<?> reference) {
                Object value = reference.get();

                if (value == null || value instanceof IGuiSlot) {
                    startDragging((IGuiSlot) value);
                    break;
                }
            }
        }
    }

    @Override
    public void onMouseReleased(int button) {
        if (!isDragging) {
            return;
        }

        for (IGuiElement element : gui.getElementsAt(
                gui.mouse.getX(),
                gui.mouse.getY()
        )) {
            if (element instanceof IReference<?> reference) {
                reference.setIfCan(dragging);
            }
        }

        isDragging = false;
        dragging = null;

        if (gui.currentMenu == this) {
            gui.currentMenu = null;
        }
    }

    @Override
    public boolean shouldFullyOverride() {
        return false;
    }

	@Override
	public void addToolTips(List<ToolTip> tooltips) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addHelpElements(List<HelpPosition> elements) {
		// TODO Auto-generated method stub
		
	}
}
