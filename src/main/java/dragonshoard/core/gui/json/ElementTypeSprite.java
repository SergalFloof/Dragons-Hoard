package buildcraft.lib.gui.json;

import dragonshoard.api.core.render.ISprite;
import buildcraft.lib.client.sprite.SpriteRaw;
import buildcraft.lib.client.sprite.SubSpriteChanging;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import buildcraft.lib.gui.GuiSpriteScaled;
import buildcraft.lib.gui.IGuiElement;
import buildcraft.lib.gui.ISimpleDrawable;
import buildcraft.lib.gui.elem.GuiElementDrawable;
import buildcraft.lib.gui.pos.GuiRectangle;
import buildcraft.lib.gui.pos.IGuiArea;
import buildcraft.lib.gui.pos.IGuiPosition;
import buildcraft.lib.gui.pos.PositionAbsolute;
import buildcraft.lib.misc.GuiUtil;
import buildcraft.lib.misc.SpriteUtil;
import net.minecraft.util.ResourceLocation;

public class ElementTypeSprite
  extends ElementType
{
  public static final String NAME = "buildcraftlib:drawable";
  public static final ElementTypeSprite INSTANCE = new ElementTypeSprite();

  private ElementTypeSprite() {
    super("buildcraftlib:drawable"); } public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    GuiRectangle guiRectangle;
    SpriteRaw spriteRaw;
    ISprite iSprite1;
    SubSpriteChanging subSpriteChanging;
    FunctionContext ctx = createContext(json);
    inheritProperty(json, "pos[0]", "area[0]");
    inheritProperty(json, "pos[1]", "area[1]");
    inheritProperty(json, "size[0]", "area[2]");
    inheritProperty(json, "size[1]", "area[3]");

    inheritProperty(json, "source.pos[0]", "source.area[0]");
    inheritProperty(json, "source.pos[1]", "source.area[1]");
    inheritProperty(json, "source.size[0]", "source.area[2]");
    inheritProperty(json, "source.size[1]", "source.area[3]");

    inheritProperty(json, "area", "source.area");
    inheritProperty(json, "area[0]", "source.area[0]");
    inheritProperty(json, "area[1]", "source.area[1]");
    inheritProperty(json, "area[2]", "source.area[2]");
    inheritProperty(json, "area[3]", "source.area[3]");

    IGuiArea area = resolveArea(json, "area", parent, ctx);
    IGuiArea srcArea = resolveArea(json, "source.area", (IGuiPosition)PositionAbsolute.ORIGIN, ctx);

    IExpressionNode.INodeBoolean visible = getEquationBool(json, "visible", ctx, true);
    boolean foreground = resolveEquationBool(json, "foreground", ctx, false);

    ElementType.SrcTexture tex = resolveTexture(info, json, "source");
    String origin = tex.origin;
    int texSize = tex.texSize;

    if (!json.properties.containsKey("source.area[2]") &&
      !json.properties.containsKey("source.area[3]") &&
      !json.properties.containsKey("source.area")) {
      guiRectangle = new GuiRectangle(texSize, texSize);
    }

    ISprite sprite = (ISprite)gui.properties.get(origin, ISprite.class);

    if (sprite == null) {
      ResourceLocation loc = SpriteUtil.transformLocation(new ResourceLocation(origin));
      spriteRaw = new SpriteRaw(loc, 0.0D, 0.0D, 1.0D, 1.0D);
    }

    if (guiRectangle instanceof GuiRectangle) {
      double u = guiRectangle.getX();
      double v = guiRectangle.getY();
      double uSize = guiRectangle.getWidth();
      double vSize = guiRectangle.getHeight();
      iSprite1 = GuiUtil.subRelative((ISprite)spriteRaw, u, v, uSize, vSize, texSize);
    } else {
      GuiRectangle guiRectangle1 = guiRectangle;
      IExpressionNode.INodeDouble u = () -> a.getX() / texSize;
      IExpressionNode.INodeDouble v = () -> a.getY() / texSize;
      IExpressionNode.INodeDouble uSize = () -> a.getEndX() / texSize;
      IExpressionNode.INodeDouble vSize = () -> a.getEndY() / texSize;
      subSpriteChanging = new SubSpriteChanging(iSprite1, u, v, uSize, vSize);
    }

    GuiSpriteScaled guiSpriteScaled = new GuiSpriteScaled((ISprite)subSpriteChanging, area.offsetToOrigin());
    GuiElementDrawable element = new GuiElementDrawable(gui, area, (ISimpleDrawable)guiSpriteScaled, foreground, visible);
    return (IGuiElement)element;
  }
}
