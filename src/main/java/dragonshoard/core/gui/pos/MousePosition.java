package dragonshoard.core.gui.pos;

public final class MousePosition
  implements IGuiPosition
{
  private double x = -10.0D, y = -10.0D;

  public void setMousePosition(double mouseX, double mouseY) {
    this.x = mouseX;
    this.y = mouseY;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public String toString() {
    return "Mouse [" + this.x + "," + this.y + "]";
  }
}
