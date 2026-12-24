package buildcraft.lib.gui.ledger;

import dragonshoard.api.core.render.ISprite;
import buildcraft.lib.BCLibSprites;
import buildcraft.lib.client.sprite.SpriteNineSliced;
import dragonshoard.core.expression.api.IVariableNode;
import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.IContainingElement;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.IInteractionElement;
import buildcraft.lib.gui.ISimpleDrawable;
import buildcraft.lib.gui.elem.GuiElementDrawable;
import buildcraft.lib.gui.elem.GuiElementText;
import buildcraft.lib.gui.elem.ToolTip;
import buildcraft.lib.gui.help.ElementHelpInfo;
import buildcraft.lib.gui.pos.GuiRectangle;
import buildcraft.lib.gui.pos.IGuiPosition;
import buildcraft.lib.misc.GuiUtil;
import buildcraft.lib.misc.RenderUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;

public class Ledger_Neptune
  implements IInteractionElement, IContainingElement
{
  public static final ISprite SPRITE_EXP_NEG = BCLibSprites.LEDGER_LEFT;
  public static final ISprite SPRITE_EXP_POS = BCLibSprites.LEDGER_RIGHT;

  public static final SpriteNineSliced SPRITE_SPLIT_NEG = new SpriteNineSliced(SPRITE_EXP_NEG, 4, 4, 12, 12, 16);
  public static final SpriteNineSliced SPRITE_SPLIT_POS = new SpriteNineSliced(SPRITE_EXP_POS, 4, 4, 12, 12, 16);

  public static final int LEDGER_CHANGE_DIFF = 2;

  public static final int LEDGER_GAP = 4;

  public static final int CLOSED_WIDTH = 22;

  public static final int CLOSED_HEIGHT = 24;

  public final BuildCraftGui gui;
  public final int colour;
  public final boolean expandPositive;
  public final IGuiPosition positionLedgerStart;
  public final IGuiPosition positionLedgerIconStart;
  public final IGuiPosition positionLedgerInnerStart;
  protected double maxWidth = 96.0D, maxHeight = 48.0D;

  protected double currentWidth = 22.0D;
  protected double currentHeight = 24.0D;
  protected double lastWidth = this.currentWidth;
  protected double lastHeight = this.currentHeight;
  protected double interpWidth = this.lastWidth;
  protected double interpHeight = this.lastHeight;

  protected final List<IGuiElement> closedElements = new ArrayList<>();
  protected final List<IGuiElement> openElements = new ArrayList<>();

  protected IGuiPosition positionAppending;
  protected String title = "unknown";

  private int currentDifference = 0;

  @Nullable
  private IVariableNode.IVariableNodeBoolean isOpenProperty;

  public Ledger_Neptune(BuildCraftGui gui, int colour, boolean expandPositive) {
    this.gui = gui;
    this.colour = colour;
    this.expandPositive = expandPositive;
    if (expandPositive) {
      this.positionLedgerStart = gui.lowerRightLedgerPos;
      gui.lowerRightLedgerPos = getPosition(-1, 1).offset(0.0D, 5.0D);
      this.positionLedgerIconStart = this.positionLedgerStart.offset(2.0D, 4.0D);
    } else {
      this.positionLedgerStart = gui.lowerLeftLedgerPos.offset(() -> -getWidth(), 0.0D);
      gui.lowerLeftLedgerPos = getPosition(1, 1).offset(0.0D, 5.0D);
      this.positionLedgerIconStart = this.positionLedgerStart.offset(4.0D, 4.0D);
    }
    this.positionLedgerInnerStart = this.positionLedgerIconStart.offset(20.0D, 0.0D);
    this.positionAppending = this.positionLedgerInnerStart.offset(0.0D, 3.0D);

    GuiRectangle iconRect = new GuiRectangle(0.0D, 0.0D, 16.0D, 16.0D);
    ISimpleDrawable drawable = this::drawIcon;
    this.closedElements.add(new GuiElementDrawable(gui, iconRect.offset(this.positionLedgerIconStart), drawable, false));
    appendText(this::getTitle, this::getTitleColour).setDropShadow(true);
    calculateMaxSize();
  }

  protected GuiElementText appendText(String text, int colour) {
    return appendText(() -> text, colour);
  }

  protected GuiElementText appendText(Supplier<String> text, int colour) {
    return appendText(text, () -> colour);
  }

  protected GuiElementText appendText(Supplier<String> text, IntSupplier colour) {
    return append(new GuiElementText(this.gui, this.positionAppending, text, colour));
  }

  protected <T extends IGuiElement> T append(T element) {
    this.openElements.add((IGuiElement)element);
    this.positionAppending = this.positionAppending.offset(() -> 0.0D, () -> 3.0D + element.getHeight());
    return element;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setOpenProperty(IVariableNode.IVariableNodeBoolean prop) {
    this.isOpenProperty = prop;

    this.currentDifference = 1;
    this.lastWidth = this.currentWidth = this.maxWidth;
    this.lastHeight = this.currentHeight = this.maxHeight;

    this.currentDifference = -1;
    this.lastWidth = this.currentWidth = 22.0D;
    this.lastHeight = this.currentHeight = 24.0D;
  }

  public void calculateSizes() {
    calculateMaxSize();
    if (this.isOpenProperty != null) {
      setOpenProperty(this.isOpenProperty);
    }
  }

  public void calculateMaxSize() {
    double w = 22.0D;
    double h = 24.0D;

    for (IGuiElement element : this.openElements) {
      w = Math.max(w, element.getEndX());
      h = Math.max(h, element.getEndY());
    }
    w -= getX();
    h -= getY();

    this.maxWidth = w + 8.0D;
    this.maxHeight = h + 8.0D;
  }

  public void tick() {
    this.lastWidth = this.currentWidth;
    this.lastHeight = this.currentHeight;

    double targetWidth = this.currentWidth;
    double targetHeight = this.currentHeight;
    if (this.currentDifference == 1) {
      targetWidth = this.maxWidth;
      targetHeight = this.maxHeight;
    } else if (this.currentDifference == -1) {
      targetWidth = 22.0D;
      targetHeight = 24.0D;
    } else {
      return;
    }

    double maxDiff = Math.max(this.maxWidth - 22.0D, this.maxHeight - 24.0D);
    double ldgDiff = MathHelper.func_151237_a(maxDiff / 5.0D, 1.0D, 15.0D);

    if (this.currentWidth < targetWidth) {
      this.currentWidth += ldgDiff;
      if (this.currentWidth > targetWidth) {
        this.currentWidth = targetWidth;
      }
    } else if (this.currentWidth > targetWidth) {
      this.currentWidth -= ldgDiff;
      if (this.currentWidth < targetWidth) {
        this.currentWidth = targetWidth;
      }
    }

    if (this.currentHeight < targetHeight) {
      this.currentHeight += ldgDiff;
      if (this.currentHeight > targetHeight) {
        this.currentHeight = targetHeight;
      }
    } else if (this.currentHeight > targetHeight) {
      this.currentHeight -= ldgDiff;
      if (this.currentHeight < targetHeight) {
        this.currentHeight = targetHeight;
      }
    }
  }

  private static double interp(double past, double current, float partialTicks) {
    if (past == current) {
      return current;
    }
    if (partialTicks <= 0.0F) {
      return past;
    }
    if (partialTicks >= 1.0F) {
      return current;
    }
    return past * (1.0F - partialTicks) + current * partialTicks;
  }

  @Deprecated
  public GuiRectangle getEnclosingRectangle() {
    return asImmutable();
  }

  public final boolean shouldDrawOpen() {
    return (this.currentWidth > 22.0D || this.currentHeight > 24.0D);
  }

  public List<IGuiElement> getChildElements() {
    return this.openElements;
  }

  public IGuiPosition getChildElementPosition() {
    return this.positionLedgerInnerStart;
  }

  public List<IGuiElement> getClosedElements() {
    return this.closedElements;
  }
  public void drawBackground(float partialTicks) {
    SpriteNineSliced split;
    IGuiPosition pos2;
    double startX = getX();
    double startY = getY();

    this.interpWidth = interp(this.lastWidth, this.currentWidth, partialTicks);
    this.interpHeight = interp(this.lastHeight, this.currentHeight, partialTicks);

    if (this.expandPositive) {
      split = SPRITE_SPLIT_POS;
    } else {
      split = SPRITE_SPLIT_NEG;
    }

    RenderUtil.setGLColorFromIntPlusAlpha(this.colour);
    split.draw(startX, startY, this.interpWidth, this.interpHeight);
    GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);

    if (this.expandPositive) {
      pos2 = this.positionLedgerIconStart;
    } else {
      pos2 = this.positionLedgerIconStart;
    }

    try (GuiUtil.AutoGlScissor a = GuiUtil.scissor(pos2.getX(), pos2.getY(), this.interpWidth - 4.0D, this.interpHeight - 8.0D)) {

      for (IGuiElement element : this.closedElements) {
        element.drawBackground(partialTicks);
      }
      if (shouldDrawOpen()) {
        for (IGuiElement element : this.openElements) {
          element.drawBackground(partialTicks);
        }
      }
    }
  }

  public void drawForeground(float partialTicks) {
    double scissorX = this.positionLedgerIconStart.getX();
    double scissorY = this.positionLedgerIconStart.getY();
    double scissorWidth = this.interpWidth - 8.0D;
    double scissorHeight = this.interpHeight - 8.0D;
    try (GuiUtil.AutoGlScissor a = GuiUtil.scissor(scissorX, scissorY, scissorWidth, scissorHeight)) {

      for (IGuiElement element : this.closedElements) {
        element.drawForeground(partialTicks);
      }
      if (shouldDrawOpen()) {
        for (IGuiElement element : this.openElements) {
          element.drawForeground(partialTicks);
        }
      }
    }
  }

  public void onMouseClicked(int button) {
    boolean childClicked = false;
    for (IGuiElement elem : this.openElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseClicked(button);
        childClicked |= elem.contains((IGuiPosition)this.gui.mouse);
      }
    }
    for (IGuiElement elem : this.closedElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseClicked(button);
        childClicked |= elem.contains((IGuiPosition)this.gui.mouse);
      }
    }
    if (!childClicked && contains((IGuiPosition)this.gui.mouse)) {
      boolean nowOpen = false;
      if (this.currentDifference == 1) {
        this.currentDifference = -1;
      } else {
        this.currentDifference = 1;
        nowOpen = true;
      }
      if (this.isOpenProperty != null) {
        this.isOpenProperty.set(nowOpen);
      }
    }
  }

  public void onMouseDragged(int button, long ticksSinceClick) {
    for (IGuiElement elem : this.openElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseDragged(button, ticksSinceClick);
      }
    }
    for (IGuiElement elem : this.closedElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseDragged(button, ticksSinceClick);
      }
    }
  }

  public void onMouseReleased(int button) {
    for (IGuiElement elem : this.openElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseReleased(button);
      }
    }
    for (IGuiElement elem : this.closedElements) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseReleased(button);
      }
    }
  }

  protected void drawIcon(double x, double y) {}

  public double getX() {
    return this.positionLedgerStart.getX();
  }

  public double getY() {
    return this.positionLedgerStart.getY();
  }

  public double getWidth() {
    float partialTicks = this.gui.getLastPartialTicks();
    if (this.lastWidth == this.currentWidth) return this.currentWidth;
    if (partialTicks <= 0.0F) return this.lastWidth;
    if (partialTicks >= 1.0F) return this.currentWidth;
    return this.lastWidth * (1.0F - partialTicks) + this.currentWidth * partialTicks;
  }

  public double getHeight() {
    float partialTicks = this.gui.getLastPartialTicks();
    if (this.lastHeight == this.currentHeight) return this.currentHeight;
    if (partialTicks <= 0.0F) return this.lastHeight;
    if (partialTicks >= 1.0F) return this.currentHeight;
    return this.lastHeight * (1.0F - partialTicks) + this.currentHeight * partialTicks;
  }

  public String getTitle() {
    return I18n.func_135052_a(this.title, new Object[0]);
  }

  public int getTitleColour() {
    return -1980113;
  }

  public void addToolTips(List<ToolTip> tooltips) {
    for (IGuiElement element : this.closedElements) {
      element.addToolTips(tooltips);
    }
    if (shouldDrawOpen()) {
      for (IGuiElement element : this.openElements) {
        element.addToolTips(tooltips);
      }
    }
    if ((this.currentWidth != this.maxWidth || this.currentHeight != this.maxHeight) &&
      contains((IGuiPosition)this.gui.mouse)) {
      tooltips.add(new ToolTip(new String[] { getTitle() }));
    }
  }

  public void addHelpElements(List<ElementHelpInfo.HelpPosition> elements) {
    for (IGuiElement element : this.closedElements) {
      element.addHelpElements(elements);
    }
    if (this.currentWidth == this.maxWidth && this.currentHeight == this.maxHeight)
      for (IGuiElement element : this.openElements)
        element.addHelpElements(elements);
  }
}
