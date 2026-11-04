package dragonshoard.ae2.recipe;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import dragonshoard.DragonsHoard;
import dragonshoard.registry.AE2;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class CrystalGrowthRecipe implements Recipe<Container> {

    public static final ResourceLocation TYPE_ID =
            DragonsHoard.id("crystal_growth_chamber");

    private final ResourceLocation id;
    private final Ingredient flawlessCrystal;
    private final Ingredient flawedCrystal;
    private final Ingredient chippedCrystal;
    private final Ingredient damagedCrystal;
    private final ItemStack outputIngredient;

    public CrystalGrowthRecipe(
            ResourceLocation id,
            Ingredient flawlessCrystal,
            Ingredient flawedCrystal,
            Ingredient chippedCrystal,
            Ingredient damagedCrystal,
            ItemStack outputIngredient) {

        this.id = id;
        this.flawlessCrystal = flawlessCrystal;
        this.flawedCrystal = flawedCrystal;
        this.chippedCrystal = chippedCrystal;
        this.damagedCrystal = damagedCrystal;
        this.outputIngredient = outputIngredient;
    }

    public static Iterable<CrystalGrowthRecipe> getRecipes(Level level) {
        return level.getRecipeManager()
                .getAllRecipesFor(AE2.CRYSTAL_GROWTH_RECIPE_TYPE.get());
    }

    public static CrystalGrowthRecipe getRecipefromStack(
            Level level,
            ItemStack item) {

        CrystalGrowthRecipe matchedRecipe = null;

        for (CrystalGrowthRecipe recipe : getRecipes(level)) {
            for (Ingredient ingredient : recipe.getIngredients()) {
                if (ingredient.test(item)) {
                    matchedRecipe = recipe;
                    break;
                }
            }

            if (matchedRecipe != null) {
                break;
            }
        }

        return matchedRecipe;
    }

    public boolean isFlawless(ItemStack testStack) {
        return getFlawlessCrystal().test(testStack);
    }

    public Ingredient getFlawlessCrystal() {
        return flawlessCrystal;
    }

    public Ingredient getFlawedCrystal() {
        return flawedCrystal;
    }

    public Ingredient getChippedCrystal() {
        return chippedCrystal;
    }

    public Ingredient getDamagedCrystal() {
        return damagedCrystal;
    }

    public Item nextStage(ItemStack item) {
        if (isFlawless(item)) {
            return Items.AIR;
        } else if (getFlawedCrystal().test(item)) {
            return getChippedCrystal().isEmpty()
                    ? Items.AIR
                    : getChippedCrystal().getItems()[0].getItem();
        } else if (getChippedCrystal().test(item)) {
            return getDamagedCrystal().isEmpty()
                    ? Items.AIR
                    : getDamagedCrystal().getItems()[0].getItem();
        } else if (getDamagedCrystal().test(item)) {
            return AEBlocks.QUARTZ_BLOCK.asItem();
        }

        return Items.AIR;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(
            Container container,
            RegistryAccess registryAccess) {

        return outputIngredient.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return outputIngredient;
    }

    public boolean producesQuartzBlock() {
        return outputIngredient.is(AEBlocks.QUARTZ_BLOCK.asItem());
    }

    public boolean producesCrystal() {
        return outputIngredient.is(AEItems.CERTUS_QUARTZ_CRYSTAL.asItem());
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();

        ingredients.add(this.flawlessCrystal);
        ingredients.add(this.flawedCrystal);
        ingredients.add(this.chippedCrystal);
        ingredients.add(this.damagedCrystal);

        return ingredients;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CrystalGrowthRecipeSerializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return AE2.CRYSTAL_GROWTH_RECIPE_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}