
package dragonshoard.core.gui.json;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.client.model.ResourceLoaderContext;
import dragonshoard.core.expression.DefaultContexts;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeVariableDouble;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IContainingElement;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.util.collect.TypedKeyMap;
import dragonshoard.core.util.data.ModelVariableData;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.InputStreamReader;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

public class BuildCraftJsonGui extends BuildCraftGui {

    public final ResourceLocation jsonGuiDefinition;

    public final TypedKeyMap<String, Object> properties = TypedKeyMap.createHierachy();

    public final FunctionContext context = DefaultContexts.createWithAll();

    final ModelVariableData varData = new ModelVariableData();

    private final NodeVariableDouble time;

    private int timeOpen;
    private int sizeX;
    private int sizeY;

    public BuildCraftJsonGui(Screen gui, ResourceLocation jsonGuiDefinition) {
        super(gui);

        this.context.putConstant("gui.mouse", IGuiPosition.class, this.mouse);
        this.context.putConstant("gui.area", IGuiArea.class, this.rootElement);
        this.context.putConstant("gui.pos", IGuiPosition.class, this.rootElement);

        this.time = this.context.putVariableDouble("time");
        this.jsonGuiDefinition = jsonGuiDefinition;
    }

    public BuildCraftJsonGui(Screen gui, IGuiArea rootElement, ResourceLocation jsonGuiDefinition) {
        super(gui, rootElement);

        this.context.putConstant("gui.mouse", IGuiPosition.class, this.mouse);
        this.context.putConstant("gui.area", IGuiArea.class, this.rootElement);
        this.context.putConstant("gui.pos", IGuiPosition.class, this.rootElement);

        this.time = this.context.putVariableDouble("time");
        this.jsonGuiDefinition = jsonGuiDefinition;
    }

    public final void load() {
        ResourceLoaderContext loadHistory = new ResourceLoaderContext();

        try (InputStreamReader reader = loadHistory.startLoading(this.jsonGuiDefinition)) {
            JsonObject obj = new Gson().fromJson(reader, JsonObject.class);

            JsonGuiInfo info = new JsonGuiInfo(obj, this.context, loadHistory);

            this.sizeX = (int) GenericExpressionCompiler
                    .compileExpressionLong(info.sizeX, this.context)
                    .evaluate();

            this.sizeY = (int) GenericExpressionCompiler
                    .compileExpressionLong(info.sizeY, this.context)
                    .evaluate();

            this.varData.setNodes(info.createTickableNodes());

            for (JsonGuiElement elem : info.elements) {
                String typeName = elem.properties.get("type");
                ElementType type = JsonGuiTypeRegistry.TYPES.get(typeName);

                if (type == null) {
                    BCLog.logger.warn("Unknown type " + typeName);
                    continue;
                }

                IGuiElement element = type.deserialize(
                        this,
                        (IGuiPosition) this.rootElement,
                        info,
                        elem
                );

                String parent = elem.properties.get("parent");

                IContainingElement parentElement = this.properties.get(
                        "custom." + parent,
                        IContainingElement.class
                );

                this.properties.put("custom." + elem.name, element);

                if (parentElement == null) {
                    this.shownElements.add(element);
                    continue;
                }

                parentElement.getChildElements().add(element);
                parentElement.calculateSizes();
            }

        } catch (InvalidExpressionException exception) {
            throw new JsonSyntaxException(
                    "Failed to resolve the size of " + this.jsonGuiDefinition,
                    exception
            );
        } catch (IOException exception) {
            throw new Error(exception);
        }

        loadHistory.finishLoading();
    }

    public int getSizeX() {
        return this.sizeX;
    }

    public int getSizeY() {
        return this.sizeY;
    }

    @Override
    public void tick() {
        super.tick();

        this.timeOpen++;
        this.varData.tick();
    }

    @Override
    public void drawBackgroundLayer(
            GuiGraphics graphics,
            float partialTicks,
            int mouseX,
            int mouseY,
            Runnable backgroundRenderer
    ) {
        this.time.value = this.timeOpen + partialTicks;
        this.varData.refresh();

        super.drawBackgroundLayer(
                graphics,
                partialTicks,
                mouseX,
                mouseY,
                backgroundRenderer
        );
    }
}
