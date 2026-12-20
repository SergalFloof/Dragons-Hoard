
package dragonshoard.arboretum.registration;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import dragonshoard.arboretum.botany.recipes.CeramicTileRecipe;
import dragonshoard.arboretum.botany.recipes.PigmentRecipe;
import dragonshoard.arboretum.botany.recipes.StainedGlassRecipe;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.decor.multifence.MultiFenceRecipeEmbedded;
import dragonshoard.arboretum.decor.multifence.MultiFenceRecipeSize;
import dragonshoard.arboretum.decor.multifence.MultiFenceRecipeSolid;
import dragonshoard.arboretum.lepidopterology.recipes.MatingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class RecipeRegistration {

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    Constants.MOD_ID
            );

    public static final RegistryObject<RecipeSerializer<MatingRecipe>> MATING =
            RECIPE_SERIALIZERS.register(
                    "mating",
                    () -> new SimpleCraftingRecipeSerializer<>(MatingRecipe::new)
            );
    public static final RegistryObject<RecipeSerializer<PigmentRecipe>> BOTANY_PIGMENT =
            RECIPE_SERIALIZERS.register(
                    "pigment",
                    () -> new SimpleCraftingRecipeSerializer<>(PigmentRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<StainedGlassRecipe>> BOTANY_STAINED_GLASS =
            RECIPE_SERIALIZERS.register(
                    "stained_glass",
                    () -> new SimpleCraftingRecipeSerializer<>(StainedGlassRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<CeramicTileRecipe>> BOTANY_CERAMIC_TILE = null;
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeSize>> MULTIFENCE_SIZE =
            RECIPE_SERIALIZERS.register(
                    "multifence_size",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeSize::new)
            );
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeSolid>> MULTIFENCE_SOLID =
            RECIPE_SERIALIZERS.register(
                    "multifence_solid",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeSolid::new)
            );
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeEmbedded>> MULTIFENCE_EMBEDDED =
            RECIPE_SERIALIZERS.register(
                    "multifence_embedded",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeEmbedded::new)
            );

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private RecipeRegistration() {
    }
}
