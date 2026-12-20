package dragonshoard.computers.shared.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RecipeUtil
{
    public record ShapedRecipeData(
        int width,
        int height,
        NonNullList<Ingredient> ingredients
    )
    {
    }

    public static ShapedRecipeData getPrimer(JsonObject json)
    {
        Map<Character, Ingredient> ingredientMap = new HashMap<>();

        JsonObject key = getJsonObject(json, "key");

        for (Map.Entry<String, JsonElement> entry : key.entrySet())
        {
            String symbol = entry.getKey();

            if (symbol.length() != 1)
            {
                throw new JsonSyntaxException(
                    "Invalid key entry: '" + symbol
                        + "' is an invalid symbol (must be 1 character only)."
                );
            }

            if (" ".equals(symbol))
            {
                throw new JsonSyntaxException(
                    "Invalid key entry: ' ' is a reserved symbol."
                );
            }

            ingredientMap.put(
                symbol.charAt(0),
                CraftingHelper.getIngredient(entry.getValue(), false)
            );
        }

        ingredientMap.put(' ', Ingredient.EMPTY);

        JsonArray patternJson = getJsonArray(json, "pattern");

        if (patternJson.isEmpty())
        {
            throw new JsonSyntaxException(
                "Invalid pattern: empty pattern not allowed"
            );
        }

        String[] pattern = new String[patternJson.size()];

        for (int i = 0; i < pattern.length; ++i)
        {
            String line = getJsonString(
                patternJson.get(i),
                "pattern[" + i + "]"
            );

            if (i > 0 && pattern[0].length() != line.length())
            {
                throw new JsonSyntaxException(
                    "Invalid pattern: each row must be the same width"
                );
            }

            pattern[i] = line;
        }

        int width = pattern[0].length();
        int height = pattern.length;

        NonNullList<Ingredient> ingredients =
            NonNullList.withSize(width * height, Ingredient.EMPTY);

        Set<Character> unusedKeys = new HashSet<>(ingredientMap.keySet());
        unusedKeys.remove(' ');

        int index = 0;

        for (String line : pattern)
        {
            for (char symbol : line.toCharArray())
            {
                Ingredient ingredient = ingredientMap.get(symbol);

                if (ingredient == null)
                {
                    throw new JsonSyntaxException(
                        "Pattern references symbol '" + symbol
                            + "' but it's not defined in the key"
                    );
                }

                ingredients.set(index++, ingredient);
                unusedKeys.remove(symbol);
            }
        }

        if (!unusedKeys.isEmpty())
        {
            throw new JsonSyntaxException(
                "Key defines symbols that aren't used in pattern: "
                    + unusedKeys
            );
        }

        return new ShapedRecipeData(width, height, ingredients);
    }

    public static NonNullList<Ingredient> getIngredients(JsonObject json)
    {
        NonNullList<Ingredient> ingredients = NonNullList.create();

        for (JsonElement element : getJsonArray(json, "ingredients"))
        {
            ingredients.add(
                CraftingHelper.getIngredient(element, false)
            );
        }

        if (ingredients.isEmpty())
        {
            throw new JsonParseException("No ingredients for recipe");
        }

        return ingredients;
    }

    private static JsonObject getJsonObject(JsonObject json, String memberName)
    {
        JsonElement element = json.get(memberName);

        if (element == null || !element.isJsonObject())
        {
            throw new JsonSyntaxException(
                "Expected '" + memberName + "' to be an object"
            );
        }

        return element.getAsJsonObject();
    }

    private static JsonArray getJsonArray(JsonObject json, String memberName)
    {
        JsonElement element = json.get(memberName);

        if (element == null || !element.isJsonArray())
        {
            throw new JsonSyntaxException(
                "Expected '" + memberName + "' to be an array"
            );
        }

        return element.getAsJsonArray();
    }

    private static String getJsonString(JsonElement element, String memberName)
    {
        if (element == null || !element.isJsonPrimitive()
            || !element.getAsJsonPrimitive().isString())
        {
            throw new JsonSyntaxException(
                "Expected '" + memberName + "' to be a string"
            );
        }

        return element.getAsString();
    }
}