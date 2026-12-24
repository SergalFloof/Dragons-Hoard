
package dragonshoard.core.gui.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.json.JsonVariableObject;

import net.minecraft.util.GsonHelper;

public class JsonGuiElement extends JsonVariableObject {

    public final String name;
    public final String fullName;

    public final Map<String, String> properties = new LinkedHashMap<>();

    @Nullable
    public final JsonGuiIterator iterator;

    public final FunctionContext context;
    public final JsonObject json;

    private final Map<String, JsonGuiElement> types;

    private JsonGuiElement(
            String name,
            String fullName,
            FunctionContext context,
            JsonObject json,
            JsonGuiIterator.ResolvedIterator iter
    ) {
        this.name = name;
        this.fullName = fullName;
        this.context = new FunctionContext(fullName, context);

        iter.putProperties(context, this.properties);

        this.json = json;
        this.iterator = null;
        this.types = new LinkedHashMap<>();

        if (json.has("variables") && json.get("variables").isJsonObject()) {
            putVariables(json.getAsJsonObject("variables"), this.context);
        }

        finaliseVariables();
    }

    public JsonGuiElement(
            JsonObject json,
            String name,
            String fullName,
            Map<String, JsonGuiElement> typeLookup,
            FunctionContext context
    ) {
        try {
            this.json = json;
            this.name = name;
            this.fullName = fullName;
            this.context = new FunctionContext(fullName, context);
            this.types = typeLookup;

            String type = GsonHelper.getAsString(json, "type", null);

            if (type != null) {
                JsonGuiElement parent = typeLookup.get(type);

                if (parent != null) {
                    this.properties.putAll(parent.properties);
                }
            }

            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                String key = entry.getKey();

                if ("type".equals(key) && this.properties.containsKey("type")) {
                    continue;
                }

                putProperties(key, entry.getValue());
            }

            if (json.has("iterator")) {
                this.iterator = new JsonGuiIterator(json.get("iterator"));
            } else {
                this.iterator = null;

                if (json.has("variables") && json.get("variables").isJsonObject()) {
                    putVariables(json.getAsJsonObject("variables"), this.context);
                }
            }

            finaliseVariables();

        } catch (JsonSyntaxException exception) {
            throw new JsonSyntaxException(
                    "Failed to read element " + name,
                    exception
            );
        }
    }

    private void putProperties(String key, JsonElement value) {
        if (value.isJsonPrimitive()) {
            this.properties.put(key, value.getAsString());

        } else if (value.isJsonArray()) {
            JsonArray array = value.getAsJsonArray();

            for (int i = 0; i < array.size(); i++) {
                putProperties(key + "[" + i + "]", array.get(i));
            }

        } else if (value.isJsonObject()) {
            JsonObject sub = value.getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : sub.entrySet()) {
                putProperties(
                        key + "." + entry.getKey(),
                        entry.getValue()
                );
            }

        } else if (value.isJsonNull()) {
            this.properties.put(key, "null");
        }
    }

    public List<JsonGuiElement> iterate(FunctionContext fnCtx) {
        List<JsonGuiElement> list = new ArrayList<>();

        if (this.iterator == null) {
            list.add(this);
        } else {
        	JsonGuiIterator.ResolvedIterator resolvedIterator =
        	        this.iterator.new ResolvedIterator(fnCtx);

            if (resolvedIterator.start()) {
                do {
                    JsonGuiElement element = new JsonGuiElement(
                            this.name,
                            this.fullName,
                            this.context,
                            this.json,
                            resolvedIterator
                    );

                    element.types.putAll(this.types);
                    element.properties.putAll(this.properties);

                    list.add(element);

                } while (!resolvedIterator.iterate());
            }
        }

        return list;
    }

    public List<JsonGuiElement> getChildren(String subName) {
        JsonElement childElement = this.json.get(subName);

        if (childElement == null || !childElement.isJsonObject()) {
            return List.of();
        }

        JsonObject childObject = childElement.getAsJsonObject();
        List<JsonGuiElement> list = new ArrayList<>();

        for (Map.Entry<String, JsonElement> entry : childObject.entrySet()) {
            list.add(getChildElement(entry.getKey(), entry.getValue()));
        }

        return list;
    }

    public JsonGuiElement getChildElement(
            String childName,
            JsonElement element
    ) {
        if (!element.isJsonObject()) {
            throw new JsonSyntaxException(
                    "Expected an object, got " + element
            );
        }

        JsonObject childObject = element.getAsJsonObject();

        return new JsonGuiElement(
                childObject,
                childName,
                this.fullName + "." + childName,
                this.types,
                this.context
        );
    }

    @Override
    public String toString() {
        return "JsonGuiElement[ " + this.properties + " ]";
    }

    public void printOut(Consumer<String> logger) {
        Consumer<String> indentedLogger =
                value -> logger.accept("  " + value);

        logger.accept(this.name + ":");

        for (String key : this.properties.keySet()) {
            indentedLogger.accept(
                    key + " = " + this.properties.get(key)
            );
        }
    }
}
