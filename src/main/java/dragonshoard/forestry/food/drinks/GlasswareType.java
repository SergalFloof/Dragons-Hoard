
package dragonshoard.forestry.food.drinks;

import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Locale;

public enum GlasswareType {

    BEER_MUG(480, 10, 14, " # ", "   ", "   "),
    PINT(600, 6, 20, " # ", " # ", "# #"),
    SNIFTER(510, 14, 11, " # ", "   ", "# #"),
    FLUTE(180, 13, 15, "# #", "# #", "# #"),
    COCKTAIL(240, 20, 8, " # ", "# #", "# #"),
    CORDIAL(60, 15, 7, "###", " # ", "# #"),
    COLLINS(360, 8, 18, " # ", " # ", "   "),
    HIGHBALL(240, 10, 14, " # ", " # ", "###"),
    HURRICANE(450, 10, 18, "   ", "# #", " # "),
    MARGARITA(360, 18, 9, "###", "   ", "# #"),
    OLD_FASHIONED(240, 13, 8, " # ", "   ", "###"),
    WINE(240, 17, 10, " # ", "# #", "   "),
    SHOT(30, 13, 7, "###", " # ", " # "),
    SHERRY(60, 17, 7, " # ", "# #", "###"),
    COUPE(180, 19, 8, " # ", "# #", " # ");

    public static final float SPRITE_PIXELS = 32.0F;

    // TODO: Add to config.
    public static final int MB_PER_GLASS = 100;

    private final String name;
    private final float contentBottom;
    private final float contentHeight;
    private final int capacity;
    private final ModelResourceLocation modelLocation;
    private final String[] recipe;
    private final int recipeGlassCost;

    GlasswareType(
            int capacity,
            int contentBottom,
            int contentHeight,
            String... recipe
    ) {
        this.capacity = capacity;
        this.contentBottom = contentBottom / SPRITE_PIXELS;
        this.contentHeight = contentHeight / SPRITE_PIXELS;
        this.recipe = recipe;

        StringBuilder builder = new StringBuilder();
        for (String row : recipe) {
            builder.append(row);
        }

        String recipeString = builder.toString();
        String recipeGlass = recipeString.replace("#", "");
        this.recipeGlassCost = recipeGlass.length() * MB_PER_GLASS;

        this.name = name().toLowerCase(Locale.ENGLISH).replace("_", "");

        ResourceLocation modelResource = new ResourceLocation(
        		Constants.ASSETS,
                "glassware/" + name
        );

        this.modelLocation = new ModelResourceLocation(
                modelResource,
                "inventory"
        );
    }

    public String getName() {
        return name;
    }

    public String getName(@Nullable String liquid) {
        if (liquid == null) {
            return Translator.translateToLocal(
                    "dragonshoard.forestry.item.glassware." + name
            );
        }

        return Translator.translateToLocalFormatted(
                "dragonshoard.forestry.item.glassware." + name + ".usage",
                liquid
        );
    }

    public int getCapacity() {
        return capacity;
    }

    public ModelResourceLocation getModelLocation() {
        return modelLocation;
    }

    public ItemStack get(int i) {
        return ItemRegistration.DRINK.get().getStack(this, null);
    }

    public float getContentBottom() {
        return contentBottom;
    }

    public float getContentHeight() {
        return contentHeight;
    }

    public int getVolume() {
        return getCapacity();
    }

    public Object[] getRecipePattern(Item castingItem) {
        return new Object[] {
                recipe,
                '#',
                castingItem
        };
    }

    public int getRecipeGlassCost() {
        return recipeGlassCost;
    }
}
