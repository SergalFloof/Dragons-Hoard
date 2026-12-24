package dragonshoard.core.gui.pos;

import java.util.Arrays;

public final class PositionAbsolute
  implements IGuiPosition
{
  public static final PositionAbsolute ORIGIN = new PositionAbsolute(0.0D, 0.0D);
  private final double x;
  private final double y;

  public PositionAbsolute(double x, double y) {
    this.x = x;
    this.y = y;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public IGuiPosition offset(double xOffset, double yOffset) {
    return new PositionAbsolute(xOffset + this.x, yOffset + this.y);
  }

  public IGuiPosition offset(IGuiPosition by) {
    return by.offset(this.x, this.y);
  }

  public int hashCode() {
    return Arrays.hashCode(new double[] { this.x, this.y });
  }

  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null) return false;
    if (obj.getClass() != getClass()) {
      return false;
    }
    PositionAbsolute other = (PositionAbsolute)obj;
    return (this.x == other.x && this.y == other.y);
  }

  public String toString() {
    return "{ " + this.x + ", " + this.y + " }";
  }
}
