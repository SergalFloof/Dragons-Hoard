package dragonshoard.core.gui;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;

public class GuiSpriteScaled
  implements ISimpleDrawable
{
  public final ISprite sprite;
  public final IGuiArea area;

  public GuiSpriteScaled(ISprite sprite, IGuiArea area) {
    this.sprite = sprite;
    this.area = area;
  }

  public GuiSpriteScaled(ISprite sprite, double width, double height) {
    this(sprite, (IGuiArea)new GuiRectangle(width, height));
  }

  public void drawAt(double x, double y) {
    x += this.area.getX();
    y += this.area.getY();
    double x2 = x + this.area.getWidth();
    double y2 = y + this.area.getHeight();
    GuiIcon.draw(this.sprite, x, y, x2, y2);
  }
}
