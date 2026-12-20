package dragonshoard.arboretum.core.gui.controls;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.events.EventKey;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.events.EventTextEdit;
import dragonshoard.arboretum.core.gui.events.EventWidget;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlTextEdit extends Control implements IControlValue<String> {

    private final EditBox field;
    private String cachedValue;

    public ControlTextEdit(
            final IWidget parent,
            final int x,
            final int y,
            final int width,
            final int height
    ) {
        super(parent, x, y, width, height);

        this.cachedValue = "";

        final Font font = Minecraft.getInstance().font;

        this.field = new EditBox(font, 0, 0, 10, 10, net.minecraft.network.chat.Component.empty());
        this.field.setBordered(false);

        this.addAttribute(Attribute.CAN_FOCUS);
        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventKey.Down.class, event -> {
            this.field.keyPressed(
                    event.getKey(),
                    0,
                    0
            );

            this.field.charTyped(
                    event.getCharacter(),
                    0
            );

            final String text = this.getValue();

            if (!text.equals(this.cachedValue)) {
                this.cachedValue = text;

                this.callEvent(
                        new EventTextEdit(this, this.cachedValue)
                );

                this.onTextEdit(this.cachedValue);
            }
        });

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            final var mousePosition = this.getRelativeMousePosition();

            this.field.mouseClicked(
                    mousePosition.xPos(),
                    mousePosition.yPos(),
                    event.getButton()
            );
        });

        this.addSelfEventHandler(EventWidget.GainFocus.class, event ->
                this.field.setFocused(true)
        );

        this.addSelfEventHandler(EventWidget.LoseFocus.class, event ->
                this.field.setFocused(false)
        );
    }

    @Override
    public String getValue() {
        final String text = this.field.getValue();
        return text == null ? "" : text;
    }

    @Override
    public void setValue(final String value) {
        if (!this.getValue().equals(value)) {
            this.field.setValue(value);
            this.cachedValue = value;
        }
    }

    protected void onTextEdit(final String value) {
    }

    @Override
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.SLOT,
                this.getArea()
        );

        this.renderTextField();
    }

    protected void renderTextField() {
        this.field.setWidth(this.getWidth());
        this.field.setHeight(this.getHeight());

        this.field.setX((this.getHeight() - 8) / 2);
        this.field.setY((this.getHeight() - 8) / 2);

        final GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            this.field.render(graphics, 0, 0, 0.0F);
        }
    }
}