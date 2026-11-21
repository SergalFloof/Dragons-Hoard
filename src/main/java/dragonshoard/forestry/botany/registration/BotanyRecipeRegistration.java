
package dragonshoard.forestry.botany.registration;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.botany.recipes.CeramicTileRecipe;
import dragonshoard.forestry.botany.recipes.PigmentRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BotanyRecipeRegistration {

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    Constants.BOTANY_MOD_ID
            );

    public static final RegistryObject<RecipeSerializer<PigmentRecipe>> PIGMENT =
            RECIPE_SERIALIZERS.register(
                    "pigment",
                    () -> new SimpleCraftingRecipeSerializer<PigmentRecipe>(
                            PigmentRecipe::new
                    )
            );

    public static final RegistryObject<RecipeSerializer<CeramicTileRecipe>> CERAMIC_TILE_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "ceramic_tile",
                    () -> new SimpleCraftingRecipeSerializer<CeramicTileRecipe>(
                            CeramicTileRecipe::new
                    )
            );

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private BotanyRecipeRegistration() {
    }
}
