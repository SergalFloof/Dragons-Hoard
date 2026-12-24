package dragonshoard.core.gui.elem;


import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.util.MathUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ScrollbarElement
  extends GuiElementSimple
  implements IInteractionElement
{
  private static final int HEIGHT = 14;
  private final GuiIcon background;
  private final GuiIcon scroller;
  private int pos;
  private int len;
  private boolean isClicking;

  public ScrollbarElement(BuildCraftGui gui, IGuiPosition parent, int height, GuiIcon background, GuiIcon scroller) {
    super(gui, (new GuiRectangle(0.0D, 0.0D, 6.0D, height)).offset(parent));
    this.background = background;
    this.scroller = scroller;
  }

  @Override
  public void drawBackground(GuiGraphics graphics, float partialTicks) {
      if (this.len > 0) {
          this.background.drawAt(graphics, getX(), getY());

          this.scroller.drawAt(
                  graphics,
                  getX(),
                  getY() + this.pos * (getHeight() - HEIGHT + 2.0D) / this.len
          );
      }
  }

  private void updatePositionFromMouse() {
    double h = getHeight();
    setPosition(((this.gui.mouse.getY() - getY()) * this.len + h / 2.0D) / h);
  }

  public void onMouseClicked(int button) {
    if (contains((IGuiPosition)this.gui.mouse) &&
      button == 0) {
      this.isClicking = true;
      updatePositionFromMouse();
    }
  }

  public void onMouseDragged(int button, long ticksSinceClick) {
    if (this.isClicking && button == 0) {
      updatePositionFromMouse();
    }
  }

  public void onMouseReleased(int button) {
    if (this.isClicking && button == 0) {
      updatePositionFromMouse();
      this.isClicking = false;
    }
  }

  public int getPosition() {
    return this.pos;
  }

  public void setPosition(double pos) {
    this.pos = MathUtil.clamp(pos, 0, this.len);
  }

  public void setLength(int len) {
    this.len = len;
    setPosition(this.pos);
  }
}
