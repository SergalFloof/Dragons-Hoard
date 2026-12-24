
package dragonshoard.core.gui.json;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.gui.GuiSpriteScaled;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.elem.GuiElementDrawable;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.pos.PositionAbsolute;
import dragonshoard.core.util.SpriteUtil;

import net.minecraft.resources.ResourceLocation;

public class ElementTypeSprite extends ElementType {

    public static final String NAME = "buildcraftlib:drawable";
    public static final ElementTypeSprite INSTANCE = new ElementTypeSprite();

    private ElementTypeSprite() {
        super(NAME);
    }

    @Override
    public IGuiElement deserialize0(
            BuildCraftJsonGui gui,
            IGuiPosition parent,
            JsonGuiInfo info,
            JsonGuiElement json) {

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

        IGuiArea srcArea = resolveArea(
                json,
                "source.area",
                PositionAbsolute.ORIGIN,
                ctx
        );

        IExpressionNode.INodeBoolean visible =
                getEquationBool(json, "visible", ctx, true);

        boolean foreground =
                resolveEquationBool(json, "foreground", ctx, false);

        ElementType.SrcTexture texture =
                resolveTexture(info, json, "source");

        String origin = texture.origin;
        int texSize = texture.texSize;

        boolean hasSourceArea =
                json.properties.containsKey("source.area[2]")
                || json.properties.containsKey("source.area[3]")
                || json.properties.containsKey("source.area");

        if (!hasSourceArea) {
            srcArea = new GuiRectangle(texSize, texSize);
        }

        ISprite sprite = gui.properties.get(origin, ISprite.class);

        if (sprite == null) {
            ResourceLocation location =
                    SpriteUtil.transformLocation(
                            new ResourceLocation(origin)
                    );

            sprite = new SpriteRaw(
                    location,
                    0.0D,
                    0.0D,
                    1.0D,
                    1.0D
            );
        }

        ISprite croppedSprite = createSubSprite(
                sprite,
                srcArea,
                texSize
        );

        GuiSpriteScaled drawable = new GuiSpriteScaled(
                croppedSprite,
                area.offsetToOrigin()
        );

        return new GuiElementDrawable(
                gui,
                area,
                (ISimpleDrawable) drawable,
                foreground,
                visible
        );
    }

    private static ISprite createSubSprite(
            ISprite parent,
            IGuiArea sourceArea,
            double textureSize) {

        return new ISprite() {

            @Override
            public void bindTexture() {
                parent.bindTexture();
            }

            @Override
            public double getInterpU(double u) {
                double sourceU =
                        (sourceArea.getX() + u * sourceArea.getWidth())
                        / textureSize;

                return parent.getInterpU(sourceU);
            }

            @Override
            public double getInterpV(double v) {
                double sourceV =
                        (sourceArea.getY() + v * sourceArea.getHeight())
                        / textureSize;

                return parent.getInterpV(sourceV);
            }
        };
    }
}
