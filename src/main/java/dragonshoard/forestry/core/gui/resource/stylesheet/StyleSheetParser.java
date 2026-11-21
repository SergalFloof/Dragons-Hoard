package dragonshoard.forestry.core.gui.resource.stylesheet;

import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Border;
import dragonshoard.forestry.api.core.gui.IForestryTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.utils.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class StyleSheetParser {

    public static final String SHEETS_KEY = "texture-sheets";
    public static final String NAME_KEY = "name";
    public static final String MODID_KEY = "modid";
    public static final String PATH_KEY = "path";
    public static final String SHEET_KEY = "sheet";
    public static final String UV_KEY = "uv";
    public static final String BORDER_KEY = "border";
    public static final String PADDING_KEY = "padding";
    public static final String TEXTURES_KEY = "textures";

    @OnlyIn(Dist.CLIENT)
    public static StyleSheet parseSheet(
            final ResourceManager manager,
            final ResourceLocation location
    ) {
        try {
        	final Resource resource = manager.getResource(location)
        	        .orElseThrow(() -> new IOException(
        	                "Stylesheet resource not found: " + location
        	        ));
            final JsonObject jsonObject;

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.open(), StandardCharsets.UTF_8)
            )) {
                jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            }

            final Map<String, ParsedTextureSheet> textureSheets =
                    parseTextureSheets(jsonObject);

            final Map<String, Texture> textures =
                    parseTextures(jsonObject, textureSheets);

            return new StyleSheet(textures);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load default stylesheet for Binnie's Mods.",
                    e
            );
        }
    }

    private static Map<String, ParsedTextureSheet> parseTextureSheets(
            final JsonObject jsonObject
    ) {
        final JsonArray textureSheetsArray =
                getJsonArray(jsonObject, SHEETS_KEY);

        if (textureSheetsArray == null) {
            return Collections.emptyMap();
        }

        final Map<String, ParsedTextureSheet> textureSheets = new HashMap<>();

        for (JsonElement element : textureSheetsArray) {
            if (!element.isJsonObject()) {
                continue;
            }

            try {
                final JsonObject sheetJson = element.getAsJsonObject();

                final String name = getString(sheetJson, NAME_KEY);
                final String modid = getString(sheetJson, MODID_KEY);
                final String path = getString(sheetJson, PATH_KEY);

                final ParsedTextureSheet textureSheet =
                        new ParsedTextureSheet(modid, path);

                textureSheets.put(name, textureSheet);

            } catch (Exception e) {
                Log.warning("Failed to load stylesheet for Binnie's Mods.", e);
            }
        }

        return textureSheets;
    }

    private static Map<String, Texture> parseTextures(
            final JsonObject jsonObject,
            final Map<String, ParsedTextureSheet> textureSheets
    ) {
        final JsonArray texturesJson = getJsonArray(jsonObject, TEXTURES_KEY);

        if (texturesJson == null) {
            return Collections.emptyMap();
        }

        final Map<String, Texture> textures = new HashMap<>();

        for (JsonElement element : texturesJson) {
            if (!element.isJsonObject()) {
                continue;
            }

            try {
                final JsonObject sheetJson = element.getAsJsonObject();

                final String name = getString(sheetJson, NAME_KEY);
                final String sheet = getString(sheetJson, SHEET_KEY);
                final JsonArray uvArray = getJsonArray(sheetJson, UV_KEY);

                final IForestryTexture textureSheet = textureSheets.get(sheet);

                if (textureSheet == null) {
                    throw new JsonParseException(
                            "Unknown texture sheet: " + sheet
                    );
                }

                final Area uv = parseArea(uvArray);

                Border border = Border.ZERO;
                Border padding = Border.ZERO;

                if (sheetJson.has(BORDER_KEY)) {
                    border = parseBorder(getJsonArray(sheetJson, BORDER_KEY));
                }

                if (sheetJson.has(PADDING_KEY)) {
                    padding = parseBorder(getJsonArray(sheetJson, PADDING_KEY));
                }

                final Texture texture =
                        new Texture(uv, padding, border, textureSheet);

                textures.put(name, texture);

            } catch (Exception e) {
                Log.warning("Failed to load stylesheet for Binnie's Mods.", e);
            }
        }

        return textures;
    }

    private static Area parseArea(final JsonArray uvArray) {
        if (uvArray == null) {
            throw new JsonParseException("Missing UV coordinates");
        }

        final int[] ints = new int[uvArray.size()];

        if (ints.length < 1 || ints.length > 4) {
            throw new JsonParseException(
                    "Parameter must have between one and four numbers"
            );
        }

        for (int i = 0; i < uvArray.size(); i++) {
            ints[i] = uvArray.get(i).getAsInt();
        }

        if (ints.length == 1) {
            return new Area(ints[0]);
        }

        if (ints.length == 2) {
            return new Area(ints[0], ints[1]);
        }

        if (ints.length == 3) {
            return new Area(ints[0], ints[1], ints[2]);
        }

        return new Area(ints[0], ints[1], ints[2], ints[3]);
    }

    private static Border parseBorder(final JsonArray array) {
        if (array == null) {
            throw new JsonParseException("Missing border or padding values");
        }

        final int[] ints = new int[array.size()];

        if (ints.length < 1 || ints.length > 4) {
            throw new JsonParseException(
                    "Parameter must have between one and four numbers"
            );
        }

        for (int i = 0; i < array.size(); i++) {
            ints[i] = array.get(i).getAsInt();
        }

        if (ints.length == 1) {
            return new Border(ints[0]);
        }

        if (ints.length == 2) {
            return new Border(ints[0], ints[1]);
        }

        if (ints.length == 3) {
            return new Border(ints[0], ints[1], ints[2]);
        }

        return new Border(ints[0], ints[1], ints[2], ints[3]);
    }

    private static JsonArray getJsonArray(
            final JsonObject object,
            final String key
    ) {
        final JsonElement element = object.get(key);
        return element != null && element.isJsonArray()
                ? element.getAsJsonArray()
                : null;
    }

    private static String getString(
            final JsonObject object,
            final String key
    ) {
        final JsonElement element = object.get(key);

        if (element == null || !element.isJsonPrimitive()) {
            throw new JsonParseException("Missing string property: " + key);
        }

        return element.getAsString();
    }
}