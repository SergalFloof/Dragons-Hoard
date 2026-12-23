package buildcraft.lib.gui.pos;

import java.util.function.DoubleSupplier;

public interface IGuiPosition
{
  double getX();

  double getY();

  default IGuiPosition offset(DoubleSupplier x, DoubleSupplier y) {
    if (x instanceof buildcraft.lib.expression.api.IConstantNode && y instanceof buildcraft.lib.expression.api.IConstantNode) {
      return offset(x.getAsDouble(), y.getAsDouble());
    }
    return offset(new PositionCallable(x, y));
  }

  default IGuiPosition offset(double x, DoubleSupplier y) {
    if (y instanceof buildcraft.lib.expression.api.IConstantNode) {
      return offset(x, y.getAsDouble());
    }
    return offset(new PositionCallable(x, y));
  }

  default IGuiPosition offset(DoubleSupplier x, double y) {
    if (x instanceof buildcraft.lib.expression.api.IConstantNode) {
      return offset(x.getAsDouble(), y);
    }
    return offset(new PositionCallable(x, y));
  }

  default IGuiPosition offset(double x, double y) {
    return PositionOffset.createOffset(this, x, y);
  }

  default IGuiPosition offset(IGuiPosition by) {
    return new PositionAdded(this, by);
  }

  static IGuiPosition create(DoubleSupplier x, DoubleSupplier y) {
    if (x instanceof buildcraft.lib.expression.api.IConstantNode && y instanceof buildcraft.lib.expression.api.IConstantNode) {
      return new PositionAbsolute(x.getAsDouble(), y.getAsDouble());
    }
    return new PositionCallable(x, y);
  }
}
