package dragonshoard.core.gui.button;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.elem.GuiElementText;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;


@OnlyIn(Dist.CLIENT)
public abstract class GuiAbstractButton
        extends GuiElementSimple
        implements IButtonClickEventTrigger, IInteractionElement {

    private final List<IButtonClickEventListener> listeners = new ArrayList<>();

    public final String id;

    public boolean active;

    private IButtonBehaviour behaviour = IButtonBehaviour.DEFAULT;

    public boolean enabled = true;
    public boolean visible = true;

    private ToolTip toolTip;

    public GuiAbstractButton(BuildCraftGui gui, String id, IGuiArea area) {
        super(gui, area);
        this.id = id;
    }

    public GuiElementText createTextElement(String text) {
        return createTextElement(() -> text);
    }

    public GuiElementText createTextElement(Supplier<String> text) {
        Font font = Minecraft.getInstance().font;

        DoubleSupplier x = () -> -font.width(text.get()) / 2.0D;
        DoubleSupplier y = () -> -font.lineHeight / 2.0D;

        IGuiPosition position = getCenter().offset(x, y);

        return new GuiElementText(
            this.gui,
            position,
            text,
            this::getColourForText
        );
    }

    public int getColourForText() {
        if (!this.enabled) {
            return 10526880;
        }

        if (isMouseOver()) {
            return 16777120;
        }

        return 14737632;
    }

    public boolean isActive() {
        return this.active;
    }

    public final void activate() {
        setActive(true);
    }

    public final void deActivate() {
        setActive(false);
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isMouseOver() {
        return contains(this.gui.mouse);
    }

    protected int getHoverState(boolean mouseOver) {
        if (!this.enabled) {
            return 0;
        }

        return mouseOver
            ? (this.active ? 2 : 4)
            : (this.active ? 1 : 3);
    }

    public void setBehaviour(IButtonBehaviour behaviour) {
        this.behaviour = behaviour;
    }

    public void setToolTip(ToolTip tips) {
        this.toolTip = tips;
    }

    public void addToolTips(List<ToolTip> tooltips) {
        if (this.visible && this.toolTip != null && isMouseOver()) {
            tooltips.add(this.toolTip);
        }
    }

    @Override
    public void notifyButtonClicked(int button) {
        for (IButtonClickEventListener listener : this.listeners) {
            listener.handleButtonClick(this, button);
        }
    }

    public void registerListener(IButtonClickEventListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IButtonClickEventListener listener) {
        this.listeners.remove(listener);
    }

    public boolean isButtonActive() {
        return this.active;
    }

    @Override
    public void onMouseClicked(int button) {
        if (contains(this.gui.mouse)) {
            this.behaviour.mousePressed(this, button);
        }
    }

    @Override
    public void onMouseReleased(int button) {
        this.behaviour.mouseReleased(this, button);
    }
}