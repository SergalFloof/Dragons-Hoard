package dragonshoard.compat;

import dragonshoard.DragonsHoard;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;

@JeiPlugin
public class JEI implements IModPlugin {

    private static final ResourceLocation ID =
            new ResourceLocation(DragonsHoard.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration) {

        // JEI can be installed without AE2, so avoid resolving AE2 classes
        // unless the mod is actually present.
        if (!ModList.get().isLoaded("ae2")) {
            return;
        }

        try {
            Class<?> inscriberRecipeClass = Class.forName(
                    "appeng.recipes.handlers.InscriberRecipe"
            );

            Item inscriber = BuiltInRegistries.ITEM.get(
                    new ResourceLocation(DragonsHoard.MOD_ID, "advanced_inscriber")
            );
            if (inscriber == Items.AIR) {
                return;
            }

            registration.addRecipeCatalyst(
                    new ItemStack(inscriber),
                    createInscriberRecipeType(inscriberRecipeClass)
            );
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "AE2 is loaded, but its InscriberRecipe class could not be found.",
                    e
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static RecipeType<?> createInscriberRecipeType(Class<?> recipeClass) {
        return RecipeType.create("ae2", "inscriber", (Class) recipeClass);
    }
}
