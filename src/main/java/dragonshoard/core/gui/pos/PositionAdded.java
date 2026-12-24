package dragonshoard.core.gui.pos;

public class PositionAdded
  implements IGuiPosition
{
  private final IGuiPosition a;
  private final IGuiPosition b;

  public PositionAdded(IGuiPosition a, IGuiPosition b) {
    this.a = a;
    this.b = b;
  }

  public double getX() {
    return this.a.getX() + this.b.getX();
  }

  public double getY() {
    return this.a.getY() + this.b.getY();
  }
}
