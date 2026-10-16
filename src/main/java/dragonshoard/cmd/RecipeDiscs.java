package dragonshoard.cmd;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public class RecipeDiscs implements Recipe<CraftingContainer> {

    public static final List<RecordCraft> singleplayerRecipes =
            new ArrayList<>();

    public static final List<RecordCraft> serverRecipes =
            new ArrayList<>();

    public static boolean allowSingleplayerRecipes = true;

    private ItemStack outputStack = ItemStack.EMPTY;

    @Override
    public boolean matches(CraftingContainer inventory, Level level) {
        int gridWidth = inventory.getWidth();
        int gridHeight = inventory.getHeight();

        int minX = gridWidth;
        int maxX = -1;
        int minY = gridHeight;
        int maxY = -1;

        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                if (!inventory.getItem(x + y * gridWidth).isEmpty()) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < 0) {
            outputStack = ItemStack.EMPTY;
            return false;
        }

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        ItemStack[][] ingredients = new ItemStack[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                ingredients[x][y] =
                        inventory.getItem((minX + x) + (minY + y) * gridWidth);
            }
        }

        for (RecordCraft recipe : serverRecipes) {
            if (recipe.matches(width, height, ingredients)) {
                outputStack = recipe.getResult();
                return true;
            }
        }

        if (allowSingleplayerRecipes) {
            for (RecordCraft recipe : singleplayerRecipes) {
                if (recipe.matches(width, height, ingredients)) {
                    outputStack = recipe.getResult();
                    return true;
                }
            }
        }

        outputStack = ItemStack.EMPTY;
        return false;
    }

    @Override
    public ItemStack assemble(
            CraftingContainer inventory,
            RegistryAccess registries) {
        return outputStack.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return outputStack.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public ResourceLocation getId() {
        return new ResourceLocation(
                "customdisk",
                "dynamic_disc_crafting"
        );
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SHAPELESS_RECIPE;
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.CRAFTING;
    }

    public static void addCraft(
            RecordCraft.CraftItem[][] craft,
            Item disc,
            boolean receivedFromPacket) {

        int minX = 3;
        int maxX = -1;
        int minY = 3;
        int maxY = -1;

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if (craft[x][y] != null) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < 0) {
            return;
        }

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        RecordCraft.CraftItem[][] ingredients =
                new RecordCraft.CraftItem[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                ingredients[x][y] = craft[minX + x][minY + y];
            }
        }

        RecordCraft recipe = new RecordCraft(
                width,
                height,
                ingredients,
                new ItemStack(disc)
        );

        if (receivedFromPacket || FMLEnvironment.dist == Dist.CLIENT) {
            if (receivedFromPacket) {
                serverRecipes.add(recipe);
            } else {
                singleplayerRecipes.add(recipe);
            }
        } else {
            serverRecipes.add(recipe);
        }
    }
}