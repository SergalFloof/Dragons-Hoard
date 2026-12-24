package buildcraft.lib.gui.elem;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.GuiElementSimple;
import buildcraft.lib.gui.ISimpleDrawable;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;

public class GuiElementDrawable
  extends GuiElementSimple
{
  private final ISimpleDrawable drawable;
  private final IExpressionNode.INodeBoolean visible;
  private final boolean foreground;

  public GuiElementDrawable(BuildCraftGui gui, IGuiArea element, ISimpleDrawable drawable, boolean foreground) {
    this(gui, element, drawable, foreground, (IExpressionNode.INodeBoolean)NodeConstantBoolean.TRUE);
  }

  public GuiElementDrawable(BuildCraftGui gui, IGuiArea element, ISimpleDrawable drawable, boolean foreground, IExpressionNode.INodeBoolean visible) {
    super(gui, element);
    this.drawable = drawable;
    this.visible = visible;
    this.foreground = foreground;
  }

  public void drawBackground(float partialTicks) {
    if (!this.foreground) {
      draw();
    }
  }

  public void drawForeground(float partialTicks) {
    if (this.foreground) {
      draw();
    }
  }

  private void draw() {
    if (this.visible.evaluate())
      this.drawable.drawAt((IGuiPosition)this);
  }
}
