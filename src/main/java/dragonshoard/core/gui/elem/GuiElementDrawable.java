
package dragonshoard.core.gui.elem;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.client.gui.GuiGraphics;

public class GuiElementDrawable extends GuiElementSimple {

    private final ISimpleDrawable drawable;
    private final IExpressionNode.INodeBoolean visible;
    private final boolean foreground;

    public GuiElementDrawable(
            BuildCraftGui gui,
            IGuiArea element,
            ISimpleDrawable drawable,
            boolean foreground
    ) {
        this(
                gui,
                element,
                drawable,
                foreground,
                NodeConstantBoolean.TRUE
        );
    }

    public GuiElementDrawable(
            BuildCraftGui gui,
            IGuiArea element,
            ISimpleDrawable drawable,
            boolean foreground,
            IExpressionNode.INodeBoolean visible
    ) {
        super(gui, element);
        this.drawable = drawable;
        this.visible = visible;
        this.foreground = foreground;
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
        if (visible.evaluate()) {
            drawable.drawAt((IGuiPosition) this);
        }
    }
}
