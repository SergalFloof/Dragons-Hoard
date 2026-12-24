package dragonshoard.core.gui.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.gui.GuiStack;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.elem.GuiElementDrawable;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ElementTypeDrawnStack extends ElementType {

    public static final String NAME = "buildcraftlib:drawable/stack";
    public static final ElementTypeDrawnStack INSTANCE =
            new ElementTypeDrawnStack();

    private ElementTypeDrawnStack() {
        super(NAME);
    }

    @Override
    protected IGuiElement deserialize0(
            BuildCraftJsonGui gui,
            IGuiPosition parent,
            JsonGuiInfo info,
            JsonGuiElement json
    ) {
        FunctionContext ctx = createContext(json);
        IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);

        IExpressionNode.INodeBoolean visible =
                getEquationBool(json, "visible", ctx, true);

        boolean foreground =
                resolveEquationBool(json, "foreground", ctx, false);

        JsonElement idElement = json.json.get("id");

        if (idElement == null || !idElement.isJsonPrimitive()) {
            throw new JsonSyntaxException(
                    "Expected an item id for " + json.fullName
            );
        }

        ResourceLocation itemId =
                ResourceLocation.tryParse(idElement.getAsString());

        if (itemId == null) {
            throw new JsonSyntaxException(
                    "Invalid item id for " + json.fullName
            );
        }

        Item item = BuiltInRegistries.ITEM.getOptional(itemId)
                .orElseThrow(() -> new JsonSyntaxException(
                        "Unknown item '" + itemId + "' for " + json.fullName
                ));

        int meta = resolveEquationInt(json, "meta", ctx);

        ItemStack stack = new ItemStack(item, 1);

        if (meta > 0 && item.canBeDepleted()) {
            stack.setDamageValue(meta);
        }

        GuiStack guiStack = new GuiStack(stack);
        IGuiArea area = IGuiArea.create(pos, 16.0D, 16.0D);

        return new GuiElementDrawable(
                gui,
                area,
                (ISimpleDrawable) guiStack,
                foreground,
                visible
        );
    }
}