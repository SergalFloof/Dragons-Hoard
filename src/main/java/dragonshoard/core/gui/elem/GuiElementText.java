
package dragonshoard.core.gui.elem;

import dragonshoard.core.expression.node.value.NodeConstantDouble;
import dragonshoard.core.expression.node.value.NodeConstantObject;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class GuiElementText extends GuiElementSimple {

    public boolean dropShadow = false;
    public boolean foreground = false;
    public boolean centered = false;

    private final Supplier<String> text;
    private final IntSupplier colour;
    private final DoubleSupplier scale;

    public GuiElementText(
            BuildCraftGui gui,
            IGuiPosition parent,
            Supplier<String> text,
            IntSupplier colour
    ) {
        this(gui, parent, text, colour, NodeConstantDouble.ONE);
    }

    public GuiElementText(
            BuildCraftGui gui,
            IGuiPosition parent,
            Supplier<String> text,
            IntSupplier colour,
            DoubleSupplier scale
    ) {
        super(gui, GuiRectangle.ZERO.offset(parent));
        this.text = text;
        this.colour = colour;
        this.scale = scale;
    }

    public GuiElementText(
            BuildCraftGui gui,
            IGuiPosition parent,
            Supplier<String> text,
            int colour
    ) {
        this(gui, parent, text, () -> colour);
    }

    public GuiElementText(
            BuildCraftGui gui,
            IGuiPosition parent,
            String text,
            int colour
    ) {
        this(
                gui,
                parent,
                new NodeConstantObject(String.class, text),
                () -> colour
        );
    }

    public GuiElementText setDropShadow(boolean value) {
        this.dropShadow = value;
        return this;
    }

    public GuiElementText setForeground(boolean value) {
        this.foreground = value;
        return this;
    }

    public GuiElementText setCentered(boolean centered) {
        this.centered = centered;
        return this;
    }

    @Override
    public double getWidth() {
        Font font = Minecraft.getInstance().font;
        return font.width(text.get()) * scale.getAsDouble();
    }

    @Override
    public double getHeight() {
        return Minecraft.getInstance().font.lineHeight * scale.getAsDouble();
    }

    @Override
    public void drawBackground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        if (!foreground) {
            draw(graphics);
        }
    }

    @Override
    public void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        if (foreground) {
            draw(graphics);
        }
    }

    private void draw(GuiGraphics graphics) {
        String value = text.get();
        if (value == null || value.isEmpty()) {
            return;
        }

        float textScale = (float) scale.getAsDouble();
        if (textScale == 0.0F) {
            return;
        }

        Font font = Minecraft.getInstance().font;

        graphics.pose().pushPose();
        graphics.pose().translate(getX(), getY(), 0);
        graphics.pose().scale(textScale, textScale, 1.0F);

        int x = centered ? -font.width(value) / 2 : 0;

        graphics.drawString(
                font,
                value,
                x,
                0,
                colour.getAsInt(),
                dropShadow
        );

        graphics.pose().popPose();
    }

    @Override
    public String getDebugInfo(List<String> info) {
        info.add("text = " + text);
        return super.getDebugInfo(info);
    }
}
