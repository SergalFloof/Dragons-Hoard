package dragonshoard.core.gui;

import buildcraft.lib.BCLibSprites;
import dragonshoard.core.expression.api.IVariableNode;
import buildcraft.lib.gui.config.GuiConfigManager;
import buildcraft.lib.gui.elem.ToolTip;
import buildcraft.lib.gui.pos.GuiRectangle;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;
import buildcraft.lib.gui.pos.MousePosition;
import buildcraft.lib.misc.GuiUtil;
import gnu.trove.set.hash.TIntHashSet;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;

public class BuildCraftGui
{
  public static final IVariableNode.IVariableNodeBoolean isDebuggingEnabled;
  public static final IVariableNode.IVariableNodeBoolean isDebuggingShown;
  public static final GuiSpriteScaled SPRITE_DEBUG;

  static {
    ResourceLocation debugDef = new ResourceLocation("buildcraftlib", "base");
    isDebuggingShown = GuiConfigManager.getOrAddBoolean(debugDef, "debugging_is_shown", false);
    isDebuggingEnabled = GuiConfigManager.getOrAddBoolean(debugDef, "debugging_is_enabled", false);

    SPRITE_DEBUG = new GuiSpriteScaled(BCLibSprites.DEBUG, 16.0D, 16.0D);
  }
  public final Minecraft mc = Minecraft.func_71410_x();
  public final GuiScreen gui;
  public final MousePosition mouse = new MousePosition();

  public final IGuiArea screenElement;

  public final IGuiArea rootElement;

  public final List<IGuiElement> shownElements = new ArrayList<>();

  public IMenuElement currentMenu;
  public IGuiPosition lowerLeftLedgerPos;
  public IGuiPosition lowerRightLedgerPos;
  private float lastPartialTicks;

  public BuildCraftGui(GuiScreen gui, IGuiArea rootElement) {
    this.gui = gui;
    this.screenElement = GuiUtil.AREA_WHOLE_SCREEN;
    this.rootElement = rootElement;

    this.lowerLeftLedgerPos = (IGuiPosition)rootElement.offset(0.0D, 5.0D);
    this.lowerRightLedgerPos = rootElement.getPosition(1, -1).offset(0.0D, 5.0D);
  }

  public BuildCraftGui(GuiScreen gui) {
    this.gui = gui;
    this.screenElement = GuiUtil.AREA_WHOLE_SCREEN;
    this.rootElement = this.screenElement;

    this.lowerLeftLedgerPos = this.screenElement.getPosition(1, -1).offset(-5.0D, 5.0D);
    this.lowerRightLedgerPos = (IGuiPosition)this.screenElement.offset(5.0D, 5.0D);
  }

  public static IGuiArea createWindowedArea(GuiContainer gui) {
    return IGuiArea.create(gui::getGuiLeft, gui::getGuiTop, gui::getXSize, gui::getYSize);
  }

  public final float getLastPartialTicks() {
    return this.lastPartialTicks;
  }

  public void tick() {
    if (this.currentMenu != null) {
      this.currentMenu.tick();
    }
    for (IGuiElement element : this.shownElements) {
      element.tick();
    }
  }

  public List<IGuiElement> getElementsAt(double x, double y) {
    List<IGuiElement> elements = new ArrayList<>();
    IMenuElement m = this.currentMenu;
    if (m != null) {
      elements.addAll(m.getThisAndChildrenAt(x, y));
      if (m.shouldFullyOverride()) {
        return elements;
      }
    }
    for (IGuiElement elem : this.shownElements) {
      elements.addAll(elem.getThisAndChildrenAt(x, y));
    }
    return elements;
  }

  private List<ToolTip> getAllTooltips() {
    List<ToolTip> tooltips = new ArrayList<>();

    IMenuElement m = this.currentMenu;
    if (m != null) {
      m.addToolTips(tooltips);
      if (m.shouldFullyOverride()) {
        return tooltips;
      }
    }

    if (this.gui instanceof ITooltipElement) {
      ((ITooltipElement)this.gui).addToolTips(tooltips);
    }
    for (IGuiElement elem : this.shownElements) {
      elem.addToolTips(tooltips);
    }
    return tooltips;
  }

