package buildcraft.lib.gui.elem;

import dragonshoard.core.expression.api.IExpressionNode;
import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.GuiElementSimple;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;
import net.minecraft.inventory.Slot;

public class GuiElementSlotMover
  extends GuiElementSimple
{
  public final IExpressionNode.INodeBoolean visible;
  public final Slot toMove;

  public GuiElementSlotMover(BuildCraftGui gui, IGuiPosition pos, IExpressionNode.INodeBoolean visible, Slot toMove) {
    super(gui, IGuiArea.create(pos, 18.0D, 18.0D));
    this.visible = visible;
    this.toMove = toMove;
  }

  public void drawBackground(float partialTicks) {
    if (this.visible.evaluate()) {
      this.toMove.field_75223_e = 1 + (int)Math.round(getX());
      this.toMove.field_75221_f = 1 + (int)Math.round(getY());
    } else {
      this.toMove.field_75223_e = -10000;
      this.toMove.field_75221_f = -10000;
    }
  }
}
