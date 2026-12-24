package dragonshoard.core.gui.pos;

import java.util.function.DoubleSupplier;

public class AreaCallable implements IGuiArea {
  public final DoubleSupplier x;
  public final DoubleSupplier y;

  public AreaCallable(DoubleSupplier x, DoubleSupplier y, DoubleSupplier width, DoubleSupplier height) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }
  public final DoubleSupplier width; public final DoubleSupplier height;
  public AreaCallable(DoubleSupplier width, DoubleSupplier height) {
    this(() -> 0.0D, () -> 0.0D, width, height);
  }

  public double getX() {
    return this.x.getAsDouble();
  }

  public double getY() {
    return this.y.getAsDouble();
  }

  public double getWidth() {
    return this.width.getAsDouble();
  }

  public double getHeight() {
    return this.height.getAsDouble();
  }
}