  private int drawTooltip(ToolTip tooltip, double x, double y) {
    int _x = (int)Math.round(x);
    int _y = (int)Math.round(y);
    int _w = (int)Math.round(this.screenElement.getWidth());
    int _h = (int)Math.round(this.screenElement.getHeight());
    return 4 + GuiUtil.drawHoveringText((List)tooltip, _x, _y, _w, _h, -1, this.mc.field_71466_p);
  }

  public void drawBackgroundLayer(float partialTicks, int mouseX, int mouseY, Runnable menuBackgroundRenderer) {
    partialTicks = this.mc.func_184121_ak();

    RenderHelper.func_74518_a();
    this.lastPartialTicks = partialTicks;
    this.mouse.setMousePosition(mouseX, mouseY);
    if (this.currentMenu == null || !this.currentMenu.shouldFullyOverride()) {
      menuBackgroundRenderer.run();
    }

    GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
    if (isDebuggingShown.evaluate()) {
      SPRITE_DEBUG.drawAt(0.0D, 0.0D);
      if (isDebuggingEnabled.evaluate()) {
        Gui.func_73734_a(0, 0, 16, 16, 872415231);

        if (this.rootElement != this.screenElement) {

          int w = 320;
          int h = 240;

          int sx = (int)((this.rootElement.getWidth() - w) / 2.0D);
          int sy = (int)((this.rootElement.getHeight() - h) / 2.0D);
          int ex = sx + w + 1;
          int ey = sy + h + 1;
          sx--;
          sy--;

          Gui.func_73734_a(sx, sy, ex + 1, sy + 1, -1);
          Gui.func_73734_a(sx, ey, ex + 1, ey + 1, -1);

          Gui.func_73734_a(sx, sy, sx + 1, ey + 1, -1);
          Gui.func_73734_a(ex, sy, ex + 1, ey + 1, -1);
        }
      }
    }
  }

  public void drawElementBackgrounds() {
    for (IGuiElement element : this.shownElements) {
      if (element != this.currentMenu) {
        element.drawBackground(this.lastPartialTicks);
      }
    }
  }

  public void preDrawForeground() {
    GlStateManager.func_179094_E();
    GlStateManager.func_179137_b(-this.rootElement.getX(), -this.rootElement.getY(), 0.0D);
  }

  public void postDrawForeground() {
    GlStateManager.func_179121_F();
  }

