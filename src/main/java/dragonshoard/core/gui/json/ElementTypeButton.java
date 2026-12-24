package dragonshoard.core.gui.json;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.GuiSpriteScaled;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.button.GuiButtonDrawable;
import dragonshoard.core.gui.button.IButtonBehaviour;
import dragonshoard.core.gui.button.IButtonClickEventListener;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.util.SpriteUtil;
import net.minecraft.resources.ResourceLocation;


public class ElementTypeButton
  extends ElementType {
  public static final String NAME = "buildcraftlib:button";
  public static final ElementTypeButton INSTANCE = new ElementTypeButton();

  private ElementTypeButton() {
    super("buildcraftlib:button");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    String buttonId;
    FunctionContext ctx = createContext(json);

    inheritProperty(json, "area[0]", "pos[0]");
    inheritProperty(json, "area[1]", "pos[1]");
    inheritProperty(json, "area[2]", "size[0]");
    inheritProperty(json, "area[3]", "size[1]");

    inheritProperty(json, "size[0]", "modes.enabled[2]");
    inheritProperty(json, "size[1]", "modes.enabled[3]");
    inheritProperty(json, "sprite", "modes.enabled.sprite");
    inheritProperty(json, "texture", "modes.enabled.texture");

    inheritProperty(json, "size[0]", "modes.disabled[2]");
    inheritProperty(json, "size[1]", "modes.disabled[3]");
    inheritProperty(json, "sprite", "modes.disabled.sprite");
    inheritProperty(json, "texture", "modes.disabled.texture");

    inheritProperty(json, "size[0]", "modes.active[2]");
    inheritProperty(json, "size[1]", "modes.active[3]");
    inheritProperty(json, "sprite", "modes.active.sprite");
    inheritProperty(json, "texture", "modes.active.texture");

    inheritProperty(json, "size[0]", "modes.hovered[2]");
    inheritProperty(json, "size[1]", "modes.hovered[3]");
    inheritProperty(json, "sprite", "modes.hovered.sprite");
    inheritProperty(json, "texture", "modes.hovered.texture");

    inheritProperty(json, "size[0]", "modes.active_hovered[2]");
    inheritProperty(json, "size[1]", "modes.active_hovered[3]");
    inheritProperty(json, "sprite", "modes.active_hovered.sprite");
    inheritProperty(json, "texture", "modes.active_hovered.texture");

    int posX = resolveEquationInt(json, "pos[0]", ctx);
    int posY = resolveEquationInt(json, "pos[1]", ctx);
    int sizeX = resolveEquationInt(json, "size[0]", ctx);
    int sizeY = resolveEquationInt(json, "size[1]", ctx);

    if (json.properties.containsKey("button")) {
      buttonId = json.properties.get("button");
    } else {
      buttonId = resolveEquation(json, "button_expression", ctx);
    }

    ISimpleDrawable drEnabled = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.enabled");
    GuiRectangle rect = new GuiRectangle(posX, posY, sizeX, sizeY);
    GuiButtonDrawable.Builder buttonBuilder = new GuiButtonDrawable.Builder((IGuiArea)rect, drEnabled);

    buttonBuilder.active = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.active");
    buttonBuilder.hovered = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.hovered");
    buttonBuilder.activeHovered = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.active_hovered");
    buttonBuilder.disabled = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.disabled");
    buttonBuilder.disabledActive = resolveDrawable(ctx, info, json, gui, sizeX, sizeY, "modes.active_disabled");
    GuiButtonDrawable button = new GuiButtonDrawable(gui, json.name, parent, buttonBuilder);
    IButtonBehaviour behaviour = (IButtonBehaviour)gui.properties.get(buttonId, IButtonBehaviour.class);
    if (behaviour != null) {
      button.setBehaviour(behaviour);
    }
    Boolean current = (Boolean)gui.properties.get(buttonId, Boolean.class);
    if (current != null) {
      button.setActive(current.booleanValue());
    }
    IButtonClickEventListener listener = (IButtonClickEventListener)gui.properties.get(buttonId, IButtonClickEventListener.class);
    if (listener == null) {
      BCLog.logger.warn("[lib.gui.json] Unknown button id '" + buttonId + "'");
    } else {
      button.registerListener(listener);
    }
    return (IGuiElement)button;
  }

  private static ISimpleDrawable resolveDrawable(
	        FunctionContext ctx,
	        JsonGuiInfo guiInfo,
	        JsonGuiElement json,
	        BuildCraftJsonGui gui,
	        int sizeX,
	        int sizeY,
	        String key
	) {
	    double[] uvs = new double[4];

	    for (int i = 0; i < 4; i++) {
	        uvs[i] = resolveEquationDouble(
	                json,
	                key + "[" + i + "]",
	                ctx
	        );
	    }

	    ElementType.SrcTexture texture =
	            resolveTexture(guiInfo, json, key);

	    ISprite sprite = gui.properties.get(
	            texture.origin,
	            ISprite.class
	    );

	    if (sprite == null) {
	        ResourceLocation location =
	                SpriteUtil.transformLocation(
	                        new ResourceLocation(texture.origin)
	                );

	        sprite = new SpriteRaw(
	                location,
	                0.0D,
	                0.0D,
	                1.0D,
	                1.0D
	        );
	    }

	    double scale = texture.texSize;

	    final ISprite baseSprite = sprite;

	    ISprite croppedSprite = new ISprite() {
	        @Override
	        public void bindTexture() {
	            baseSprite.bindTexture();
	        }

	        @Override
	        public double getInterpU(double u) {
	            return baseSprite.getInterpU(
	                    (uvs[0] + u * uvs[2]) / scale
	            );
	        }

	        @Override
	        public double getInterpV(double v) {
	            return baseSprite.getInterpV(
	                    (uvs[1] + v * uvs[3]) / scale
	            );
	        }
	    };

	    return new GuiSpriteScaled(
	            croppedSprite,
	            sizeX,
	            sizeY
	    );
	}
}
