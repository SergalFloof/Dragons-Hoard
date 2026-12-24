
package dragonshoard.core.gui.json;

import dragonshoard.core.client.model.ResourceLoaderContext;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.json.JsonVariableObject;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.resources.ResourceLocation;

public class JsonGuiInfo extends JsonVariableObject {

    public final String sizeX;
    public final String sizeY;
    public final String defaultTexture;

    public final Map<String, JsonGuiElement> types = new HashMap<>();
    public final List<JsonGuiElement> elements = new ArrayList<>();

    public JsonGuiInfo(
            JsonObject json,
            FunctionContext fnCtx,
            ResourceLoaderContext loadHistory
    ) {
        if (json.has("values")) {
            putVariables(json.getAsJsonObject("values"), fnCtx);
        }

        if (json.has("elements_below")) {
            JsonObject jElems = json.getAsJsonObject("elements_below");

            for (Map.Entry<String, JsonElement> entry : jElems.entrySet()) {
                String name = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                JsonGuiElement elem = new JsonGuiElement(
                        obj, name, name, this.types, fnCtx
                );

                this.elements.addAll(elem.iterate(fnCtx));
            }
        }

        if (json.has("parent")) {
            String parent = json.get("parent").getAsString();
            ResourceLocation location =
                    new ResourceLocation(parent + ".json");

            try (InputStreamReader reader =
                         loadHistory.startLoading(location)) {

                JsonObject obj = new Gson().fromJson(
                        reader, JsonObject.class
                );

                JsonGuiInfo info = new JsonGuiInfo(
                        obj, fnCtx, loadHistory
                );

                this.types.putAll(info.types);
                this.elements.addAll(info.elements);
                this.variables.putAll(info.variables);

            } catch (Exception e) {
                throw new JsonSyntaxException(
                        "Failed to load parent " + parent, e
                );
            } finally {
                loadHistory.finishLoading();
            }
        }

        if (json.has("variables")) {
            putVariables(json.getAsJsonObject("variables"), fnCtx);
        }

        if (json.has("size")) {
            JsonElement size = json.get("size");

            if (!size.isJsonArray() || size.getAsJsonArray().size() < 2) {
                throw new JsonSyntaxException(
                        "Expected size as an array with two values!"
                );
            }

            this.sizeX = size.getAsJsonArray().get(0).getAsString();
            this.sizeY = size.getAsJsonArray().get(1).getAsString();
        } else {
            throw new JsonSyntaxException(
                    "Expected size as an array!"
            );
        }

        this.defaultTexture = json.has("texture")
                && !json.get("texture").isJsonNull()
                ? json.get("texture").getAsString()
                : null;

        if (json.has("types")) {
            JsonObject jTypes = json.getAsJsonObject("types");

            for (Map.Entry<String, JsonElement> entry : jTypes.entrySet()) {
                String name = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                this.types.put(
                        name,
                        new JsonGuiElement(
                                obj, name, name, this.types, fnCtx
                        )
                );
            }
        }

        if (json.has("elements")) {
            JsonObject jElems = json.getAsJsonObject("elements");

            for (Map.Entry<String, JsonElement> entry : jElems.entrySet()) {
                String name = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                JsonGuiElement elem = new JsonGuiElement(
                        obj, name, name, this.types, fnCtx
                );

                this.elements.addAll(elem.iterate(fnCtx));
            }
        }

        finaliseVariables();
    }

    public void printOut(Consumer<String> logger) {
        logger.accept(
                "size = [ " + this.sizeX + ", " + this.sizeY + " ]"
        );

        logger.accept("defaultTexture = " + this.defaultTexture);
        logger.accept("types:");

        Consumer<String> log2 = s -> logger.accept("  " + s);

        for (JsonGuiElement elem : this.types.values()) {
            elem.printOut(log2);
        }

        logger.accept("elements:");

        for (JsonGuiElement elem : this.elements) {
            elem.printOut(log2);
        }
    }
}