  public void drawElementForegrounds(Runnable menuBackgroundRenderer) {
    for (IGuiElement element : this.shownElements) {
      if (element != this.currentMenu) {
        element.drawForeground(this.lastPartialTicks);
      }
    }

    IMenuElement m = this.currentMenu;
    if (m != null) {
      if (m.shouldFullyOverride() && menuBackgroundRenderer != null) {
        GlStateManager.func_179097_i();
        menuBackgroundRenderer.run();
        GlStateManager.func_179126_j();
      }
      m.drawBackground(this.lastPartialTicks);
      m.drawForeground(this.lastPartialTicks);
    }

    GuiUtil.drawVerticallyAppending((IGuiPosition)this.mouse, getAllTooltips(), this::drawTooltip);

    if (isDebuggingEnabled.evaluate()) {
      int x = 6;
      int y = 18;
      List<String> info = new ArrayList<>();
      TIntHashSet xAxisFilled = new TIntHashSet();
      FontRenderer fr = this.mc.field_71466_p;
      for (IGuiElement elem : getElementsAt(this.mouse.getX(), this.mouse.getY())) {
        String name = elem.getDebugInfo(info);
        int sx = (int)elem.getX();
        int sy = (int)elem.getY();
        int ex = sx + (int)elem.getWidth() + 1;
        int ey = sy + (int)elem.getHeight() + 1;
        sx--;
        sy--;

        int colour = name.hashCode() | 0xFF000000;
        float[] hsb = Color.RGBtoHSB(colour & 0xFF, colour >> 8 & 0xFF, colour >> 16 & 0xFF, null);
        int colourDark = Color.HSBtoRGB(hsb[0], hsb[1], Math.max(hsb[2] - 0.25F, 0.0F)) | 0xFF000000;

        Gui.func_73734_a(sx, sy, ex + 1, sy + 1, colour);
        Gui.func_73734_a(sx, ey, ex + 1, ey + 1, colour);

        Gui.func_73734_a(sx, sy, sx + 1, ey + 1, colour);
        Gui.func_73734_a(ex, sy, ex + 1, ey + 1, colour);

        Gui.func_73734_a(sx - 1, sy - 1, ex + 2, sy, colourDark);
        Gui.func_73734_a(sx - 1, ey + 1, ex + 2, ey + 2, colourDark);

        Gui.func_73734_a(sx - 1, sy - 1, sx, ey + 2, colourDark);
        Gui.func_73734_a(ex + 1, sy - 1, ex + 2, ey + 2, colourDark);

        fr.func_175063_a(name, x, y, -1);

        int w = fr.func_78256_a(name) + 3;

        int mx = sx + 3 >> 2 << 2;
        for (int x2 = mx; x2 < ex; x2 += 4) {
          if (xAxisFilled.add(x2)) {
            mx = x2;

            break;
          }
        }
        GuiUtil.drawHorizontalLine(x + w, mx, y + 4, colour);
        GuiUtil.drawVerticalLine(mx, y + 4, sy, colour);
        y += fr.field_78288_b + 2;

        for (String line : info) {
          fr.func_175063_a(line, (x + 7), y, -1);
          y += fr.field_78288_b + 2;
        }
        info.clear();
      }
    }
  }

  public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
    this.mouse.setMousePosition(mouseX, mouseY);

    if (isDebuggingShown.evaluate()) {
      GuiRectangle debugRect = new GuiRectangle(0.0D, 0.0D, 16.0D, 16.0D);
      if (debugRect.contains((IGuiPosition)this.mouse)) {
        isDebuggingEnabled.set(!isDebuggingEnabled.evaluate());
      }
    }

    IMenuElement m = this.currentMenu;
    if (m != null) {
      m.onMouseClicked(mouseButton);
      if (m.shouldFullyOverride()) {
        return true;
      }
    }

    for (IGuiElement element : this.shownElements) {
      if (element instanceof IInteractionElement) {
        ((IInteractionElement)element).onMouseClicked(mouseButton);
      }
    }
    return false;
  }

  public void onMouseDragged(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
    this.mouse.setMousePosition(mouseX, mouseY);

    IMenuElement m = this.currentMenu;
    if (m != null) {
      m.onMouseDragged(clickedMouseButton, timeSinceLastClick);
      if (m.shouldFullyOverride()) {
        return;
      }
    }

    for (IGuiElement element : this.shownElements) {
      if (element instanceof IInteractionElement) {
        ((IInteractionElement)element).onMouseDragged(clickedMouseButton, timeSinceLastClick);
      }
    }
  }

  public void onMouseReleased(int mouseX, int mouseY, int state) {
    this.mouse.setMousePosition(mouseX, mouseY);

    IMenuElement m = this.currentMenu;
    if (m != null) {
      m.onMouseReleased(state);
      if (m.shouldFullyOverride()) {
        return;
      }
    }

    for (IGuiElement element : this.shownElements) {
      if (element instanceof IInteractionElement) {
        ((IInteractionElement)element).onMouseReleased(state);
      }
    }
  }

  public boolean onKeyTyped(char typedChar, int keyCode) {
    boolean action = false;
    IMenuElement m = this.currentMenu;
    if (m != null) {
      action = m.onKeyPress(typedChar, keyCode);
      if (action && m.shouldFullyOverride()) {
        return true;
      }
    }

    for (IGuiElement element : this.shownElements) {
      if (element instanceof IInteractionElement) {
        action |= ((IInteractionElement)element).onKeyPress(typedChar, keyCode);
      }
    }
    return action;
  }
}
