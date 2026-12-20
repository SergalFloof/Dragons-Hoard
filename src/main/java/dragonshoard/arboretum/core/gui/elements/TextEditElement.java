
package dragonshoard.arboretum.core.gui.elements;

import java.util.function.Predicate;

import dragonshoard.arboretum.api.gui.IValueElement;
import dragonshoard.arboretum.api.gui.IWindowElement;
import dragonshoard.arboretum.api.gui.events.ElementEvent;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.api.gui.events.GuiEventDestination;
import dragonshoard.arboretum.api.gui.events.TextEditEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextEditElement extends GuiElement implements IValueElement<String> {

    private final EditBox field;

    public TextEditElement(int xPos, int yPos, int width, int height) {
        super(xPos, yPos, width, height);

        field = new EditBox(
                Minecraft.getInstance().font,
                0,
                0,
                width,
                height,
                Component.empty()
        );
        field.setBordered(false);

        addSelfEventHandler(GuiEvent.KeyEvent.class, event -> {
            String oldText = field.getValue();

            field.keyPressed(event.getKey(), 0, 0);
            field.charTyped(event.getCharacter(), 0);

            if (!field.getValue().equals(oldText)) {
                postEvent(
                        new TextEditEvent(this, field.getValue(), oldText),
                        GuiEventDestination.ALL
                );
            }
        });

        addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
            IWindowElement windowElement = getWindow();

            field.mouseClicked(
                    windowElement.getRelativeMouseX(this),
                    windowElement.getRelativeMouseY(this),
                    event.getButton()
            );
        });

        addSelfEventHandler(ElementEvent.GainFocus.class, event ->
                field.setFocused(true));

        addSelfEventHandler(ElementEvent.LoseFocus.class, event ->
                field.setFocused(false));
    }

    public TextEditElement setMaxLength(int maxLength) {
        field.setMaxLength(maxLength);
        return this;
    }

    public TextEditElement setValidator(Predicate<String> validator) {
        field.setFilter(validator);
        return this;
    }

    @Override
    public String getValue() {
        return field.getValue();
    }

    @Override
    public void setValue(String value) {
        if (!field.getValue().equals(value)) {
            field.setValue(value);
        }
    }

    @Override
    public void drawElement(int mouseX, int mouseY) {
        // Rendering is handled by the GuiGraphics overload.
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        field.render(graphics, mouseX, mouseY, 0.0F);
    }

    @Override
    public boolean canFocus() {
        return true;
    }

    @Override
    public boolean canMouseOver() {
        return true;
    }
}
