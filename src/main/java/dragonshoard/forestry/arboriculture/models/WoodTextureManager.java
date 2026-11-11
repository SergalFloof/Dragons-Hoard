
package dragonshoard.forestry.arboriculture.models;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.arboriculture.models.WoodTexture.SimpleTexture;
import dragonshoard.forestry.arboriculture.models.WoodTexture.TextureMap;
import dragonshoard.forestry.core.utils.Log;

@OnlyIn(Dist.CLIENT)
public class WoodTextureManager {

    protected static final Map<String, WoodTexture> WOOD_TEXTURES = new HashMap<>();

    public static final String KIND_KEY = "kind";
    public static final String LOCATION = "/assets/forestry/textures/wood_textures.json";

    public static void parseFile() {
        try (InputStream stream = WoodTextureManager.class.getResourceAsStream(LOCATION)) {
            if (stream == null) {
                return;
            }

            try (JsonReader reader = new JsonReader(
                    new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))) {

                JsonElement json = JsonParser.parseReader(reader);

                if (json.isJsonObject()) {
                    JsonObject jsonObject = json.getAsJsonObject();

                    for (Entry<String, JsonElement> jsonEntry : jsonObject.entrySet()) {
                        JsonElement element = jsonEntry.getValue();

                        if (element.isJsonObject()) {
                            addSingleTexture(jsonEntry.getKey(), element.getAsJsonObject());
                        } else if (element.isJsonArray()) {
                            addTextureMap(jsonEntry.getKey(), element.getAsJsonArray());
                        }
                    }
                }
            }
        } catch (IOException e) {
            Log.error("Error finding wood textures.", e);
        }
    }

    private static void addSingleTexture(String key, JsonObject object) {
        WOOD_TEXTURES.put(key, createSimpleTexture(object));
    }

    private static void addTextureMap(String key, JsonArray jsonArray) {
        ImmutableMap.Builder<String, SimpleTexture> textures = ImmutableMap.builder();

        for (JsonElement elementEntry : jsonArray) {
            if (elementEntry.isJsonObject()) {
                JsonObject object = elementEntry.getAsJsonObject();
                String kind = getKind(object);

                if (kind != null) {
                    textures.put(kind, createSimpleTexture(object));
                }
            }
        }

        WOOD_TEXTURES.put(key, new TextureMap(textures.build()));
    }

    @Nullable
    private static String getKind(JsonObject object) {
        if (!object.has(KIND_KEY)) {
            return null;
        }

        JsonElement element = object.get(KIND_KEY);

        if (!element.isJsonPrimitive()) {
            return null;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();

        if (!primitive.isString()) {
            return null;
        }

        return primitive.getAsString();
    }

    private static SimpleTexture createSimpleTexture(JsonObject object) {
        ImmutableMap.Builder<String, String> locations = ImmutableMap.builder();

        for (Entry<String, JsonElement> entry : object.entrySet()) {
            JsonElement element = entry.getValue();

            if (element.isJsonPrimitive()) {
                JsonPrimitive primitive = element.getAsJsonPrimitive();

                if (primitive.isString()) {
                    locations.put(entry.getKey(), primitive.getAsString());
                }
            }
        }

        return new SimpleTexture(locations.build());
    }

    @Nullable
    private static WoodTexture getKindTexture(WoodBlockKind blockKind) {
        return WOOD_TEXTURES.get(blockKind.getName());
    }

    @Nullable
    private static WoodTexture getTexture(IWoodType woodType) {
        return WOOD_TEXTURES.get(woodType.getSerializedName().toLowerCase(Locale.ENGLISH));
    }

    public static ImmutableMap<String, String> getTextures(IWoodType woodType, WoodBlockKind blockKind) {
        String kindName = blockKind.getName();

        WoodTexture kindTexture = getKindTexture(blockKind);
        WoodTexture woodTexture = getTexture(woodType);

        Map<String, String> locations = new HashMap<>();

        if (kindTexture instanceof SimpleTexture simpleTexture) {
            locations.putAll(simpleTexture.getLocations(kindName));
        }

        if (woodTexture != null) {
            locations.putAll(woodTexture.getLocations(kindName));
        }

        ImmutableMap.Builder<String, String> texturesBuilder = ImmutableMap.builder();

        for (Entry<String, String> location : locations.entrySet()) {
            String texture = location.getValue();

            switch (texture) {
                case "plank":
                    texture = woodType.getPlankTexture();
                    break;

                case "bark":
                    texture = woodType.getBarkTexture();
                    break;

                case "heart":
                    texture = woodType.getHeartTexture();
                    break;

                case "doorUp":
                    texture = woodType.getDoorUpperTexture();
                    break;

                case "doorLow":
                    texture = woodType.getDoorLowerTexture();
                    break;

                default:
                    texture = texture.replace(
                            "%woodType",
                            woodType.getSerializedName().toLowerCase(Locale.ENGLISH)
                    );
                    break;
            }

            texturesBuilder.put(location.getKey(), texture);
        }

        return texturesBuilder.build();
    }
}
