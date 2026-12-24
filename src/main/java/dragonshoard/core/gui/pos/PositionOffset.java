package dragonshoard.core.gui.pos;

public class PositionOffset
  implements IGuiPosition
{
  public final IGuiPosition parent;
  public final double xOffset;
  public final double yOffset;

  private PositionOffset(IGuiPosition parent, double xOffset, double yOffset) {
    this.parent = parent;
    this.xOffset = xOffset;
    this.yOffset = yOffset;
  }

  public static IGuiPosition createOffset(IGuiPosition from, double x, double y) {
    if (from == null)
      return new PositionAbsolute(x, y);
    if (from instanceof PositionOffset) {
      PositionOffset parent = (PositionOffset)from;
      double oX = x + parent.xOffset;
      double oY = y + parent.yOffset;
      return parent.parent.offset(oX, oY);
    }
    return new PositionOffset(from, x, y);
  }

  public double getX() {
    return this.parent.getX() + this.xOffset;
  }

  public double getY() {
    return this.parent.getY() + this.yOffset;
  }

  public IGuiPosition offset(double x, double y) {
    return new PositionOffset(this.parent, x + this.xOffset, y + this.yOffset);
  }

  @Override
  public IGuiPosition offset(IGuiPosition by) {
      if (by instanceof PositionOffset other) {
          return new PositionOffset(
                  this.parent.offset(other.parent),
                  this.xOffset + other.xOffset,
                  this.yOffset + other.yOffset
          );
      }

      return IGuiPosition.super.offset(by);
  }
}
