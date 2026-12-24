package buildcraft.lib.gui.json;

import dragonshoard.api.core.render.ISprite;
import buildcraft.lib.client.sprite.SpriteAtlas;
import net.minecraft.client.Minecraft;

public class SpriteDelegate
  implements ISprite
{
  public ISprite delegate;

  public SpriteDelegate(ISprite delegate) {
    this.delegate = delegate;
  }

  public SpriteDelegate() {
    this((ISprite)new SpriteAtlas(Minecraft.func_71410_x().func_147117_R().func_174944_f()));
  }

  public void bindTexture() {
    if (this.delegate != null) {
      this.delegate.bindTexture();
    }
  }

  public double getInterpU(double u) {
    return (this.delegate == null) ? 0.0D : this.delegate.getInterpU(u);
  }

  public double getInterpV(double v) {
    return (this.delegate == null) ? 0.0D : this.delegate.getInterpV(v);
  }
}
