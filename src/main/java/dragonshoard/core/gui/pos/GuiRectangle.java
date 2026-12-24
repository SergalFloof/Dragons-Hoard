package dragonshoard.core.gui.pos;

public final class GuiRectangle
  implements IGuiArea
{
  public static final GuiRectangle ZERO = new GuiRectangle(0.0D, 0.0D, 0.0D, 0.0D);
  public final double x;
  public final double y;

  public GuiRectangle(double x, double y, double width, double height) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }
  public final double width; public final double height;
  public GuiRectangle(double width, double height) {
    this.x = 0.0D;
    this.y = 0.0D;
    this.width = width;
    this.height = height;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public double getWidth() {
    return this.width;
  }

  public double getHeight() {
    return this.height;
  }

  public GuiRectangle asImmutable() {
    return this;
  }

  public String toString() {
    return "Rectangle [x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + "]";
  }

  public IGuiArea offset(IGuiPosition by) {
    if (by instanceof PositionAbsolute) {
      return offset(by.getX(), by.getY());
    }
    return IGuiArea.super.offset(by);
  }

  public GuiRectangle offset(double dx, double dy) {
    return new GuiRectangle(this.x + dx, this.y + dy, this.width, this.height);
  }

  public GuiRectangle expand(double dX, double dY) {
    return new GuiRectangle(this.x - dX, this.y - dY, this.width + dX * 2.0D, this.height + dY * 2.0D);
  }
}
