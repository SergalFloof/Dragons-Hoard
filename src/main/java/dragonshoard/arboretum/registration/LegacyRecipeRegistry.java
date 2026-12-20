
package dragonshoard.arboretum.registration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Locale;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.ShapedRecipeCustom;
import dragonshoard.arboretum.core.utils.LegacyOreTagUtil;
import dragonshoard.core.util.CoreItemStackUtil;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LegacyRecipeRegistry {

    private static final Map<ResourceLocation, Recipe<?>> RECIPES =
            new LinkedHashMap<>();

    private static final Map<ResourceLocation, ShapedRecipeCustom> DESCRIPTIVE_RECIPES =
            new LinkedHashMap<>();

    private LegacyRecipeRegistry() {
    }

    public static synchronized void addShaped(
            String name, ItemStack output, Object... pattern) {

        ResourceLocation id = recipeId(name);

        ShapedRecipeCustom descriptive =
                new ShapedRecipeCustom(output, pattern);

        NonNullList<Ingredient> ingredients = NonNullList.withSize(
                descriptive.getWidth() * descriptive.getHeight(),
                Ingredient.EMPTY);

        for (int i = 0; i < ingredients.size(); i++) {
            String oreName = descriptive.getOreDicts().get(i);
            NonNullList<ItemStack> stacks =
                    descriptive.getRawIngredients().get(i);

            if (!oreName.isEmpty()) {
                ingredients.set(i, ingredientForTag(oreName));
            } else if (!stacks.isEmpty()) {
                ingredients.set(
                        i,
                        Ingredient.of(stacks.toArray(ItemStack[]::new)));
            }
        }

        ShapedRecipe recipe = new ShapedRecipe(
                id,
                "",
                CraftingBookCategory.MISC,
                descriptive.getWidth(),
                descriptive.getHeight(),
                ingredients,
                output.copy());

        RECIPES.put(id, recipe);
        DESCRIPTIVE_RECIPES.put(id, descriptive);
    }

    public static synchronized void addShapeless(
            String name, ItemStack output, Object... inputs) {

        ResourceLocation id = recipeId(name);
        NonNullList<Ingredient> ingredients = NonNullList.create();

        for (Object input : inputs) {
            Ingredient ingredient = ingredientFromObject(input);

            if (ingredient.isEmpty()) {
                throw new IllegalArgumentException(
                        "Shapeless recipe contains an empty ingredient: " + id);
            }

            ingredients.add(ingredient);
        }

        if (ingredients.isEmpty()) {
            throw new IllegalArgumentException(
                    "Shapeless recipe has no ingredients: " + id);
        }

        RECIPES.put(id, new ShapelessRecipe(
                id,
                "",
                CraftingBookCategory.MISC,
                output.copy(),
                ingredients));
    }
    public static synchronized void addRecipe(Recipe<?> recipe) {
        Objects.requireNonNull(recipe, "Recipe cannot be null");
        RECIPES.put(recipe.getId(), recipe);
    }

    public static synchronized void addSmelting(
            ItemStack input, ItemStack output, float experience) {

        if (input.isEmpty() || output.isEmpty()) {
            throw new IllegalArgumentException(
                    "Smelting input and output must not be empty.");
        }

        ResourceLocation inputId =
                BuiltInRegistries.ITEM.getKey(input.getItem());

        ResourceLocation outputId =
                BuiltInRegistries.ITEM.getKey(output.getItem());

        if (inputId == null || outputId == null) {
            throw new IllegalArgumentException(
                    "Smelting recipe contains an unregistered item.");
        }

        String path = "legacy_smelting/"
                + inputId.getNamespace() + "/"
                + inputId.getPath()
                + "_to_"
                + outputId.getNamespace() + "_"
                + outputId.getPath()
                + "_in_" + input.getDamageValue()
                + "_out_" + output.getDamageValue()
                + "_count_" + output.getCount();

        ResourceLocation id = recipeId(path);

        Ingredient ingredient =
                input.getDamageValue() == CoreItemStackUtil.WILDCARD_VALUE
                        ? Ingredient.of(input.getItem())
                        : Ingredient.of(input.copyWithCount(1));

        RECIPES.put(id, new SmeltingRecipe(
                id,
                "",
                CookingBookCategory.MISC,
                ingredient,
                output.copy(),
                experience,
                200));
    }

    public static synchronized List<ShapedRecipeCustom> getDescriptiveRecipes() {
        return List.copyOf(DESCRIPTIVE_RECIPES.values());
    }

    public static synchronized ShapedRecipeCustom getDescriptiveRecipe(
            ResourceLocation id) {
        return DESCRIPTIVE_RECIPES.get(id);
    }

    private static Ingredient ingredientFromObject(Object input) {

        if (input instanceof ItemStack stack) {
            return stack.isEmpty()
                    ? Ingredient.EMPTY
                    : Ingredient.of(stack);
        }

        if (input instanceof Item item) {
            return Ingredient.of(item);
        }

        if (input instanceof Block block) {
            Item item = block.asItem();

            return item == Items.AIR
                    ? Ingredient.EMPTY
                    : Ingredient.of(item);
        }

        if (input instanceof String tagName) {
            return ingredientForTag(tagName);
        }

        if (input instanceof ItemStack[] stacks) {
            List<ItemStack> validStacks = new ArrayList<>();

            for (ItemStack stack : stacks) {
                if (stack != null && !stack.isEmpty()) {
                    validStacks.add(stack);
                }
            }

            return validStacks.isEmpty()
                    ? Ingredient.EMPTY
                    : Ingredient.of(validStacks.toArray(ItemStack[]::new));
        }

        if (input instanceof Item[] items) {
            List<Item> validItems = new ArrayList<>();

            for (Item item : items) {
                if (item != null && item != Items.AIR) {
                    validItems.add(item);
                }
            }

            return validItems.isEmpty()
                    ? Ingredient.EMPTY
                    : Ingredient.of(validItems.toArray(Item[]::new));
        }

        throw new IllegalArgumentException(
                "Unsupported legacy recipe ingredient: "
                        + (input == null
                        ? "null"
                        : input.getClass().getName()));
    }

    private static Ingredient ingredientForTag(String legacyName) {

        ResourceLocation tagId =
        		LegacyOreTagUtil.getLegacyOreTag(legacyName);

        if (tagId == null) {
            throw new IllegalArgumentException(
                    "No modern item tag mapping exists for legacy "
                            + "OreDictionary name: " + legacyName);
        }

        TagKey<Item> tag = TagKey.create(Registries.ITEM, tagId);

        return Ingredient.of(tag);
    }

    private static ResourceLocation recipeId(String name) {

        String normalizedName = name.toLowerCase(Locale.ROOT);

        int firstColon = normalizedName.indexOf(':');

        if (firstColon >= 0) {
            String namespace = normalizedName.substring(0, firstColon);
            String path = normalizedName.substring(firstColon + 1)
                    .replace(':', '/');

            return new ResourceLocation(namespace, path);
        }

        return new ResourceLocation(
                Constants.MOD_ID,
                normalizedName
        );
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {

        RecipeManager recipeManager =
                event.getServerResources().getRecipeManager();

        event.addListener(new SimplePreparableReloadListener<Void>() {

            @Override
            protected Void prepare(
                    ResourceManager resourceManager,
                    ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(
                    Void ignored,
                    ResourceManager resourceManager,
                    ProfilerFiller profiler) {

                Map<ResourceLocation, Recipe<?>> merged =
                        new LinkedHashMap<>();

                for (Recipe<?> recipe : recipeManager.getRecipes()) {
                    merged.put(recipe.getId(), recipe);
                }

                synchronized (LegacyRecipeRegistry.class) {
                    merged.putAll(RECIPES);
                }

                recipeManager.replaceRecipes(
                        new ArrayList<>(merged.values()));
            }
        });
    }
}
