package buildcraft.lib.gui.button;

import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.pos.GuiRectangle;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.misc.GuiUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Deprecated
public class GuiImageButton
  extends GuiAbstractButton
{
  private final int u;
  private final int v;
  private final int baseU;
  private final int baseV;
  private final ResourceLocation texture;

  public GuiImageButton(BuildCraftGui gui, int id, int x, int y, int size, ResourceLocation texture, int u, int v) {
    this(gui, id, x, y, size, texture, 0, 0, u, v);
  }

  public GuiImageButton(BuildCraftGui gui, int id, int x, int y, int size, ResourceLocation texture, int baseU, int baseV, int u, int v) {
    super(gui, "" + id, (IGuiArea)new GuiRectangle(x, y, size, size));
    this.u = u;
    this.v = v;
    this.baseU = baseU;
    this.baseV = baseV;
    this.texture = texture;
  }

  public void drawBackground(float partialTicks) {
    if (!this.visible) {
      return;
    }

    this.gui.mc.field_71446_o.func_110577_a(this.texture);

    GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
    GlStateManager.func_179141_d();
    GlStateManager.func_179084_k();

    int buttonState = getButtonState();

    GuiUtil.drawTexturedModalRect(getX(), getY(), this.baseU + buttonState * getWidth(), this.baseV, getWidth(), getHeight());
    GuiUtil.drawTexturedModalRect(getX() + 1.0D, getY() + 1.0D, this.u, this.v, getWidth() - 2.0D, getHeight() - 2.0D);
  }

  private int getButtonState() {
    if (!this.enabled) {
      return 0;
    }

    if (isMouseOver()) {
      if (!this.active) {
        return 2;
      }
      return 4;
    }

    if (!this.active) {
      return 1;
    }
    return 3;
  }
}
